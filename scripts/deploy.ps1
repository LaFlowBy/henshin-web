#!/usr/bin/env pwsh

# Navigate to the terraform configuration directory
Set-Location -Path "$PSScriptRoot\..\terraform\configurations\henshin-web-app"

# Set the Google Cloud project
Write-Host "Setting Google Cloud project to henshin-web-2..." -ForegroundColor Green
gcloud config set project henshin-web-2

# Initialize terraform
Write-Host "Initializing Terraform..." -ForegroundColor Green
terraform init

# Set the Google OAuth access token and apply terraform configuration
Write-Host "Setting Google OAuth token and applying Terraform configuration..." -ForegroundColor Green
$env:GOOGLE_OAUTH_ACCESS_TOKEN = (gcloud auth print-access-token)
terraform apply -auto-approve

# Return to the original directory
Set-Location -Path "$PSScriptRoot\.."