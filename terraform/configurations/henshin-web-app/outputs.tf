output "cluster_name" {
  description = "Name of the GKE cluster"
  value       = module.cluster.cluster_name
}

output "cluster_endpoint" {
  description = "GKE cluster endpoint"
  value       = module.cluster.cluster_host
  sensitive   = true
}

output "external_ip" {
  description = "External IP address for the application"
  value       = google_compute_address.host_ip.address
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
