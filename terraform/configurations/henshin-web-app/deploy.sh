#!/bin/bash

# Deployment script for Theia Cloud on GKE
# Run this script after configuring your terraform.tfvars file

set -e

echo "🚀 Starting Theia Cloud deployment on GKE..."

# Check if required tools are installed
check_tool() {
    if ! command -v $1 &> /dev/null; then
        echo "❌ $1 is not installed. Please install it first."
        exit 1
    fi
}

echo "🔍 Checking required tools..."
check_tool "gcloud"
check_tool "terraform"
check_tool "kubectl"

# Check if terraform.tfvars exists
if [ ! -f "terraform.tfvars" ]; then
    echo "❌ terraform.tfvars not found. Please create it from terraform.tfvars.example"
    exit 1
fi

echo "✅ All tools are available"

# Initialize Terraform
echo "🔧 Initializing Terraform..."
terraform init

# Validate configuration
echo "🔍 Validating Terraform configuration..."
terraform validate

# Plan deployment
echo "📋 Planning deployment..."
terraform plan -out=tfplan

# Ask for confirmation
echo "🤔 Do you want to proceed with the deployment? (y/N)"
read -r response
if [[ ! "$response" =~ ^[Yy]$ ]]; then
    echo "❌ Deployment cancelled"
    exit 0
fi

# Apply configuration
echo "🚀 Deploying infrastructure..."
terraform apply tfplan

# Get outputs
echo "✅ Deployment completed!"
echo ""
echo "📊 Deployment Summary:"
echo "===================="
terraform output

echo ""
echo "🎉 Your Theia application is now available!"
echo "🌐 Application URL: $(terraform output -raw application_url)"
echo "🔐 Keycloak Admin: $(terraform output -raw keycloak_admin_url)"
echo ""
echo "👥 Demo users:"
echo "   - Username: foo, Password: demo123"
echo "   - Username: bar, Password: demo456"
echo ""
echo "⏰ It may take a few minutes for SSL certificates to be issued."
