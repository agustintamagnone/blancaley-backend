# Infrastructure for running the Blancaley API on Kubernetes in Azure:
#   - a resource group that holds everything (terraform destroy deletes it all)
#   - an AKS cluster (Kubernetes) with one small node
#   - a managed PostgreSQL (Flexible Server) that the API uses
# The database only accepts connections from the cluster's outbound IP.

terraform {
  required_version = ">= 1.5"
  required_providers {
    azurerm = {
      source  = "hashicorp/azurerm"
      version = "~> 4.0"
    }
    random = {
      source  = "hashicorp/random"
      version = "~> 3.0"
    }
  }
}

provider "azurerm" {
  features {}
  subscription_id = var.subscription_id
}

# Some Azure names are global (e.g. <name>.postgres.database.azure.com), so add a random suffix
resource "random_string" "suffix" {
  length  = 5
  upper   = false
  special = false
}

# Generated here and stored only in the Terraform state; never written to git
resource "random_password" "db" {
  length           = 24
  special          = true
  override_special = "-_"
}

resource "azurerm_resource_group" "main" {
  name     = var.resource_group_name
  location = var.location
  tags     = var.tags
}

# ---------------- Kubernetes (AKS) ----------------

resource "azurerm_kubernetes_cluster" "main" {
  name                = "aks-${var.prefix}"
  location            = azurerm_resource_group.main.location
  resource_group_name = azurerm_resource_group.main.name
  dns_prefix          = "aks-${var.prefix}-${random_string.suffix.result}"
  sku_tier            = "Free" # control plane at no cost; you only pay for the node VM

  default_node_pool {
    name       = "system"
    node_count = var.node_count
    vm_size    = var.node_vm_size
  }

  identity {
    type = "SystemAssigned"
  }

  tags = var.tags
}

# The public IP the cluster uses for outgoing traffic (pods → database)
data "azurerm_public_ip" "aks_outbound" {
  name                = element(split("/", tolist(azurerm_kubernetes_cluster.main.network_profile[0].load_balancer_profile[0].effective_outbound_ips)[0]), 8)
  resource_group_name = azurerm_kubernetes_cluster.main.node_resource_group
}

# ---------------- PostgreSQL (managed resource) ----------------

resource "azurerm_postgresql_flexible_server" "main" {
  name                          = "psql-${var.prefix}-${random_string.suffix.result}"
  resource_group_name           = azurerm_resource_group.main.name
  location                      = azurerm_resource_group.main.location
  version                       = "16"
  sku_name                      = var.db_sku # burstable B1ms: the cheapest tier
  storage_mb                    = 32768
  backup_retention_days         = 7
  administrator_login           = var.db_admin_user
  administrator_password        = random_password.db.result
  public_network_access_enabled = true # reachable over the internet, but only from the IPs allowed below
  zone                          = "1"
  tags                          = var.tags
}

resource "azurerm_postgresql_flexible_server_database" "app" {
  name      = var.db_name
  server_id = azurerm_postgresql_flexible_server.main.id
  charset   = "UTF8"
  collation = "en_US.utf8"
}

# Only the AKS cluster may connect to the database
resource "azurerm_postgresql_flexible_server_firewall_rule" "aks" {
  name             = "allow-aks-outbound"
  server_id        = azurerm_postgresql_flexible_server.main.id
  start_ip_address = data.azurerm_public_ip.aks_outbound.ip_address
  end_ip_address   = data.azurerm_public_ip.aks_outbound.ip_address
}
