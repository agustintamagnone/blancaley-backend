output "resource_group_name" {
  value = azurerm_resource_group.main.name
}

output "aks_cluster_name" {
  value = azurerm_kubernetes_cluster.main.name
}

output "aks_outbound_ip" {
  description = "IP the database firewall allows"
  value       = data.azurerm_public_ip.aks_outbound.ip_address
}

output "db_host" {
  value = azurerm_postgresql_flexible_server.main.fqdn
}

output "db_name" {
  value = azurerm_postgresql_flexible_server_database.app.name
}

output "db_username" {
  value = azurerm_postgresql_flexible_server.main.administrator_login
}

# terraform output -raw db_password (only to create the Kubernetes Secret)
output "db_password" {
  value     = random_password.db.result
  sensitive = true
}

output "get_credentials_command" {
  description = "Configures kubectl to talk to the cluster"
  value       = "az aks get-credentials --resource-group ${azurerm_resource_group.main.name} --name ${azurerm_kubernetes_cluster.main.name}"
}
