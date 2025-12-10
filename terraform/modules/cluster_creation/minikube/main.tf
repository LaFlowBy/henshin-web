variable "cluster_name" {
  description = "Name of the minikube cluster"
  type        = string
  default     = "minikube"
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
  description = "Driver to use for minikube (virtualbox, docker, hyperv, etc.)"
  type        = string
  default     = "docker"
}

variable "kubernetes_version" {
  description = "Kubernetes version to use"
  type        = string
  default     = "v1.26.3"
}

# Create Minikube cluster
resource "minikube_cluster" "docker" {
  cluster_name = var.cluster_name
  driver       = var.driver
  cpus         = var.cpus
  memory       = var.memory
  disk_size    = var.disk_size
  
  # Enable necessary addons for Theia Cloud
  addons = [
    "default-storageclass",
    "storage-provisioner",
    "ingress"
  ]
}