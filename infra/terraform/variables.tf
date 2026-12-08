variable "subscription_id" {
  description = "Azure subscription ID (az account show --query id -o tsv)"
  type        = string
}

variable "location" {
  description = "Azure region; Azure for Students only allows some regions"
  type        = string
  default     = "spaincentral"
}

variable "resource_group_name" {
  description = "Resource group that holds everything"
  type        = string
  default     = "rg-blancaley-seminar"
}

variable "prefix" {
  description = "Short name used in resource names"
  type        = string
  default     = "blancaley"
}

variable "node_count" {
  description = "Number of Kubernetes nodes"
  type        = number
  default     = 1
}

variable "node_vm_size" {
  description = "VM size of each node; B-series is not offered to Azure for Students in these regions, D2s_v4 (2 vCPU / 8 GB) is the smallest allowed"
  type        = string
  default     = "Standard_D2s_v4"
}

variable "db_sku" {
  description = "PostgreSQL Flexible Server size"
  type        = string
  default     = "B_Standard_B1ms"
}

variable "db_admin_user" {
  description = "PostgreSQL admin user name"
  type        = string
  default     = "blancaley"
}

variable "db_name" {
  description = "Database the API uses"
  type        = string
  default     = "blancaley"
}

variable "tags" {
  description = "Tags on every resource"
  type        = map(string)
  default = {
    project = "blancaley"
    purpose = "upm-cloud-seminar"
  }
}
