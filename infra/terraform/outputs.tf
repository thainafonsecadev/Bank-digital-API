output "api_url" {
  description = "HTTPS load balancer URL. Configure DNS and point it to the ALB."
  value       = "https://${var.api_domain_name}"
}

output "load_balancer_dns_name" {
  value = aws_lb.application.dns_name
}

output "ecr_repository_url" {
  value = aws_ecr_repository.application.repository_url
}

output "ecr_repository_name" {
  value = aws_ecr_repository.application.name
}

output "ecs_cluster_name" {
  value = aws_ecs_cluster.main.name
}

output "ecs_service_name" {
  value = aws_ecs_service.application.name
}

output "ecs_task_definition_family" {
  value = aws_ecs_task_definition.application.family
}

output "ecs_container_name" {
  value = local.name
}

output "github_actions_role_arn" {
  value = aws_iam_role.github_actions.arn
}

output "database_secret_arn" {
  description = "Secret ARN; the secret value is never output."
  value       = aws_secretsmanager_secret.database.arn
}
