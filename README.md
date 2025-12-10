# Henshin Web Model Transformation

A web-based diagram editor for **Henshin model transformation rules** built on the [Eclipse GLSP](https://github.com/eclipse-glsp/glsp) framework. This application provides an intuitive graphical interface for creating, editing, and visualizing Henshin transformation rules in the browser.

![Bank Rules Diagram](bank-rules-diagram.png)

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Project Structure](#project-structure)
  - [Client Components (`src/glsp-client/`)](#client-components-srcglsp-client)
  - [Server Components (`src/glsp-server/`)](#server-components-srcglsp-server)
  - [Henshin SDK Package (`hensin-package/`)](#henshin-sdk-package-hensin-package)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
  - [1. Clone the Repository](#1-clone-the-repository)
  - [2. Build the Application](#2-build-the-application)
  - [3. Start the Application](#3-start-the-application)
- [Development](#development)
  - [VS Code Workspace](#vs-code-workspace)
  - [Build Options](#build-options)
  - [Available VS Code Tasks](#available-vs-code-tasks)
  - [Debug Configurations](#debug-configurations)
- [Related Projects](#related-projects)
- [Deployment](#deployment)
  - [Building the Docker Image](#building-the-docker-image)
  - [Running the Container](#running-the-container)
  - [Container Configuration](#container-configuration)
- [Usage](#usage)
  - [Getting Started](#getting-started)
  - [Sample Projects](#sample-projects)
  - [Working with Henshin Rules](#working-with-henshin-rules)
  - [Working with EMF Models](#working-with-emf-models)
  - [Advanced Features](#advanced-features)
  - [Keyboard Shortcuts](#keyboard-shortcuts)
  - [Troubleshooting](#troubleshooting)

## Overview

Henshin is a powerful model transformation language for EMF models. This web application brings Henshin transformation rule editing to the browser through a modern, Eclipse Theia-based interface that combines:

- 🖥️ Java GLSP server framework for robust backend processing
- 🗂️ EMF-based model handling and Henshin rule execution
- 🖼️ Theia integration for a rich web-based editing experience
- 🔄 Visual rule editor with drag-and-drop functionality
- ⚡ Real-time model transformation preview

## Features

- **Visual Rule Editor**: Create and modify Henshin transformation rules using an intuitive graphical interface
- **EMF Model Support**: Full integration with Eclipse Modeling Framework for model handling
- **Rule Validation**: Real-time validation of transformation rules and model constraints
- **Browser-Based**: No local installation required - run entirely in your web browser
- **Extensible Architecture**: Built on Eclipse GLSP for easy customization and extension

## Project Structure

This project is organized into several key components:

### Client Components (`src/glsp-client/`)

- **`henshin-browser-app/`**: Main browser application integrating Theia with Henshin-specific plugins
- **`henshin-glsp/`**: Core diagram client for rendering and user interface modules
- **`ecore-theia/`**: Ecore model integration for Theia
- **`xmi-theia/`**: XMI file handling and integration
- **`rules-theia/`**: Henshin rule-specific Theia extensions

### Server Components (`src/glsp-server/`)

- **`src/main/java/`**: Core Java server implementation
  - `handler/`: Action handlers for diagram operations
  - `model/`: Source model, graphical model, and state management
  - `launch/`: GLSP server launcher and configuration
  - `palette/`: Custom palette providers for Henshin elements

### Henshin SDK Package (`hensin-package/`)

- Pre-packaged Henshin SDK JAR files and dependencies
- Maven configuration for Henshin integration
- Deployment scripts for package registry

## Prerequisites

Before getting started, ensure you have the following installed:

- **[Node.js](https://nodejs.org/)** `>=18`
- **[Yarn](https://classic.yarnpkg.com/)** `>=1.7.0 <2.x.x`
- **[Java](https://adoptium.net/temurin/releases)** `>=17`
- **[Maven](https://maven.apache.org/)** `>=3.6.0`

> **Note**: This project is built on Eclipse Theia. Please also check the [Theia prerequisites](https://github.com/eclipse-theia/theia/blob/master/doc/Developing.md#prerequisites) for additional system requirements.

## Quick Start

### 1. Clone the Repository

```bash
git clone https://gitlab.uni-marburg.de/weidnerf/henshin-web-model-transformation.git
cd henshin-web-model-transformation
```

### 2. Build the Application

Navigate to the `src` directory and build both client and server components:

```bash
cd src
yarn build
```

This will:

- Build the GLSP server using Maven
- Install and build all client dependencies
- Prepare the application for execution

### 3. Start the Application

```bash
cd glsp-client
yarn start
```

The application will start and be available at [http://localhost:3000](http://localhost:3000).

## Development

### VS Code Workspace

A dedicated [VS Code workspace](src/fmcheck.code-workspace) is provided for development, including:

- Integrated debugging configurations
- Recommended extensions
- Pre-configured tasks for building and running

### Build Options

You can build components individually:

```bash
# Build only the client
yarn build:client

# Build only the server
yarn build:server
```

### Available VS Code Tasks

- `Build Henshin GLSP Server`
- `Build Henshin GLSP Client`
- `Watch Henshin GLSP Client` (for development)

### Debug Configurations

The workspace includes several debug configurations:

- **Launch Henshin GLSP Server**: Debug the Java server component
- **Launch Henshin Theia Backend**: Debug the Theia backend
- **Launch Theia Frontend**: Debug the browser frontend

## Related Projects

- [Eclipse GLSP](https://www.eclipse.org/glsp/) - Graphical Language Server Platform
- [Eclipse Henshin](https://www.eclipse.org/henshin/) - Model Transformation Framework
- [Eclipse Theia](https://theia-ide.org/) - Web-based IDE Platform
- [Eclipse EMF](https://www.eclipse.org/modeling/emf/) - Eclipse Modeling Framework

## Deployment

The Henshin Web Model Transformation application can be deployed using Docker for easy distribution and consistent environments across different platforms.

### Building the Docker Image

#### Option 1: Using the Build Script (Recommended)

The project includes a PowerShell script that automates the build and deployment process:

```powershell
# Build and push to default registry
.\build-and-push.ps1

# Build with custom parameters
.\build-and-push.ps1 -Tag "v1.0.0" -Registry "your-registry.com" -ImageName "henshin-web-2"
```

#### Option 2: Manual Docker Build

```bash
# Build the Docker image
docker build -t henshin-web-model-transformation:latest .

# Tag for your registry
docker tag henshin-web-model-transformation:latest gcr.io/henshin-web-2/henshin-web-model-transformation:latest

# Push to registry
docker push gcr.io/henshin-web-2/henshin-web-model-transformation:latest
```

### Running the Container

#### Local Development

Use the provided script for quick local deployment:

```powershell
# Run the container locally
.\run-container.ps1
```

This script will:

- Stop any existing container
- Start a new container on port 3000
- Display container status and logs
- Make the application available at `http://localhost:3000`

#### Manual Container Execution

```bash
# Run the container
docker run -d -p 3000:3000 --name henshin-web-editor henshin-web-model-transformation:latest

# Check container status
docker ps

# View logs
docker logs henshin-web-editor
```

#### Production Deployment

For production environments, consider using orchestration platforms:

```yaml
# docker-compose.yml example
version: "3.8"
services:
  henshin-web:
    image: gcr.io/henshin-web-2/henshin-web-model-transformation:latest
    ports:
      - "3000:3000"
    environment:
      - NODE_ENV=production
    restart: unless-stopped
```

### Container Configuration

The Docker container:

- Exposes port **3000** for the web application
- Runs as a non-root user (`theia`) for security
- Includes pre-configured workspace with sample projects
- Supports persistent data through volume mounting

#### Volume Mounting for Persistent Data

```bash
# Mount local workspace directory
docker run -d -p 3000:3000 \
  -v /path/to/your/workspace:/home/project/persisted/workspace \
  --name henshin-web-editor \
  henshin-web-model-transformation:latest
```

## Usage

### Getting Started

Once the application is running, navigate to `http://localhost:3000` in your web browser. The Henshin Web Model Transformation editor provides a complete Eclipse Theia-based IDE experience with specialized support for Henshin model transformations.

### Sample Projects

The application comes with pre-configured sample projects to help you get started:

#### Bank Example

- **Location**: `bank example/` folder
- **Files**:
  - `bank.ecore` - EMF metamodel defining bank domain concepts
  - `bank.henshin` - Henshin transformation rules for bank operations
  - `example-bank.xmi` - Sample bank model instance
  - `empty-bank.xmi` - Empty bank model for testing
  - `example-result.xmi` - Example transformation result

#### University Model

- **Location**: `uni model/` folder
- **Files**:
  - `uniii.ecore` - University domain metamodel
  - `uni.henshin` - University transformation rules
  - `uni.xmi` - University model instance

### Working with Henshin Rules

#### Opening a Henshin File

1. Navigate to the **Explorer** panel
2. Expand one of the sample project folders
3. Double-click on a `.henshin` file (e.g., `bank.henshin`)
4. The graphical rule editor will open

#### Creating Transformation Rules

1. **Create Rule Elements**: Use the palette on the right to add:

   - **Nodes**: Represent model elements
   - **Edges**: Define relationships between elements
   - **Attributes**: Add properties to nodes

2. **Define Rule Patterns**:

   - **LHS (Left-Hand Side)**: Elements to match in the source model
   - **RHS (Right-Hand Side)**: Elements to create or modify
   - **NACs (Negative Application Conditions)**: Constraints that must not be satisfied

3. **Set Element Actions**:
   - **Preserve**: Elements that remain unchanged (mapped between LHS and RHS)
   - **Delete**: Elements present in LHS but not in RHS
   - **Create**: Elements present in RHS but not in LHS

### Working with EMF Models

#### Editing Ecore Metamodels

1. Open `.ecore` files to view and edit metamodels
2. Use the Properties view to modify element attributes
3. The editor provides:
   - **Classes**: Define entity types
   - **Attributes**: Properties of classes
   - **References**: Relationships between classes
   - **Data Types**: Custom type definitions

#### Managing XMI Model Instances

1. Open `.xmi` files to view model instances
2. Edit model data directly in the tree view
3. Validate models against their metamodels
4. Create new model instances from templates

### Advanced Features

#### Rule Validation

The editor provides real-time validation:

- **Syntax Validation**: Ensures rules are well-formed
- **Type Checking**: Verifies element types match metamodel
- **Constraint Validation**: Checks rule preconditions and postconditions

#### Model Transformation Execution

1. **Load Source Model**: Open the XMI file you want to transform
2. **Select Rules**: Choose which transformation rules to apply
3. **Execute**: Run the transformation to generate results
4. **View Results**: Examine the transformed model in the editor

#### File Management

- **Create New Files**: Use `File > New` to create new Henshin, Ecore, or XMI files
- **Import/Export**: Use standard file operations to manage your project files
- **Project Organization**: Organize files in folders for better structure

### Keyboard Shortcuts

Common shortcuts in the editor:

- `Ctrl+S` - Save current file
- `Ctrl+Z` - Undo last action
- `Ctrl+Y` - Redo action
- `Ctrl+F` - Find in current file
- `F11` - Toggle fullscreen mode

### Troubleshooting

#### Common Issues

1. **Container Won't Start**:

   - Check if port 3000 is already in use: `netstat -an | findstr 3000`
   - Stop conflicting processes: `docker stop henshin-web-editor`

2. **Application Not Loading**:

   - Wait a few moments for the application to fully start
   - Check container logs: `docker logs henshin-web-editor`
   - Verify Java backend is running (check logs for GLSP server startup)

3. **File Operations Not Working**:
   - Ensure proper file permissions if using volume mounts
   - Check that the workspace directory is accessible

#### Browser Compatibility

The application is tested and supported on:

- **Chrome** 90+
- **Firefox** 88+
- **Safari** 14+
- **Edge** 90+

For optimal performance, use Chrome or Firefox with JavaScript enabled.
