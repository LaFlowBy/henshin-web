#!/bin/bash

# Ensure the workspace directory exists
mkdir -p /home/project/persisted/workspace

# Copy default workspace content if the workspace is empty
if [ -z "$(ls -A /home/project/persisted/workspace 2>/dev/null)" ]; then
    echo "Workspace is empty, copying default content..."
    if [ -d "/home/theia/glsp-client/workspace-template" ]; then
        cp -r /home/theia/glsp-client/workspace-template/* /home/project/persisted/workspace/ 2>/dev/null || true
    fi
fi

# Set proper permissions
chown -R theia:theia /home/project/persisted 2>/dev/null || true
chmod -R 755 /home/project/persisted 2>/dev/null || true

# Start the application
exec node /home/theia/glsp-client/henshin-browser-app/src-gen/backend/main.js "$@"