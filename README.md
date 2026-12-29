Bank Digital API

Este é um projeto de estudo onde desenvolvi uma API REST em Java com Spring Boot simulando um pequeno banco digital.

Aqui é possível:

cadastrar clientes

abrir contas bancárias

consultar informações

atualizar o status de uma conta

remover contas

listar todas as contas

-------

O projeto demonstra uma API REST com banco H2 local e PostgreSQL na AWS, integração ViaCEP e deploy automatizado em ECS Fargate.

O que eu aprendi / pratiquei com este projeto

Criar endpoints REST usando Spring Boot

Validar dados recebidos no backend

Consumir uma API externa para buscar CEP

Tratar erros e retornar mensagens de forma clara

Salvar localmente no H2 e usar PostgreSQL no ambiente AWS

Organizar a API em camadas (Controller, Service, Repository, DTO, Model)

Subir o projeto no Docker e ECS Fargate

Tecnologias Usadas

Java 21

Spring Boot 3

Spring Web

Spring Data JPA

H2 Database (desenvolvimento local)

PostgreSQL / Amazon RDS

Flyway

Spring Validation

Lombok

Docker

Terraform, Amazon ECR, ECS Fargate, ALB, CloudWatch e GitHub Actions OIDC

Integração ViaCEP

---

Validações

CPF/CNPJ: formato e dígitos verificadores válidos, além de único

Email válido

Data de nascimento no formato ISO

CEP obrigatório

Tipo de conta deve ser PF ou PJ
Tipo da conta deve corresponder ao documento do cliente

Verificação de conta temporária no serviço de abertura

Regras de Negócio

Cliente deve possuir CPF/CNPJ único

CEP é validado via API ViaCEP

Endereço é preenchido automaticamente

Ao abrir conta:

saldo inicial é 0

status inicial é TEMPORARIO

um cliente não pode ter mais de uma conta TEMPORARIO

Sobre o Docker neste projeto

---

O Docker permite:

Empacotar a API como uma imagem executável

Rodar a aplicação em qualquer ambiente sem configurar Java

Automatizar deploy em serviços AWS gerenciados

Garantir reprodutibilidade do ambiente

Facilitar CI/CD

Use um JDK 21, conforme definido no `pom.xml`. H2 e seu console são apenas para desenvolvimento local; o perfil AWS usa PostgreSQL/RDS e migrations Flyway.

---

Instruções de como iniciar o projeto

Rodar localmente (sua IDE de preferência):

mvn clean install
mvn spring-boot:run


Acessos:
API → http://localhost:8080/

H2 console → http://localhost:8080/h2-console

Persistência banco H2:
O banco está configurado no modo file. Localmente, os dados são salvos em:

`./data/banco-digital-db.mv.db`

O console H2 fica disponível em `http://localhost:8080/h2-console` apenas localmente.

---

## Deploy AWS (ambiente de aprendizagem)

A infraestrutura como código em `infra/terraform` cria ECR, ECS Fargate, ALB HTTPS, RDS PostgreSQL privado, Secrets Manager, CloudWatch e a role de deploy do GitHub Actions via OIDC. A pipeline valida PRs para `main`; após push ou execução manual na branch `main`, publica uma imagem imutável e atualiza o ECS.

**A API ainda não tem autenticação.** Para evitar exposição irrestrita, o Terraform exige um certificado ACM e pelo menos um CIDR IPv4 confiável para o ALB; não use `0.0.0.0/0`. Use apenas dados de teste até implementar autenticação/autorização. Esta configuração é para staging/aprendizagem: o RDS usa instância single-AZ e as tarefas Fargate ficam em subnets públicas com Security Group permitindo entrada apenas do ALB. Planeje a arquitetura privada/alta disponibilidade antes de produção. Recursos AWS geram custos enquanto estiverem ativos.

Flyway cria o schema PostgreSQL vazio; os registros do arquivo H2 local não são copiados para o RDS.

### Pré-requisitos

- Conta AWS e AWS CLI autenticado com permissões para criar os recursos descritos.
- Terraform 1.10 ou superior, Docker e um domínio DNS sob seu controle.
- Certificado ACM validado para o domínio da API, na mesma região AWS.
- Bucket S3 de state dedicado, com versionamento, criptografia e bloqueio de acesso público habilitados.

### Preparar a infraestrutura

1. Crie o bucket S3 dedicado ao state no console AWS; não use um bucket público ou compartilhado. O state contém a senha gerada do banco, então nunca o publique nem o comite.
2. Na pasta `infra/terraform`, copie `backend.hcl.example` para `backend.hcl`; informe o nome exclusivo do bucket e a região. Copie `terraform.tfvars.example` para `terraform.tfvars` e configure região, domínio, ARN do certificado ACM e seu IP confiável com `/32`.
3. Autentique o AWS CLI e inicialize/valide:

   ```bash
   aws sso login
   cd infra/terraform
   terraform init -backend-config=backend.hcl
   terraform fmt -check -recursive
   terraform validate
   terraform plan
   terraform apply
   ```

4. Configure o DNS do domínio da API para apontar ao `load_balancer_dns_name` retornado pelo Terraform (use alias/CNAME conforme seu provedor DNS).
5. Aplique primeiro a infraestrutura; depois faça merge/push em `main` para iniciar o primeiro deploy da aplicação.

O Terraform cria um provedor OIDC para GitHub quando não existir um ARN informado em `github_oidc_provider_arn`. O trust policy permite somente `main` deste repositório. Ao terminar a aplicação inicial, copie os outputs do Terraform para **Settings → Secrets and variables → Actions**:

| Tipo | Nome | Valor |
|---|---|---|
| Secret | `AWS_DEPLOY_ROLE_ARN` | Output `github_actions_role_arn` |
| Variable | `AWS_REGION` | Região escolhida |
| Variable | `ECR_REPOSITORY` | Output `ecr_repository_name` |
| Variable | `ECS_CLUSTER` | Output `ecs_cluster_name` |
| Variable | `ECS_SERVICE` | Output `ecs_service_name` |
| Variable | `ECS_TASK_DEFINITION_FAMILY` | Output `ecs_task_definition_family` |
| Variable | `ECS_CONTAINER_NAME` | Output `ecs_container_name` |

O primeiro serviço ECS pode não iniciar até a primeira imagem ser publicada pela pipeline. Para visualizar os logs, use o grupo `/ecs/bank-digital-api-staging` no CloudWatch. Para destruir o ambiente de aprendizagem, primeiro desative a proteção contra exclusão do RDS (`deletion_protection`) e considere o snapshot final; a exclusão pode gerar custos de armazenamento de snapshots.

### Segurança ainda necessária para produção

- Implementar autenticação/autorização antes de remover o allowlist de IPs ou abrir o ALB à Internet.
- Configurar proteção do branch `main`, aprovação para deploy e revisão de mudanças de infraestrutura.
- Migrar tarefas para subnets privadas e planejar disponibilidade, recuperação e custos do banco.
- Não usar o banco H2 local em containers ou ambientes distribuídos.

---

ENDPOINTS
1. Criar Cliente

POST /clientes

Body utilizado:
```
{
  "nomeCompleto": "Manoel",
  "cpfCnpj": "529.982.247-25",
  "email": "manoellb@hotmail.com",
  "dataNascimento": "1999-01-04",
  "endereco": {
    "cep": "08295-539"
  }
}

```
Response 201 Created SUCESSO
```
{
  "id": "5cd272df-afb5-4128-90bd-579b94467c0f",
  "nomeCompleto": "Manoel Fonseca",
  "cpfCnpj": "*********25",
  "email": "manoelbg@hotmail.com",
  "dataNascimento": "1999-01-04",
  "endereco": {
    "cep": "08295-539",
    "logradouro": "Rua FX",
    "bairro": "Conjunto H",
    "localidade": "São Paulo",
    "uf": "SP"
  }
}

```
Response ERRO 409 - CPF/CNPJ já cadastrado
```
{
  "error": "409 CONFLICT",
  "message": "CPF/CNPJ já cadastrado"
}

```
Response ERRO 400 - CEP inválido
```
{
  "error": "400 BAD_REQUEST",
  "message": "CEP inválido ou não encontrado"
}
```
2. Abrir Conta

POST /contas

Body utilizado:
```
{
  "clienteId": "b4c0d95e-5cb2-489a-8857-13ae5cb2b65c",
  "tipoConta": "PF"
}
```

Response 201 Created SUCESSO
```
{
  "idConta": "9a66386f-1d73-4fa9-9e07-902c67a6c1d2",
  "tipoConta": "PF",
  "status": "TEMPORARIO",
  "saldo": 0.0,
  "dataCriacao": "2025-10-28T23:10:21.123Z",
  "dataAtualizacao": null,
  "clienteId": "b4c0d95e-5cb2-489a-8857-13ae5cb2b65c",
  "nomeCliente": "Manoel",
  "cpfCnpj": "*********25"
}
```
Response ERRO 404 - Cliente não encontrado
```
{
  "error": "Not Found",
  "message": "Cliente não encontrado"
}
```

Response ERRO 400 - Cliente já possui conta temporária
```
{
  "error": "Bad Request",
  "message": "Cliente já possui conta temporária"
}
```

Response ERRO 400 - Tipo de conta inválido
```
{
  "error": "Bad Request",
  "message": "Tipo de conta inválido. Use PF ou PJ"
}
```
3. Consultar Conta

GET /contas/{idConta}

Response 200 OK
```
{
  "idConta": "9a66386f-1d73-4fa9-9e07-902c67a6c1d2",
  "tipoConta": "PF",
  "status": "TEMPORARIO",
  "saldo": 0.0,
  "dataCriacao": "2025-10-28T23:10:21.123Z",
  "dataAtualizacao": null,
  "clienteId": "b4c0d95e-5cb2-489a-8857-13ae5cb2b65c",
  "nomeCliente": "Manoel",
  "cpfCnpj": "*********25"
}
```

Response ERRO 404 - Conta não encontrada
```
{
  "error": "Not Found",
  "message": "Conta não encontrada"
}
```
4. Atualizar Status da Conta

PUT /contas/{idConta}/status?status=APROVADA

Response 200 OK
```
{
  "idConta": "9a66386f-1d73-4fa9-9e07-902c67a6c1d2",
  "tipoConta": "PF",
  "status": "APROVADA",
  "saldo": 0.0,
  "dataCriacao": "2025-10-28T23:10:21.123Z",
  "dataAtualizacao": "2025-10-28T23:20:05.987Z",
  "clienteId": "b4c0d95e-5cb2-489a-8857-13ae5cb2b65c",
  "nomeCliente": "Manoel",
  "cpfCnpj": "*********25"
}
```

Response ERRO 400 - Status inválido
```
{
  "error": "Bad Request",
  "message": "Status inválido. Use APROVADA ou REPROVADA"
}
```
5. Remover Conta

DELETE /contas/{idConta}

Response 204 No Content
(sem body)

Response ERRO 404 - Conta não encontrada
```
{
  "error": "Not Found",
  "message": "Conta não encontrada"
}
```
6. Listar Contas

GET /contas

Response 200 OK

[
  ```
  { 
    "idConta": "9a66386f-1d73-4fa9-9e07-902c67a6c1d2",
    "tipoConta": "PF",
    "status": "TEMPORARIO",
    "saldo": 0.0,
    "clienteId": "b4c0d95e-5cb2-489a-8857-13ae5cb2b65c"
  },
  {
    "idConta": "c0b255e9-1fd2-470e-bd93-0d62adcef2d1",
    "tipoConta": "PJ",
    "status": "APROVADA",
    "saldo": 0.0,
    "clienteId": "a993728f-a12b-4fae-a587-3c1df7435d19"
  }
  ```
 ]

O pipeline e a infraestrutura AWS são configurados para staging. Autenticação/autorização ainda precisa ser implementada antes de permitir acesso público à API.
