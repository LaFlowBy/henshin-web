#!/bin/bash
# Deployment script for Theia Cloud on Minikube (Linux/macOS)
# Run this script after configuring your terraform.tfvars file

set -e

echo "🚀 Starting Theia Cloud deployment on Minikube..."

# Check if required tools are installed
command -v minikube >/dev/null 2>&1 || {
    echo "❌ minikube is not installed. Please install Minikube first."
    echo "Visit: https://minikube.sigs.k8s.io/docs/start/"
    exit 1
}

command -v terraform >/dev/null 2>&1 || {
    echo "❌ terraform is not installed. Please install Terraform first."
    echo "Visit: https://www.terraform.io/downloads.html"
    exit 1
}

command -v kubectl >/dev/null 2>&1 || {
    echo "❌ kubectl is not installed. Please install kubectl first."
    echo "Visit: https://kubernetes.io/docs/tasks/tools/install-kubectl/"
    exit 1
}

command -v helm >/dev/null 2>&1 || {
    echo "❌ helm is not installed. Please install Helm first."
    echo "Visit: https://helm.sh/docs/intro/install/"
    exit 1
}

echo "✅ All required tools are installed."

# Check if terraform.tfvars exists
if [ ! -f "terraform.tfvars" ]; then
    echo "❌ terraform.tfvars file not found."
    echo "Please create terraform.tfvars with required variables."
    echo "Example:"
    echo 'cert_manager_issuer_email = "your-email@example.com"'
    echo 'keycloak_admin_password = "your-secure-password"'
    echo 'app_name = "My Henshin Web App"'
    exit 1
fi

echo "✅ terraform.tfvars file found."

# Check if Minikube is running
if ! minikube status >/dev/null 2>&1; then
    echo "🔄 Minikube is not running. Starting Minikube..."
    minikube start --driver=docker --cpus=4 --memory=8192 --disk-size=51200mb
    echo "✅ Minikube started successfully."
else
    echo "✅ Minikube is already running."
fi

# Enable required addons
echo "🔄 Enabling required Minikube addons..."
minikube addons enable ingress
minikube addons enable storage-provisioner
minikube addons enable default-storageclass

echo "🔄 Initializing Terraform..."
terraform init

echo "🔄 Planning Terraform deployment..."
terraform plan

echo "🔄 Applying Terraform configuration..."
terraform apply -auto-approve

echo "✅ Deployment completed successfully!"

# Show output information
echo ""
echo "🎉 Your Theia Cloud application has been deployed!"
echo ""
terraform output

echo ""
echo "📋 Next steps:"
echo "1. In a new terminal, run: minikube tunnel"
echo "2. Access your application using the URLs shown above"
echo "3. Use the demo user credentials for testing"
echo ""
echo "💡 Tip: Run 'minikube dashboard' to access the Kubernetes dashboard"

# Optional: Start minikube tunnel if not already running
read -p "Do you want to start minikube tunnel now? (y/N): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "🔄 Starting Minikube tunnel..."
    echo "Note: This will run in the foreground. Press Ctrl+C to stop."
    minikube tunnel
fi