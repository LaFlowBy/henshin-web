output "cluster_name" {
  description = "Name of the Minikube cluster"
  value       = module.cluster.cluster_name
}

output "cluster_endpoint" {
  description = "Minikube cluster endpoint"
  value       = module.cluster.cluster_host
  sensitive   = true
}

output "cluster_ip" {
  description = "Minikube cluster IP address"
  value       = module.host.host
}

output "application_url" {
  description = "URL to access your Theia application"
  value       = "https://${local.hostname}/trynow/"
}

output "keycloak_admin_url" {
  description = "URL to access Keycloak admin console"
  value       = "https://${local.hostname}/keycloak/"
}

output "hostname" {
  description = "The hostname used for the deployment"
  value       = local.hostname
}

output "demo_users" {
  description = "Demo user credentials for testing"
  value = {
    user1 = {
      username = "foo"
      password = "demo123"
    }
    user2 = {
      username = "bar" 
      password = "demo456"
    }
  }
  sensitive = true
}

output "minikube_status" {
  description = "Instructions to access the application"
  value = "To access your application, make sure minikube tunnel is running: 'minikube tunnel'"
}

# Local values for outputs
locals {
  hostname = "${module.host.host}.nip.io"
}

