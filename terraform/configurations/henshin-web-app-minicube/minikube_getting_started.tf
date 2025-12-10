variable "kubernetes_version" {
  description = "Kubernetes version to use"
  default     = "v1.26.3"
}

variable "cert_manager_issuer_email" {
  description = "Email address used to create certificates"
  type        = string
}

variable "keycloak_admin_password" {
  description = "Keycloak Admin Password"
  type        = string
  sensitive   = true
  default     = "admin"
}

variable "postgres_postgres_password" {
  description = "Keycloak Postgres DB Postgres (Admin) Password"
  type        = string
  sensitive   = true
  default     = "admin"
}

variable "postgres_password" {
  description = "Keycloak Postgres DB Password"
  type        = string
  sensitive   = true
  default     = "admin"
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
  default     = "gcr.io/henshin-web-2/henshin-web-model-transformation:latest"
}

variable "landing_page_image" {
  description = "Docker image for the landing page"
  type        = string
  default     = "theiacloud/theia-cloud-landing-page:1.1.0-next"
}

variable "cluster_name" {
  description = "The name of the Minikube cluster"
  type        = string
  default     = "henshin-web-cluster"
}

variable "cpus" {
  description = "Number of CPUs to allocate to minikube"
  type        = number
  default     = 4
}

variable "memory" {
  description = "Amount of memory to allocate to minikube"
  type        = string
  default     = "8192mb"
}

variable "disk_size" {
  description = "Disk size to allocate to minikube"
  type        = string
  default     = "51200mb"
}

variable "driver" {
  description = "Driver to use for minikube (docker, virtualbox, hyperv, etc.)"
  type        = string
  default     = "docker"
}

provider "minikube" {
  kubernetes_version = var.kubernetes_version
}

# Create Minikube cluster
module "cluster" {
  source = "../../modules/cluster_creation/minikube/"

  cluster_name       = var.cluster_name
  cpus              = var.cpus
  disk_size         = var.disk_size
  memory            = var.memory
  driver            = var.driver
  kubernetes_version = var.kubernetes_version
}

provider "kubernetes" {
  host                   = module.cluster.cluster_host
  client_certificate     = module.cluster.cluster_client_certificate
  client_key             = module.cluster.cluster_client_key
  cluster_ca_certificate = module.cluster.cluster_ca_certificate
}

provider "kubectl" {
  load_config_file       = false
  host                   = module.cluster.cluster_host
  client_certificate     = module.cluster.cluster_client_certificate
  client_key             = module.cluster.cluster_client_key
  cluster_ca_certificate = module.cluster.cluster_ca_certificate
}

resource "kubernetes_persistent_volume" "minikube" {

  depends_on = [module.cluster]

  metadata {
    name = "minikube-volume"
  }
  spec {
    storage_class_name = "manual"
    capacity = {
      storage = "16Gi"
    }
    access_modes = ["ReadWriteOnce"]
    persistent_volume_source {
      host_path {
        path = "/data/theia-cloud"
      }
    }
  }
}

provider "helm" {
  kubernetes {
    host                   = module.cluster.cluster_host
    client_certificate     = module.cluster.cluster_client_certificate
    client_key             = module.cluster.cluster_client_key
    cluster_ca_certificate = module.cluster.cluster_ca_certificate
  }
}

# Get cluster host information
module "host" {
  depends_on = [module.cluster]
  source = "matti/urlparse/external"
  url    = module.cluster.cluster_host
}

# Local values
locals {
  hostname = "${module.host.host}.nip.io"
}

# Install Helm charts (cert-manager, nginx-ingress, keycloak, theia-cloud)
module "helm" {
  source = "../../modules/helm"

  depends_on = [module.host]

  install_ingress_controller   = false
  cert_manager_issuer_email    = var.cert_manager_issuer_email
  cert_manager_cluster_issuer  = "theia-cloud-selfsigned-issuer"
  cert_manager_common_name     = local.hostname
  hostname                     = local.hostname
  keycloak_admin_password      = var.keycloak_admin_password
  postgresql_enabled           = true
  postgres_postgres_password   = var.postgres_postgres_password
  postgres_password            = var.postgres_password
  postgresql_storageClass      = "manual"
  postgresql_volumePermissions = true
  service_type                 = "ClusterIP"
  cloudProvider                = "MINIKUBE"
  
  # Custom app configuration
  app_name                     = var.app_name
  app_id                       = var.app_id
  theia_docker_image          = var.theia_docker_image
  landing_page_image          = var.landing_page_image
}

# Keycloak provider configuration
provider "keycloak" {
  client_id                = "admin-cli"
  username                 = "admin"
  password                 = var.keycloak_admin_password
  url                      = "https://${local.hostname}/keycloak"
  tls_insecure_skip_verify = true # only for minikube self signed
  initial_login            = false
  client_timeout           = 60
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
