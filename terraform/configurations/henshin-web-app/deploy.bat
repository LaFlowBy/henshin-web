@echo off
REM Deployment script for Theia Cloud on GKE (Windows)
REM Run this script after configuring your terraform.tfvars file

echo 🚀 Starting Theia Cloud deployment on GKE...

REM Check if required tools are installed
where gcloud >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo ❌ gcloud is not installed. Please install Google Cloud SDK first.
    exit /b 1
)

where terraform >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo ❌ terraform is not installed. Please install Terraform first.
    exit /b 1
)

where kubectl >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo ❌ kubectl is not installed. Please install kubectl first.
    exit /b 1
)

echo ✅ All tools are available

REM Check if terraform.tfvars exists
if not exist "terraform.tfvars" (
    echo ❌ terraform.tfvars not found. Please create it from terraform.tfvars.example
    exit /b 1
)

REM Initialize Terraform
echo 🔧 Initializing Terraform...
terraform init
if %ERRORLEVEL% neq 0 (
    echo ❌ Terraform initialization failed
    exit /b 1
)

REM Validate configuration
echo 🔍 Validating Terraform configuration...
terraform validate
if %ERRORLEVEL% neq 0 (
    echo ❌ Terraform validation failed
    exit /b 1
)

REM Plan deployment
echo 📋 Planning deployment...
terraform plan -out=tfplan
if %ERRORLEVEL% neq 0 (
    echo ❌ Terraform planning failed
    exit /b 1
)

REM Ask for confirmation
echo 🤔 Do you want to proceed with the deployment? (y/N)
set /p response=
if /i not "%response%"=="y" (
    echo ❌ Deployment cancelled
    exit /b 0
)

REM Apply configuration
echo 🚀 Deploying infrastructure...
terraform apply tfplan
if %ERRORLEVEL% neq 0 (
    echo ❌ Deployment failed
    exit /b 1
)

REM Get outputs
echo ✅ Deployment completed!
echo.
echo 📊 Deployment Summary:
echo ====================
terraform output

echo.
echo 🎉 Your Theia application is now available!
for /f "delims=" %%i in ('terraform output -raw application_url') do set APP_URL=%%i
for /f "delims=" %%i in ('terraform output -raw keycloak_admin_url') do set KEYCLOAK_URL=%%i
echo 🌐 Application URL: %APP_URL%
echo 🔐 Keycloak Admin: %KEYCLOAK_URL%
echo.
echo 👥 Demo users:
echo    - Username: foo, Password: demo123
echo    - Username: bar, Password: demo456
echo.
echo ⏰ It may take a few minutes for SSL certificates to be issued.
