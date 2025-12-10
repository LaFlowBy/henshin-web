# Henshin Web Model Transformation - Minikube Deployment

This directory contains Terraform configuration for deploying the Henshin Web Model Transformation application on a local Minikube cluster.

## Prerequisites

Before you begin, ensure you have the following tools installed:

- **Minikube** (v1.25.0 or later) - [Installation Guide](https://minikube.sigs.k8s.io/docs/start/)
- **Terraform** (v1.4.0 or later) - [Installation Guide](https://www.terraform.io/downloads.html)
- **kubectl** - [Installation Guide](https://kubernetes.io/docs/tasks/tools/install-kubectl/)
- **Helm** (v3.0 or later) - [Installation Guide](https://helm.sh/docs/intro/install/)
- **Docker** (if using docker driver) - [Installation Guide](https://docs.docker.com/get-docker/)

## Quick Start

1. **Configure your deployment**

   ```bash
   cp terraform.tfvars.example terraform.tfvars
   # Edit terraform.tfvars with your values
   ```

2. **Deploy on Windows**

   ```cmd
   deploy.bat
   ```

   **Deploy on Linux/macOS**

   ```bash
   chmod +x deploy.sh destroy.sh
   ./deploy.sh
   ```

3. **Access your application**
   - The deployment script will show you the URLs to access your application
   - You may need to run `minikube tunnel` in a separate terminal for external access

## Configuration

### Required Variables

Edit `terraform.tfvars` and set these required variables:

```hcl
cert_manager_issuer_email = "your-email@example.com"
keycloak_admin_password = "your-secure-password"
```

### Optional Variables

You can customize these optional variables:

- `app_name` - Name of your application (default: "Henshin Web")
- `app_id` - Unique identifier (default: "henshin-web-2")
- `cluster_name` - Minikube cluster name (default: "henshin-web-cluster")
- `cpus` - CPU allocation for Minikube (default: 4)
- `memory` - Memory allocation (default: "8192mb")
- `disk_size` - Disk size (default: "51200mb")
- `driver` - Minikube driver (default: "docker")

### Docker Images

The deployment uses these default images:

- **Theia Application**: `gcr.io/henshin-web-2/henshin-web-model-transformation:latest`
- **Landing Page**: `theiacloud/theia-cloud-landing-page:1.1.0-next`

You can override these in `terraform.tfvars`:

```hcl
theia_docker_image = "your-registry/your-image:tag"
landing_page_image = "your-registry/landing-page:tag"
```

## Architecture

The Minikube deployment includes:

- **Minikube Cluster** - Local Kubernetes cluster
- **Cert-Manager** - Certificate management (self-signed for local development)
- **Keycloak** - Identity and access management
- **PostgreSQL** - Database for Keycloak
- **Theia Cloud** - Cloud IDE platform
- **Your Henshin Application** - Model transformation application

## Access URLs

After deployment, you'll have access to:

- **Application**: `https://<minikube-ip>.nip.io/trynow/`
- **Keycloak Admin**: `https://<minikube-ip>.nip.io/keycloak/`

## Demo Users

The deployment creates two demo users for testing:

- **Username**: `foo`, **Password**: `demo123`
- **Username**: `bar`, **Password**: `demo456`

## Minikube Tunnel

For external access to your application, you need to run:

```bash
minikube tunnel
```

This command needs to stay running in a separate terminal while you use the application.

## Troubleshooting

### Common Issues

1. **Minikube won't start**

   ```bash
   minikube delete
   minikube start --driver=docker
   ```

2. **Application not accessible**

   - Ensure `minikube tunnel` is running
   - Check that all pods are running: `kubectl get pods --all-namespaces`

3. **Resource constraints**

   - Increase Minikube resources: edit `cpus`, `memory`, and `disk_size` in `terraform.tfvars`

4. **Certificate issues**
   - The deployment uses self-signed certificates, so you may see browser warnings
   - This is normal for local development

### Useful Commands

```bash
# Check Minikube status
minikube status

# Access Kubernetes dashboard
minikube dashboard

# View application logs
kubectl logs -n theia-cloud -l app=theia-cloud

# Check all pods
kubectl get pods --all-namespaces

# Access Minikube shell
minikube ssh
```

## Cleanup

To destroy the deployment:

**Windows:**

```cmd
destroy.bat
```

**Linux/macOS:**

```bash
./destroy.sh
```

This will:

1. Destroy all Terraform-managed resources
2. Optionally stop the Minikube cluster
3. Optionally delete the Minikube cluster completely

## Differences from GKE Deployment

| Feature         | GKE                          | Minikube                   |
| --------------- | ---------------------------- | -------------------------- |
| Load Balancer   | Google Cloud Load Balancer   | ClusterIP + tunnel         |
| Certificates    | Let's Encrypt                | Self-signed                |
| Ingress         | nginx-ingress + LoadBalancer | Minikube ingress addon     |
| Storage         | Google Cloud disks           | hostPath volumes           |
| External Access | Automatic via GCP            | Requires `minikube tunnel` |

## Support

For issues specific to:

- **Minikube**: [Minikube GitHub Issues](https://github.com/kubernetes/minikube/issues)
- **Theia Cloud**: [Theia Cloud Documentation](https://github.com/eclipsesource/theia-cloud)
- **This deployment**: Check the Terraform outputs and Kubernetes events
