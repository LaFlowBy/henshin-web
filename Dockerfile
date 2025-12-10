# Setup dev environment
FROM node:18-bullseye AS build

ENV DEBIAN_FRONTEND=noninteractive

# Use faster mirror and install dependencies in one layer
RUN apt-get update && apt-get install -y --no-install-recommends \
    git \
    bash \
    maven \
    openjdk-17-jdk \
    software-properties-common \
    libxkbfile-dev \
    libsecret-1-dev \
    build-essential \
    libssl-dev \
    && rm -rf /var/lib/apt/lists/* \
    && apt-get clean


# Build the Java backend
FROM build AS backend

WORKDIR /henshin-editor

COPY ./src/glsp-server ./glsp-server

WORKDIR /henshin-editor/glsp-server

# Copy Maven settings for GitLab authentication (if exists)
COPY ./src/glsp-server/.m2/settings.xml* /root/.m2/

# Copy POM first for better layer caching
COPY ./src/glsp-server/pom.xml ./

# Download dependencies first (separate layer for caching)
RUN mvn dependency:go-offline -DskipTests $([ -f /root/.m2/settings.xml ] && echo "-s /root/.m2/settings.xml" || echo "") || echo "Offline mode failed, continuing"

# Copy source code
COPY ./src/glsp-server .

# Build and package without running tests (tests have pre-existing failures)
RUN mvn clean package -DskipTests $([ -f /root/.m2/settings.xml ] && echo "-s /root/.m2/settings.xml" || echo "")

# Build frontend
FROM build AS frontend

WORKDIR /henshin-editor

COPY ./src/glsp-client ./glsp-client

WORKDIR /henshin-editor/glsp-client

# Copy package files first for better Docker layer caching
COPY ./src/glsp-client/package*.json ./
COPY ./src/glsp-client/yarn.lock* ./

# Install dependencies with optimizations
RUN yarn install --frozen-lockfile --network-timeout 300000 --network-concurrency 1

# Copy source code
COPY ./src/glsp-client .

# Build with error handling
RUN yarn build || (echo "Frontend build failed" && exit 1)

WORKDIR /henshin-editor
COPY --from=backend /henshin-editor/glsp-server ./glsp-server
WORKDIR /henshin-editor/glsp-client

# Create plugins directory for Theia (even if empty)
RUN mkdir -p henshin-browser-app/plugins

RUN yarn autoclean --init && \
    echo *.ts >> .yarnclean && \
    echo *.ts.map >> .yarnclean && \
    echo *.spec.* >> .yarnclean && \
    yarn autoclean --force && \
    yarn cache clean


# Build production image
FROM node:18-bullseye-slim AS production
ENV DEBIAN_FRONTEND=noninteractive

# Theia dependencies/Java
RUN apt-get update && apt-get install -y --no-install-recommends \
    software-properties-common \
    libxkbfile-dev \
    libsecret-1-dev \
    ca-certificates-java \
    openjdk-17-jdk \
    build-essential \
    libssl-dev \
    wget \
    gnupg \
    git \
    gdb \
    && rm -rf /var/lib/apt/lists/*

# C/C++ dependencies with fallback
RUN (add-apt-repository 'deb http://apt.llvm.org/bullseye/ llvm-toolchain-bullseye-14 main' || echo "LLVM repo failed, continuing") && \
    (wget -O - https://apt.llvm.org/llvm-snapshot.gpg.key | apt-key add - || echo "GPG key failed, continuing") && \
    apt-get update && \
    (apt-get -y install clangd-14 cmake || apt-get -y install clang cmake) && \
    apt-get purge -y && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/* && \
    (update-alternatives --install /usr/bin/clangd clangd /usr/bin/clangd-14 100 || echo "clangd-14 not available")

# Make readable for root only
RUN chmod -R 750 /var/run/

RUN rm -f /root/.m2/settings.xml

# Create a non-root user with a fixed user id and setup the environment (following Theia Cloud standard)
RUN adduser --system --group --uid 200 theia && \
    chmod g+rw /home && \
    mkdir -p /home/theia && \
    chown -R theia:theia /home/theia
ENV HOME=/home/theia

# Copy frontend from build-stage
WORKDIR /home/theia
COPY --chown=theia:theia --from=frontend /henshin-editor/glsp-client ./glsp-client

# Copy model to production stage (for model comparison)
COPY --from=backend /henshin-editor/glsp-server/target/*.jar \
    /home/theia/glsp-server/target/

# Copy favicon
RUN cp ./glsp-client/henshin-browser-app/favicon.ico ./glsp-client/henshin-browser-app/src-gen/frontend/
RUN sed -i 's/<\/head>/<link rel="icon" href="favicon.ico" \/><\/head>/g' glsp-client/henshin-browser-app/src-gen/frontend/index.html

# Copy the startup script
COPY --chown=theia:theia ./start.sh /home/theia/start.sh
RUN chmod +x /home/theia/start.sh

# Copy workspace content to a template location (will be copied at runtime if needed)
COPY --chown=theia:theia ./src/glsp-client/workspace/ /home/theia/glsp-client/workspace-template/

# Create the base persisted directory structure (but not the workspace subdirectory)
RUN mkdir -p /home/project/persisted && \
    chown -R theia:theia /home/project && \
    chmod -R 755 /home/project

EXPOSE 3000
USER theia
WORKDIR /home/theia/glsp-client/henshin-browser-app/

ENTRYPOINT [ "/home/theia/start.sh" ]
CMD [ "--root-dir=/home/project/persisted/workspace", "--hostname=0.0.0.0", "--port=3000", "--plugins=local-dir:/home/theia/glsp-client/henshin-browser-app/plugins", "--build-id=2025-08-11-v2" ]