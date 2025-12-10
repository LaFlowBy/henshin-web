output "cluster_host" {
  description = "The cluster host/endpoint"
  value       = minikube_cluster.docker.host
}

output "cluster_client_certificate" {
  description = "Client certificate"
  value       = minikube_cluster.docker.client_certificate
  sensitive   = true
}

output "cluster_client_key" {
  description = "Client key"
  value       = minikube_cluster.docker.client_key
  sensitive   = true
}

output "cluster_ca_certificate" {
  description = "Cluster CA certificate"
  value       = minikube_cluster.docker.cluster_ca_certificate
  sensitive   = true
}

output "cluster_name" {
  description = "The name of the cluster"
  value       = var.cluster_name
}