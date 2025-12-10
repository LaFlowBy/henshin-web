#!/bin/bash
# Destruction script for Theia Cloud on Minikube (Linux/macOS)

set -e

echo "🗑️ Starting Theia Cloud cleanup on Minikube..."

echo "🔄 Destroying Terraform resources..."
terraform destroy -auto-approve

echo "✅ Terraform resources destroyed successfully!"

# Ask if user wants to stop minikube
read -p "Do you want to stop Minikube cluster as well? (y/N): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "🔄 Stopping Minikube cluster..."
    minikube stop
    echo "✅ Minikube stopped."
    
    read -p "Do you want to delete the Minikube cluster completely? (y/N): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        echo "🗑️ Deleting Minikube cluster..."
        minikube delete
        echo "✅ Minikube cluster deleted."
    fi
else
    echo "ℹ️ Minikube cluster left running."
fi

echo "✅ Cleanup completed!"