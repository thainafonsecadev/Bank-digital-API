variable "project_name" {
  description = "Short application identifier used in AWS resource names."
  type        = string
  default     = "bank-digital-api"
}

variable "environment" {
  description = "Deployment environment."
  type        = string
  default     = "staging"
}

variable "aws_region" {
  description = "AWS region. The ACM certificate must be issued in this region."
  type        = string
  default     = "us-east-1"
}

variable "vpc_cidr" {
  description = "CIDR block for the application VPC."
  type        = string
  default     = "10.20.0.0/16"
}

variable "allowed_ingress_cidrs" {
  description = "Trusted client CIDRs allowed to reach HTTPS on the load balancer. Do not use 0.0.0.0/0 before authentication is enabled."
  type        = list(string)

  validation {
    condition     = length(var.allowed_ingress_cidrs) > 0 && alltrue([for cidr in var.allowed_ingress_cidrs : can(cidrnetmask(cidr)) && cidr != "0.0.0.0/0"])
    error_message = "Provide at least one valid, trusted IPv4 CIDR (for example your public IP with /32)."
  }
}

variable "api_domain_name" {
  description = "DNS name covered by the ACM certificate and pointed to the load balancer."
  type        = string

  validation {
    condition     = can(regex("^[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", var.api_domain_name))
    error_message = "Provide a valid fully-qualified API domain name."
  }
}

variable "acm_certificate_arn" {
  description = "ARN of an ACM certificate in aws_region, matching the API DNS name."
  type        = string

  validation {
    condition     = can(regex("^arn:aws[a-zA-Z-]*:acm:[^:]+:[0-9]{12}:certificate/.+$", var.acm_certificate_arn))
    error_message = "Provide a valid ACM certificate ARN in the selected AWS region for api_domain_name."
  }
}

variable "database_name" {
  description = "PostgreSQL database name."
  type        = string
  default     = "bankdigital"
}

variable "database_username" {
  description = "Application database username."
  type        = string
  default     = "bankapp"
}

variable "github_repository" {
  description = "GitHub repository allowed to deploy, in owner/name format."
  type        = string
  default     = "thainafonsecadev/Bank-digital-API"
}

variable "github_oidc_provider_arn" {
  description = "Existing GitHub Actions OIDC provider ARN, if already configured in this AWS account. Leave empty to create it."
  type        = string
  default     = ""
}

variable "postgres_instance_class" {
  description = "RDS PostgreSQL instance size. db.t4g.micro is intended for a low-cost learning environment."
  type        = string
  default     = "db.t4g.micro"
}
