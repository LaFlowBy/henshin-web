# Build and Push Docker Container Script
# This script builds the henshin-web-model-transformation Docker container,
# tags it for the registry, and pushes it.
# Automatically creates Artifact Registry repository if it doesn't exist.

param(
    [string]$Tag = "latest",
    [string]$Registry = "gcr.io/henshin-web-2",
    [string]$ImageName = "henshin-web-model-transformation"
)

# Set error action preference to stop on any error
$ErrorActionPreference = "Stop"

# Function to check if Artifact Registry repository exists
function Test-ArtifactRepository {
    param(
        [string]$RepositoryName,
        [string]$Location,
        [string]$Project
    )
    
    $repos = gcloud artifacts repositories list --location=$Location --project=$Project --format="value(name)" 2>$null
    return $repos -contains $RepositoryName
}

# Function to create Artifact Registry repository
function New-ArtifactRepository {
    param(
        [string]$RepositoryName,
        [string]$Location,
        [string]$Project
    )
    
    Write-Host "Creating Artifact Registry repository '$RepositoryName' in location '$Location'..." -ForegroundColor Yellow
    gcloud artifacts repositories create $RepositoryName --repository-format=docker --location=$Location --project=$Project --description="Docker repository for $ImageName"
    
    if ($LASTEXITCODE -ne 0) {
        throw "Failed to create Artifact Registry repository"
    }
    
    Write-Host "Repository created successfully" -ForegroundColor Green
}

# Function to configure Docker authentication
function Set-DockerAuthentication {
    param(
        [string]$RegistryHost
    )
    
    Write-Host "Configuring Docker authentication for $RegistryHost..." -ForegroundColor Yellow
    gcloud auth configure-docker $RegistryHost --quiet
    
    if ($LASTEXITCODE -ne 0) {
        throw "Failed to configure Docker authentication"
    }
}

# Parse registry URL to determine type and extract components
$RegistryHost = ""
$Project = ""
$Location = ""
$RepositoryName = ""
$IsArtifactRegistry = $false

if ($Registry -match "^([^/]+)/(.+)$") {
    $RegistryHost = $Matches[1]
    $RegistryPath = $Matches[2]
    
    if ($RegistryHost -eq "gcr.io") {
        # Google Container Registry
        $Project = $RegistryPath
        $IsArtifactRegistry = $false
    } elseif ($RegistryHost -match "^(.+)-docker\.pkg\.dev$") {
        # Artifact Registry
        $Location = $Matches[1]
        if ($RegistryPath -match "^([^/]+)/(.+)$") {
            $Project = $Matches[1]
            $RepositoryName = $Matches[2]
            $IsArtifactRegistry = $true
        }
    }
} else {
    throw "Invalid registry format: $Registry"
}

Write-Host "Building Docker container..." -ForegroundColor Green
Write-Host "Image: $ImageName" -ForegroundColor Cyan
Write-Host "Tag: $Tag" -ForegroundColor Cyan
Write-Host "Registry: $Registry" -ForegroundColor Cyan
Write-Host "Registry Type: $(if ($IsArtifactRegistry) { 'Artifact Registry' } else { 'Container Registry' })" -ForegroundColor Cyan

try {
    # Step 0: Ensure repository exists (for Artifact Registry) and configure authentication
    if ($IsArtifactRegistry) {
        Write-Host "`nStep 0a: Checking if Artifact Registry repository exists..." -ForegroundColor Yellow
        if (-not (Test-ArtifactRepository -RepositoryName $RepositoryName -Location $Location -Project $Project)) {
            New-ArtifactRepository -RepositoryName $RepositoryName -Location $Location -Project $Project
        } else {
            Write-Host "Repository '$RepositoryName' already exists" -ForegroundColor Green
        }
    }
    
    Write-Host "`nStep 0b: Configuring Docker authentication..." -ForegroundColor Yellow
    Set-DockerAuthentication -RegistryHost $RegistryHost
    Write-Host "Docker authentication configured successfully" -ForegroundColor Green

    # Build the Docker image
    Write-Host "`nStep 1: Building Docker image..." -ForegroundColor Yellow
    docker build -t "${ImageName}:${Tag}" ..
    
    if ($LASTEXITCODE -ne 0) {
        throw "Docker build failed with exit code $LASTEXITCODE"
    }
    
    Write-Host "Docker build completed successfully" -ForegroundColor Green
    
    # Tag the image for the registry
    $FullImageName = "${Registry}/${ImageName}:${Tag}"
    Write-Host "`nStep 2: Tagging image for registry..." -ForegroundColor Yellow
    Write-Host "Tagging as: $FullImageName" -ForegroundColor Cyan
    
    docker tag "${ImageName}:${Tag}" $FullImageName
    
    if ($LASTEXITCODE -ne 0) {
        throw "Docker tag failed with exit code $LASTEXITCODE"
    }
    
    Write-Host "Image tagged successfully" -ForegroundColor Green
    
    # Push the image to the registry
    Write-Host "`nStep 3: Pushing image to registry..." -ForegroundColor Yellow
    Write-Host "Pushing: $FullImageName" -ForegroundColor Cyan
    
    docker push $FullImageName
    
    if ($LASTEXITCODE -ne 0) {
        throw "Docker push failed with exit code $LASTEXITCODE"
    }
    
    Write-Host "Image pushed successfully" -ForegroundColor Green
    Write-Host "`nBuild and push completed successfully!" -ForegroundColor Green
    Write-Host "Image available at: $FullImageName" -ForegroundColor Cyan

} catch {
    Write-Host "`nError: $_" -ForegroundColor Red
    exit 1
}
