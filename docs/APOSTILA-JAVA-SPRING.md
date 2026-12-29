# Apostila de Java e Spring Boot

## Aprendendo a aplicação Banco Digital por dentro

Este material acompanha o código deste projeto. A ideia é entender como as partes se conectam e por que existem, para que depois você consiga construir uma aplicação semelhante começando por uma necessidade sua.

> **Escopo:** este arquivo é material de estudo. Os exemplos explicam o código da aplicação; não são instruções para alterar sua infraestrutura.

---

## 1. O que estamos construindo?

O projeto é uma **API REST**. Uma API permite que outro programa converse com o nosso sistema usando HTTP. O cliente pode ser um navegador, aplicativo de celular, outro servidor ou uma ferramenta como Postman.

Por exemplo, para pedir a abertura de uma conta, o cliente envia:

```http
POST /contas
Content-Type: application/json
```

```json
{
  "clienteId": "b4c0d95e-5cb2-489a-8857-13ae5cb2b65c",
  "tipoConta": "PF"
}
```

A aplicação recebe o pedido, valida os dados, aplica as regras do banco, grava a conta e devolve uma resposta em JSON.

O caminho principal dos dados é:

```text
Aplicativo/Postman
        │ pedido HTTP com JSON
        ▼
Controller ── interpreta URL, método HTTP e corpo
        ▼
DTO/Validação ── confere o formato recebido
        ▼
Service ── aplica as regras do negócio
        ▼
Repository ── consulta ou grava entidades
        ▼
JPA/Hibernate ── traduz objetos Java em operações SQL
        ▼
Banco de dados
```

A resposta percorre o caminho de volta. O Spring transforma objetos Java em JSON e define o status HTTP da resposta.

---

## 2. Java, Spring e Spring Boot

### Java

Java é a linguagem usada para escrever as regras e estruturas do programa. Em Java declaramos classes, campos, métodos, interfaces e tipos.

### Spring

Spring é um conjunto de bibliotecas e ferramentas para desenvolver aplicações Java. Ele ajuda a:

- receber pedidos web;
- criar e conectar os componentes da aplicação;
- validar dados;
- integrar com bancos de dados;
- tratar erros;
- configurar transações.

### Spring Boot

Spring Boot facilita a configuração e a inicialização de aplicações que usam Spring. O projeto declara as dependências no `pom.xml`, e o Boot configura automaticamente vários componentes a partir delas.

Ao iniciar a classe `BancoDigitalApplication`, o Spring Boot cria o contexto da aplicação: um ambiente que registra e administra os objetos usados pelo sistema.

---

## 3. Conceitos básicos de Java usados no projeto

### Classe e objeto

Uma **classe** é um molde. Um **objeto** é uma instância concreta criada a partir desse molde.

`Conta` é uma classe. Uma conta específica, com seu próprio identificador, saldo e cliente, é um objeto `Conta`.

### Campos e métodos

Campos guardam os dados de um objeto:

```java
private BigDecimal saldo;
```

Métodos descrevem ações:

```java
public Conta consultarConta(UUID idConta) {
    // procurar e devolver uma conta
}
```

### Construtor

Um construtor é chamado quando um objeto é criado. No `ContaService`, o construtor recebe seus repositories:

```java
public ContaService(ContaRepository contaRepository,
                    ClienteRepository clienteRepository) {
    this.contaRepository = contaRepository;
    this.clienteRepository = clienteRepository;
}
```

### Interface

Uma interface declara operações sem necessariamente implementar seus detalhes. `ContaRepository` é uma interface; o Spring Data JPA cria uma implementação para ela durante a inicialização.

### Enum

Um `enum` representa um conjunto limitado de opções. Neste projeto:

- `TipoConta`: `PF` ou `PJ`;
- `StatusConta`: `TEMPORARIO`, `APROVADA` ou `REPROVADA`.

Enums são úteis quando um valor só pode pertencer a uma lista conhecida.

### Tipos importantes

- **`UUID`**: identificador único, usado aqui para cliente e conta.
- **`BigDecimal`**: representa valores decimais com precisão, apropriado para dinheiro. `double` pode introduzir erros de arredondamento.
- **`Optional<T>`**: representa um valor que pode estar presente ou ausente. Por exemplo, uma busca pode retornar `Optional<Conta>` vazio quando a conta não existe.
- **`List<Conta>`**: lista cujos elementos são contas. O trecho `<Conta>` informa o tipo dos elementos.
- **`String`**: texto.
- **`Instant`**: instante no tempo, normalmente armazenado e transmitido em UTC.

### Modificadores

- `public`: acessível a partir de outras partes do programa.
- `private`: acessível apenas dentro da classe.
- `final`: depois de atribuído, o campo não pode apontar para outro objeto.
- `static`: pertence à classe, em vez de pertencer a cada objeto.

Por exemplo, repositories são campos `private final` no serviço: o serviço depende deles, mas não deve substituí-los depois de construído.

---

## 4. Pastas e responsabilidades

A organização principal está em `src/main/java/com/thainafonsecadev/bancodigital/`.

| Pasta | Responsabilidade | Exemplos deste projeto |
|---|---|---|
| `Controller/` | Receber pedidos HTTP e montar respostas | `ContaController`, `ClienteController` |
| `DTO/` | Definir dados de entrada e saída da API | `ContaRequest`, `ClienteResponse` |
| `Exception/` | Representar e tratar erros HTTP | `GlobalExceptionHandler`, `ErrorResponse` |
| `Model/` | Representar dados persistidos e seus relacionamentos | `Conta`, `Client`, `Endereco` |
| `Repository/` | Oferecer operações de acesso ao banco | `ContaRepository`, `ClienteRepository` |
| `Service/` | Aplicar regras de negócio e coordenar operações | `ContaService`, `ViaCepService` |
| `Validation/` | Implementar validações específicas | `DocumentoValidator` |

Outras pastas:

```text
src/
├── main/
│   ├── java/       código Java da aplicação
│   └── resources/  configurações e outros recursos
└── test/
    └── java/       testes automatizados
```

Em `src/main/resources/`:

- `application.yml`: configurações para os perfis local e AWS;
- `db/migration/`: scripts SQL versionados do Flyway.

Na raiz:

- `pom.xml`: configura Maven, Java e dependências;
- `Dockerfile`: descreve a imagem da aplicação;
- `README.md`: documentação do projeto;
- `.github/workflows/`: pipeline do GitHub Actions;
- `infra/terraform/`: descrição da infraestrutura AWS.

As últimas pastas são ferramentas de build, documentação e operação; não são camadas Java da API.

---

## 5. O que são anotações?

Anotações são metadados escritos com `@`. Elas indicam informações que ferramentas podem interpretar.

Exemplos:

```java
@RestController
public class ContaController { ... }
```

O Spring lê `@RestController` e registra a classe como controller. Já:

```java
@NotBlank
private String nome;
```

é lida pelo Jakarta Validation para verificar o campo.

Uma anotação não substitui a lógica do programa. Ela informa ao framework como tratar uma classe, método, parâmetro ou campo.

As anotações ficam em lugares diferentes:

- acima da classe: descrevem a classe;
- acima do método: descrevem uma operação;
- junto a um parâmetro: descrevem como obter ou validar aquele valor;
- acima de um campo: descrevem aquele dado.

---

## 6. Controllers e anotações HTTP

O `ContaController` conecta as rotas HTTP aos métodos Java.

### `@RestController`

Marca a classe como controller REST. Os valores retornados pelos métodos são transformados em respostas, geralmente JSON.

### `@RequestMapping`

Define o prefixo comum das rotas:

```java
@RequestMapping("/contas")
```

Um método com `@GetMapping("/{idConta}")` terá como rota final `/contas/{idConta}`.

### Mapeamentos HTTP

- `@GetMapping`: consulta dados.
- `@PostMapping`: cria um recurso ou inicia uma ação.
- `@PutMapping`: atualiza um recurso.
- `@DeleteMapping`: remove um recurso.

No projeto:

| Método HTTP | Rota | Operação |
|---|---|---|
| `POST` | `/contas` | Abre uma conta |
| `GET` | `/contas/{idConta}` | Consulta uma conta |
| `PUT` | `/contas/{idConta}/status?status=APROVADA` | Atualiza o status |
| `DELETE` | `/contas/{idConta}` | Remove uma conta temporária |
| `GET` | `/contas` | Lista contas |
| `POST` | `/clientes` | Cria um cliente |

### `@RequestBody`

Pede ao Spring que leia o corpo JSON e transforme-o em um objeto Java:

```java
@RequestBody ContaRequest request
```

### `@PathVariable`

Obtém uma variável que está no caminho:

```java
@GetMapping("/{idConta}")
public ContaResponse consultarConta(@PathVariable UUID idConta)
```

Em `/contas/9a66386f-...`, o valor do trecho `{idConta}` é convertido para `UUID`.

### `@RequestParam`

Obtém um parâmetro que aparece depois do `?`:

```java
@RequestParam String status
```

Assim, em `...?status=APROVADA`, o método recebe `"APROVADA"`.

### `@ResponseStatus`

Define o status HTTP da resposta:

```java
@ResponseStatus(HttpStatus.CREATED)
```

Isso faz uma criação bem-sucedida responder com `201 Created`. O DELETE usa `204 No Content`, significando que a operação deu certo e não há corpo de resposta.

---

## 7. DTOs e validação de entrada

DTO significa **Data Transfer Object**. Um DTO define quais dados a API recebe ou devolve.

- `ContaRequest`: dados necessários para pedir abertura de conta.
- `ClienteRequest`: dados necessários para cadastrar cliente.
- `ContaResponse` e `ClienteResponse`: dados que a aplicação escolhe devolver.

DTOs são separados dos models porque o formato público da API não precisa ser igual à estrutura interna do banco. Por exemplo, o CPF/CNPJ completo é armazenado internamente, mas as respostas mascaram o documento.

### `@Valid`

Ativa a validação de um objeto:

```java
@RequestBody @Valid ContaRequest request
```

O Spring verifica as regras de validação antes de executar o método. Se alguma falhar, retorna um erro e o processamento normal não continua.

Em `ClienteRequest`, o campo `endereco` também tem `@Valid`. Isso faz o Spring validar o objeto aninhado `EnderecoRequest` e o CEP que está dentro dele.

### `@NotBlank`

Para textos. O valor não pode ser `null`, vazio ou conter apenas espaços.

```java
@NotBlank
private String nomeCompleto;
```

### `@NotNull`

O objeto não pode ser `null`. É apropriado para valores que não são texto, como `UUID`:

```java
@NotNull
private UUID clienteId;
```

### `@Email`

Verifica se o texto tem formato de e-mail. Não confirma que o endereço existe ou que a pessoa é dona dele.

### `@Pattern`

Verifica se um texto combina com uma expressão regular:

```java
@Pattern(regexp = "(?i)PF|PJ")
private String tipoConta;
```

`(?i)` torna a comparação indiferente a maiúsculas e minúsculas.

### Formato versus regra de negócio

As anotações no DTO ajudam a verificar presença e formato. A verificação dos dígitos do CPF/CNPJ é uma regra mais específica e está na classe `DocumentoValidator`.

---

## 8. Models, JPA e Hibernate

Uma entidade é um objeto que o sistema persiste no banco. O JPA define as anotações de mapeamento; Hibernate é a implementação usada pelo projeto para executar esse mapeamento.

### Anotações JPA em `Conta`

- `@Entity`: a classe representa uma entidade persistida.
- `@Table(name = "conta")`: o nome da tabela é `conta`.
- `@Id`: marca a chave primária.
- `@GeneratedValue`: indica que o identificador é gerado automaticamente.
- `@Column`: configura uma coluna, como nome, obrigatoriedade, precisão ou escala.
- `@Enumerated(EnumType.STRING)`: salva o nome do enum, como `"APROVADA"`.
- `@ManyToOne`: muitas contas podem pertencer ao mesmo cliente.
- `@JoinColumn(name = "cliente_id")`: configura a coluna da chave estrangeira.
- `@CreationTimestamp`: Hibernate preenche a data de criação.
- `@UpdateTimestamp`: Hibernate atualiza a data de modificação.

Em dinheiro, a entidade usa `BigDecimal` com precisão e escala definidas. A escala `2` permite armazenar duas casas decimais.

### Relacionamento entre entidades

O modelo representa:

```text
Um Client pode estar associado a várias Contas.
Uma Conta pertence a um Client.
Um Client pode ter um Endereco associado.
```

Quando o serviço salva uma entidade, o Hibernate traduz o objeto e seus campos em SQL.

### Construtores do Lombok

Entidades JPA precisam de um construtor sem argumentos. O projeto usa Lombok para gerá-lo em `Conta`.

---

## 9. Repositories: conversar com o banco

`ContaRepository` estende:

```java
JpaRepository<Conta, UUID>
```

Isso diz que o repository trabalha com a entidade `Conta`, cuja chave primária é um `UUID`. O Spring Data fornece operações comuns sem você escrever SQL:

- `findById(id)`: procura pelo identificador;
- `findAll()`: lista registros;
- `save(conta)`: salva ou atualiza;
- `delete(conta)`: remove;
- `count()`: conta registros.

O Spring Data também deriva consultas do nome de métodos. Por exemplo:

```java
existsByCliente_IdAndStatus(clienteId, status)
```

quer dizer “verifique se existe uma conta para este ID de cliente com este status”.

### Consultas explícitas

Quando é necessário controle maior, o repository pode declarar uma consulta:

```java
@Query("select c from Conta c where c.idConta = :id")
Optional<Conta> findByIdForUpdate(@Param("id") UUID id);
```

Essa consulta é JPQL: usa nomes de entidades e propriedades Java (`Conta`, `idConta`), não os nomes físicos de tabela e coluna.

- `@Query`: declara a consulta.
- `@Param`: associa o parâmetro da consulta a um argumento Java.
- `@Lock(LockModeType.PESSIMISTIC_WRITE)`: pede ao banco um bloqueio para proteger uma operação concorrente.

---

## 10. Services e regras de negócio

O `ContaService` coordena as operações de conta. A abertura, por exemplo:

1. Busca e bloqueia o cliente na transação.
2. Converte o texto recebido em `TipoConta`.
3. Confere se PF/PJ combina com o documento do cliente.
4. Verifica se já há uma conta temporária.
5. Cria a conta com saldo zero e status temporário.
6. Salva a conta pelo repository.

### `@Service`

Registra a classe como componente de serviço do Spring. O Spring cria o objeto e permite que outros componentes o recebam.

### `@Transactional`

Executa um método dentro de uma transação do banco:

```java
@Transactional
public Conta abrirConta(...) { ... }
```

Uma transação agrupa operações. A ideia é concluir todas com sucesso ou desfazer as alterações quando ocorre um erro durante o processamento.

`@Transactional(readOnly = true)` sinaliza que o método é uma consulta e não pretende modificar dados.

### Concorrência

Imagine dois pedidos de abertura chegando ao mesmo tempo para o mesmo cliente. Sem coordenação, os dois poderiam verificar “não existe conta temporária” antes de qualquer um gravar. O bloqueio do cliente ajuda a serializar essa decisão por cliente.

---

## 11. Injeção de dependência

O `ContaService` precisa dos repositories, mas não os cria diretamente. Ele os recebe pelo construtor:

```java
public ContaService(ContaRepository contaRepository,
                    ClienteRepository clienteRepository) {
    this.contaRepository = contaRepository;
    this.clienteRepository = clienteRepository;
}
```

O Spring cria os componentes e fornece as dependências. Isso se chama **injeção de dependência**.

Benefícios:

- as dependências ficam visíveis no construtor;
- o serviço não precisa saber como criar um repository;
- testes podem fornecer objetos simulados em vez de conectar ao banco.

Como o serviço tem um único construtor, não é necessário colocar `@Autowired` nele.

---

## 12. Exceções e respostas de erro

Se uma conta não existe, o serviço lança uma exceção com o status apropriado:

```java
throw new ResponseStatusException(
    HttpStatus.NOT_FOUND,
    "Conta não encontrada"
);
```

### `@RestControllerAdvice`

Marca uma classe como tratadora global de erros de controllers REST.

### `@ExceptionHandler`

Associa um método a um tipo de exceção:

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
```

O `GlobalExceptionHandler` converte erros em respostas HTTP organizadas. `ErrorResponse` define o formato que a API devolve para essas respostas.

Alguns status HTTP comuns:

- `200 OK`: pedido concluído.
- `201 Created`: novo recurso criado.
- `204 No Content`: operação concluída sem corpo de resposta.
- `400 Bad Request`: dados ou parâmetros inválidos.
- `404 Not Found`: recurso não encontrado.
- `409 Conflict`: conflito, como CPF/CNPJ já cadastrado.
- `502 Bad Gateway`: falha ao depender de um serviço externo, como o ViaCEP.

---

## 13. O controller de cliente e uma decisão arquitetural

O `ContaController` delega suas regras ao `ContaService`. Já `ClienteController` executa parte das validações e da criação diretamente e acessa `ClienteRepository`.

Isso funciona, mas significa que responsabilidades estão distribuídas de modo diferente entre os dois fluxos. Em uma evolução da aplicação, poderia existir um `ClienteService` para concentrar as regras de cliente, deixando o controller responsável principalmente pelo HTTP.

Separar camadas não é apenas criar pastas: é garantir que cada parte tenha um motivo claro para mudar.

---

## 14. ViaCEP e chamadas externas

`ViaCepService` consulta um serviço externo usando `RestTemplate`.

O fluxo é:

1. Remove caracteres de formatação do CEP.
2. Confere se sobraram oito dígitos.
3. Monta a URL do ViaCEP.
4. Faz a requisição HTTP.
5. Converte o JSON da resposta em `Endereco`.
6. Devolve erro HTTP apropriado se o CEP não for encontrado ou se o serviço estiver indisponível.

O `RestTemplate` é disponibilizado como bean na classe principal e tem limites de tempo para conexão e leitura. Isso evita que uma chamada externa fique esperando indefinidamente.

---

## 15. Classe principal e configuração do Spring

### `@SpringBootApplication`

Marca a classe de entrada do Spring Boot. Ela ativa configuração automática, configuração da aplicação e busca componentes no pacote da classe e nos subpacotes.

Por isso, a classe principal fica no pacote raiz `com.thainafonsecadev.bancodigital`: controllers, services e repositories estão abaixo dele.

### `main`

```java
public static void main(String[] args) {
    SpringApplication.run(BancoDigitalApplication.class, args);
}
```

É o ponto de entrada Java que inicia a aplicação.

### `@Bean`

Registra como componente Spring um objeto criado por um método:

```java
@Bean
public RestTemplate restTemplate(RestTemplateBuilder builder) { ... }
```

O objeto retornado pode ser injetado em `ViaCepService`.

---

## 16. Lombok: anotações que geram código Java

Lombok reduz código repetitivo durante a compilação. Ele gera métodos e construtores a partir de anotações:

- `@Getter`: gera getters.
- `@Setter`: gera setters.
- `@NoArgsConstructor`: gera construtor sem argumentos.
- `@AllArgsConstructor`: gera construtor com os campos.
- `@Data`: combina getters, setters, `toString`, `equals`, `hashCode` e outros métodos.

Essas anotações não são do Spring e não substituem JPA. Elas são processadas durante a compilação para produzir código Java.

---

## 17. Configuração, Maven e banco de dados

### `pom.xml`

É o arquivo de configuração do Maven. Define:

- o projeto e sua versão;
- Java 21;
- dependências como Spring Web, Spring Data JPA, Validation, Actuator, Flyway e drivers de banco;
- plugins usados para compilar ou empacotar.

Maven pode baixar dependências, compilar, rodar testes e criar o arquivo executável.

Comandos comuns:

```bash
mvn test
mvn clean verify
mvn spring-boot:run
```

### Perfis em `application.yml`

Um perfil permite usar configurações diferentes sem mudar o código:

- `local`: H2 para desenvolvimento.
- `aws`: PostgreSQL através das variáveis de ambiente `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`.

No perfil AWS, Hibernate valida o schema em vez de modificá-lo automaticamente. Isso ajuda a detectar divergências entre as entidades e o banco.

### Flyway e migrations

Flyway mantém mudanças de schema como scripts SQL versionados:

```text
src/main/resources/db/migration/V1__create_bank_schema.sql
```

Quando Flyway inicia, verifica quais migrations já foram executadas e aplica as que faltam. Isso torna a criação do schema repetível.

O schema inicial não migra automaticamente os dados do arquivo H2 local para PostgreSQL; são tarefas diferentes.

### Actuator e health check

Spring Boot Actuator oferece informações operacionais. Neste projeto, o endpoint de health permite verificar se a aplicação está pronta para receber tráfego:

```text
/actuator/health/readiness
```

Ele é usado pelo balanceador de carga e também é testado.

---

## 18. Testes automatizados

Os testes ficam em `src/test/java`, seguindo os pacotes da aplicação.

### `@Test`

Marca um método como teste JUnit.

### Teste unitário do serviço

`ContaServiceTest` testa as regras do serviço sem iniciar toda a aplicação. Mockito simula os repositories:

- `mock(...)`: cria um objeto simulado.
- `when(...).thenReturn(...)`: define o que o mock deve devolver.
- `verify(...)`: verifica se uma operação ocorreu.
- `never()`: verifica que uma operação não ocorreu.
- `assertThrows(...)`: verifica que o código lança uma exceção.
- `assertEquals(...)`: compara o resultado esperado com o resultado real.

Exemplo conceitual: simular que já existe conta temporária e verificar que `save` não é chamado.

### Teste de integração

`@SpringBootTest` inicia o contexto real do Spring para testar se componentes, banco, JPA e Flyway trabalham juntos.

- `@Autowired`: injeta o objeto gerenciado pelo Spring no teste.
- `@AutoConfigureMockMvc`: configura pedidos HTTP simulados, sem iniciar um servidor externo.
- `MockMvc`: executa pedidos de teste como `GET /actuator/health/readiness`.

### Teste de validação

`DocumentoValidatorTest` verifica documentos conhecidos como válidos e casos que devem ser rejeitados.

Uma boa cobertura inclui:

1. caminho feliz;
2. entrada inválida;
3. recurso ausente;
4. conflito de regra;
5. dependência externa indisponível.

---

## 19. `DocumentoValidator`: Java sem Spring

`DocumentoValidator` é uma classe comum, sem `@Service`. Seus métodos são estáticos e não dependem de banco, HTTP ou outros componentes.

O método `isValid`:

1. normaliza o texto, mantendo apenas números;
2. verifica o tamanho;
3. rejeita sequências repetidas;
4. calcula e compara os dígitos verificadores.

Não é necessário registrar no Spring todo código Java. Use um bean Spring quando o objeto precisa ser administrado/injetado pelo Spring; uma função auxiliar independente pode ser uma classe Java simples.

---

## 20. Docker, pipeline e Terraform: ferramentas ao redor do Java

Essas ferramentas apoiam a execução e a publicação, mas não são camadas da API:

- **Dockerfile:** empacota a aplicação e suas dependências de execução em uma imagem.
- **GitHub Actions:** executa automaticamente build, testes e passos de deploy.
- **Terraform:** descreve recursos de infraestrutura para criação na AWS.
- **ECR:** armazena imagens Docker.
- **ECS Fargate:** executa containers sem administrar diretamente um servidor.
- **RDS:** serviço gerenciado de banco relacional.

Conhecer essas ferramentas é útil para entender como o código chega a um ambiente remoto, mas primeiro vale dominar o fluxo Java → Controller → Service → Repository → banco.

---

## 21. Como pensar uma funcionalidade nova

Use esta sequência como roteiro:

### Passo 1 — Escreva a regra

Exemplo: “Uma conta aprovada não pode ser removida”.

### Passo 2 — Defina o contrato HTTP

Qual método e rota? Que dados entram? O que deve sair? Qual status HTTP será devolvido?

### Passo 3 — Crie ou ajuste o DTO

Defina somente os dados que a API precisa receber ou responder. Acrescente validações de formato e presença.

### Passo 4 — Ajuste o Model

Se a regra exige guardar um dado, pense em qual entidade e campo o representam.

### Passo 5 — Ajuste o Repository

Veja se os métodos existentes bastam. Adicione uma consulta apenas quando precisar.

### Passo 6 — Implemente a regra no Service

O serviço coordena a busca, as validações de negócio e a persistência.

### Passo 7 — Conecte no Controller

O controller recebe a requisição, chama o serviço e escolhe a resposta HTTP.

### Passo 8 — Trate erros e escreva testes

Teste o comportamento normal e os casos que devem falhar. Rode `mvn test`.

---

## 22. Exercícios para praticar

Tente responder ou implementar estes exercícios sem copiar o código de imediato:

1. Qual método e rota são chamados para listar contas? Qual classe recebe o pedido?
2. O que acontece quando `clienteId` está ausente no JSON de abertura de conta?
3. Por que `ContaResponse` é diferente da entidade `Conta`?
4. Em qual camada você colocaria a regra “não permitir saldo negativo”?
5. O que o `Optional` comunica no retorno de `findById`?
6. O que muda entre `@NotBlank` e `@NotNull`?
7. Como o erro de conta inexistente vira uma resposta HTTP 404?
8. Escreva um teste em que `contaRepository.findById` devolva uma conta aprovada e a remoção seja rejeitada.
9. Desenhe o caminho de um `POST /clientes` desde o JSON até o `save`.
10. Adicione no papel uma regra de negócio e identifique quais camadas precisariam participar.

### Resumo para guardar

- **Controller:** HTTP.
- **DTO:** contrato de entrada e saída.
- **Service:** regra do negócio.
- **Repository:** acesso a dados.
- **Model/Entity:** dados persistidos.
- **Validation:** formato e regras específicas de validação.
- **Exception handler:** padronização de erros.
- **Spring:** cria e conecta os componentes.
- **JPA/Hibernate:** relaciona objetos Java e banco relacional.
- **Teste:** comprova comportamentos de forma repetível.

Você não precisa decorar todas as anotações. Aprenda a perguntar: **quem lê esta anotação, em que objeto ela atua e qual comportamento ela configura?** Essa pergunta ajuda a descobrir o papel de qualquer anotação nova.
