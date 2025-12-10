# Main Terraform configuration for your Theia app deployment on GKE

variable "project_id" {
  description = "The GCE project id"
  type        = string
}

variable "location" {
  description = "The zone of the created cluster"
  type        = string
  default     = "europe-west3-c"
}

variable "cluster_name" {
  description = "The name of the GKE cluster"
  type        = string
  default     = "henshin-web-cluster"
}

variable "cert_manager_issuer_email" {
  description = "Email address used to create certificates"
  type        = string
}

variable "keycloak_admin_password" {
  description = "Keycloak Admin Password"
  type        = string
  sensitive   = true
}

variable "postgres_postgres_password" {
  description = "Keycloak Postgres DB Postgres (Admin) Password"
  type        = string
  sensitive   = true
}

variable "postgres_password" {
  description = "Keycloak Postgres DB Password"
  type        = string
  sensitive   = true
}

variable "app_name" {
  description = "Name of your Theia application"
  type        = string
  default     = "Henshin Web"
}

variable "app_id" {
  description = "Unique identifier for your application"
  type        = string
  default     = "henshin-web-2"
}

variable "theia_docker_image" {
  description = "Docker image for your Theia application"
  type        = string
  default     = "theiacloud/theia-cloud-demo:1.1.0-next"
}

variable "landing_page_image" {
  description = "Docker image for the landing page"
  type        = string
  default     = "theiacloud/theia-cloud-landing-page:1.1.0-next"
}

variable "domain_name" {
  description = "Custom domain name (optional). If not provided, will use GCP external IP with sslip.io"
  type        = string
  default     = ""
}

# Google Cloud Provider
provider "google" {
  project = var.project_id
  zone    = var.location
}

# Create GKE cluster
module "cluster" {
  source = "../../modules/cluster_creation/gke/"

  project_id   = var.project_id
  location     = var.location
  cluster_name = var.cluster_name
}

# Reserve static external IP for the ingress
resource "google_compute_address" "host_ip" {
  depends_on = [module.cluster]
  name       = "${var.cluster_name}-nginx-ip"
}

# Helm provider configuration
provider "helm" {
  kubernetes {
    host                   = module.cluster.cluster_host
    token                  = module.cluster.cluster_token
    cluster_ca_certificate = module.cluster.cluster_ca_certificate
  }
}

# Kubectl provider configuration
provider "kubectl" {
  load_config_file       = false
  host                   = module.cluster.cluster_host
  token                  = module.cluster.cluster_token
  cluster_ca_certificate = module.cluster.cluster_ca_certificate
}

# Install Helm charts (cert-manager, nginx-ingress, keycloak, theia-cloud)
module "helm" {
  source = "../../modules/helm"

  install_ingress_controller  = true
  cert_manager_issuer_email   = var.cert_manager_issuer_email
  cert_manager_cluster_issuer = "letsencrypt-prod"
  cert_manager_common_name    = local.hostname
  hostname                    = local.hostname
  keycloak_admin_password     = var.keycloak_admin_password
  postgresql_enabled          = true
  postgres_postgres_password  = var.postgres_postgres_password
  postgres_password           = var.postgres_password
  loadBalancerIP              = google_compute_address.host_ip.address
  
  # Custom app configuration
  app_name                    = var.app_name
  app_id                      = var.app_id
  theia_docker_image         = var.theia_docker_image
  landing_page_image         = var.landing_page_image
}

# Keycloak provider configuration
provider "keycloak" {
  client_id      = "admin-cli"
  username       = "admin"
  password       = var.keycloak_admin_password
  url            = "https://${local.hostname}/keycloak"
  initial_login  = false
  client_timeout = 60
}

# Configure Keycloak realm and users
module "keycloak" {
  source = "../../modules/keycloak"

  depends_on = [module.helm]

  hostname                        = local.hostname
  keycloak_test_user_foo_password = "demo123"
  keycloak_test_user_bar_password = "demo456"
  valid_redirect_uri              = "https://${local.hostname}/*"
}

# Local values
locals {
  hostname = var.domain_name != "" ? var.domain_name : "${google_compute_address.host_ip.address}.sslip.io"
}
