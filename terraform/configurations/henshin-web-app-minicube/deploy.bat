@echo off
REM Deployment script for Theia Cloud on Minikube (Windows)
REM Run this script after configuring your terraform.tfvars file

echo 🚀 Starting Theia Cloud deployment on Minikube...

REM Check if required tools are installed
where minikube >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo ❌ minikube is not installed. Please install Minikube first.
    echo Visit: https://minikube.sigs.k8s.io/docs/start/
    exit /b 1
)

where terraform >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo ❌ terraform is not installed. Please install Terraform first.
    echo Visit: https://www.terraform.io/downloads.html
    exit /b 1
)

where kubectl >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo ❌ kubectl is not installed. Please install kubectl first.
    echo Visit: https://kubernetes.io/docs/tasks/tools/install-kubectl/
    exit /b 1
)

where helm >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo ❌ helm is not installed. Please install Helm first.
    echo Visit: https://helm.sh/docs/intro/install/
    exit /b 1
)

echo ✅ All required tools are installed.

REM Check if terraform.tfvars exists
if not exist "terraform.tfvars" (
    echo ❌ terraform.tfvars file not found.
    echo Please create terraform.tfvars with required variables.
    echo Example:
    echo cert_manager_issuer_email = "your-email@example.com"
    echo keycloak_admin_password = "your-secure-password"
    echo app_name = "My Henshin Web App"
    exit /b 1
)

echo ✅ terraform.tfvars file found.

REM Check if Minikube is running
minikube status >nul 2>nul
if %ERRORLEVEL% neq 0 (
    echo 🔄 Minikube is not running. Starting Minikube...
    minikube start --driver=docker --cpus=4 --memory=8192 --disk-size=51200mb
    if %ERRORLEVEL% neq 0 (
        echo ❌ Failed to start Minikube.
        exit /b 1
    )
    echo ✅ Minikube started successfully.
) else (
    echo ✅ Minikube is already running.
)

REM Enable required addons
echo 🔄 Enabling required Minikube addons...
minikube addons enable ingress
minikube addons enable storage-provisioner
minikube addons enable default-storageclass

echo 🔄 Initializing Terraform...
terraform init
if %ERRORLEVEL% neq 0 (
    echo ❌ Terraform initialization failed.
    exit /b 1
)

echo 🔄 Planning Terraform deployment...
terraform plan
if %ERRORLEVEL% neq 0 (
    echo ❌ Terraform plan failed.
    exit /b 1
)

echo 🔄 Applying Terraform configuration...
terraform apply -auto-approve
if %ERRORLEVEL% neq 0 (
    echo ❌ Terraform apply failed.
    exit /b 1
)

echo ✅ Deployment completed successfully!

REM Start minikube tunnel in background for LoadBalancer services
echo 🔄 Starting Minikube tunnel for external access...
echo Note: You may need to run 'minikube tunnel' in a separate terminal for external access.

REM Show output information
echo.
echo 🎉 Your Theia Cloud application has been deployed!
echo.
terraform output

echo.
echo 📋 Next steps:
echo 1. In a new terminal, run: minikube tunnel
echo 2. Access your application using the URLs shown above
echo 3. Use the demo user credentials for testing
echo.
echo 💡 Tip: Run 'minikube dashboard' to access the Kubernetes dashboard

pause