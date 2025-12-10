#!/usr/bin/env pwsh

# Navigate to the terraform configuration directory
Set-Location -Path "$PSScriptRoot\..\terraform\configurations\henshin-web-app"

# Set the Google OAuth access token and destroy terraform resources
Write-Host "Setting Google OAuth token and destroying Terraform resources..." -ForegroundColor Red
$env:GOOGLE_OAUTH_ACCESS_TOKEN = (gcloud auth print-access-token)
terraform destroy -auto-approve

# Return to the original directory
Set-Location -Path "$PSScriptRoot\.."