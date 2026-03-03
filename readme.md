# Energy Safe API

API REST para gestao de consumo de energia com autenticacao JWT, autorizacao por papeis e protecao de arquitetura por testes ArchUnit.

## Sumario

1. [Visao Geral](#visao-geral)
2. [Stack Tecnica](#stack-tecnica)
3. [Arquitetura e Regras Obrigatorias](#arquitetura-e-regras-obrigatorias)
4. [Estrutura de Pastas](#estrutura-de-pastas)
5. [Modelo de Dados](#modelo-de-dados)
6. [Configuracao de Ambiente](#configuracao-de-ambiente)
7. [Como Rodar](#como-rodar)
8. [Contratos da API](#contratos-da-api)
9. [Seguranca](#seguranca)
10. [Tratamento de Erros](#tratamento-de-erros)
11. [Testes e Qualidade](#testes-e-qualidade)
12. [Guia de Evolucao](#guia-de-evolucao)
13. [Definition of Done](#definition-of-done)
14. [Troubleshooting](#troubleshooting)
15. [Divida Tecnica Conhecida](#divida-tecnica-conhecida)

## Visao Geral

Este servico oferece:

- cadastro e login de usuarios
- emissao e validacao de token JWT
- CRUD de registros de consumo (`registro_consumo`)
- documentacao OpenAPI via Swagger
- validacao automatica de principios arquiteturais com ArchUnit

## Stack Tecnica

- Java 17
- Spring Boot 3.3.11
- Spring Web
- Spring Security + Method Security (`@PreAuthorize`)
- Spring Data JPA
- Flyway
- Oracle (execucao padrao)
- H2 (testes)
- JUnit 5 + Mockito + MockMvc
- ArchUnit (governanca arquitetural)
- Maven Wrapper (`mvnw`)

## Arquitetura e Regras Obrigatorias

O projeto segue arquitetura em camadas:

- `controller`: camada HTTP
- `service`: regras de negocio/orquestracao
- `repository`: persistencia
- `entity`: modelo JPA
- `dto` e `controller.payload`: contratos de API
- `security`: autenticacao/autorizacao
- `config`: configuracoes globais
- `exception`: tratamento global de erros

### Fluxo de requisicao autenticada

```text
Cliente HTTP
  -> SecurityFilterChain
    -> JwtAuthenticationFilter
      -> CustomUserDetailsService
        -> UserRepository
  -> Controller
    -> Service
      -> Repository
        -> Banco
```

### Regras arquiteturais validadas automaticamente

Arquivo: `src/test/java/br/com/fiap/energy_safe/architecture/ArchitectureValidationTest.java`

Principais regras bloqueadas por teste:

- classes `*Controller` devem ser `@RestController`
- classes `*Service` devem ser `@Service`
- classes `*Repository` devem ser interfaces e ficar em pacote permitido
- `controller` nao pode depender de `repository` ou `entity`
- `service` nao pode depender de pacote `controller`
- `repository` so pode ser consumido por `service` e `security`
- endpoints devem ter `@PreAuthorize` (exceto controllers explicitamente publicos)
- proibido `@Autowired` em campo (injeccao por construtor)
- `service` nao pode depender de tipos web (`org.springframework.web..`, `jakarta.servlet..`)
- `GlobalExceptionHandler` deve existir em `exception` com `@ControllerAdvice`
- arquitetura em camadas com restricoes de acesso entre camadas

## Estrutura de Pastas

```text
src/main/java/br/com/fiap/energy_safe
  |- config
  |- controller
  |   |- payload
  |- dto
  |- entity
  |- exception
  |- repository
  |- security
  |   |- user
  |- service

src/main/resources
  |- application.properties
  |- db/migration

src/test/java/br/com/fiap/energy_safe
  |- architecture
  |- controller
  |- integration
  |- security
  |- service
```

## Modelo de Dados

### `tb_users`

- `id`
- `username` (unico)
- `password` (hash BCrypt)
- `role` (`USER`, `ADMIN`)

### `registro_consumo`

- `id`
- `local`
- `consumo_kwh`
- `data_hora`
- `alerta`

Migracoes atuais:

- `V2__create_tb_users.sql`
- `V3__create_registro_consumo.sql`
- `V4__crate_sequences.sql`

## Configuracao de Ambiente

Arquivo principal: `src/main/resources/application.properties`

Propriedades importantes:

- `server.port`
- `spring.datasource.*`
- `spring.jpa.*`
- `spring.flyway.*`
- `jwt.secret`
- `jwt.expiration`
- `springdoc.swagger-ui.path`

Arquivo de testes: `src/test/resources/application-test.properties`

- usa banco H2 em memoria
- flyway desabilitado nos testes

## Como Rodar

### Pre-requisitos

- JDK 17 instalado
- `JAVA_HOME` apontando para o JDK 17

### Execucao local

```bash
# Windows
.\mvnw.cmd spring-boot:run
```

Aplicacao: `http://localhost:8080`

Swagger UI: `http://localhost:8080/swagger-ui.html`

### Build e execucao por jar

```bash
.\mvnw.cmd clean package -DskipTests
java -jar target/energy-safe-0.0.1-SNAPSHOT.jar
```

### Docker

```bash
docker build -t energy-safe .
docker run --rm -p 8080:8080 energy-safe
```

## Contratos da API

### Endpoints publicos

- `POST /auth/register`
- `POST /auth/login`
- `GET /whoiam`
- `GET /swagger-ui/**`
- `GET /swagger-ui.html`
- `GET /v3/api-docs/**`

### Endpoints protegidos

- `GET /consumo` -> `USER` ou `ADMIN`
- `GET /consumo/{id}` -> `USER` ou `ADMIN`
- `POST /consumo` -> `ADMIN`
- `PUT /consumo/{id}` -> `USER` ou `ADMIN`
- `DELETE /consumo/{id}` -> `ADMIN`

### Exemplo rapido de autenticacao

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"admin1","password":"123456","role":"ADMIN"}'
```

Resposta esperada:

```json
{"token":"<jwt>"}
```

Uso do token:

```http
Authorization: Bearer <jwt>
```

## Seguranca

- autenticacao stateless com JWT
- senha persistida com BCrypt
- autorizacao por papeis (`USER`, `ADMIN`)
- politicas em `SecurityConfig` + `@PreAuthorize`

## Tratamento de Erros

Handler global: `GlobalExceptionHandler`

Mapeamentos principais:

- `ResourceNotFoundException` -> `404 Not Found`
- `MethodArgumentNotValidException` -> `400 Bad Request`
- `Exception` -> `500 Internal Server Error`

Formato padrao de erro:

```json
{
  "timestamp": "2026-03-03T21:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "campo: mensagem"
}
```

## Testes e Qualidade

Comando padrao:

```bash
.\mvnw.cmd test
```

Suite atual cobre:

- inicializacao de contexto
- testes unitarios de service/security/controller
- testes de integracao (`/auth`, `/consumo`)
- validacao arquitetural com ArchUnit

Cobertura (JaCoCo) configurada no `pom.xml`.

## Guia de Evolucao

### Adicionar endpoint novo

1. criar payload/DTO
2. implementar regra no `service`
3. expor endpoint no `controller`
4. aplicar autorizacao (`@PreAuthorize` quando necessario)
5. criar/ajustar testes unitarios e de integracao
6. atualizar este README e exemplos de API

### Adicionar campo novo em `registro_consumo`

1. criar migracao Flyway nova (`Vx__...sql`)
2. atualizar `entity`
3. atualizar DTO/payload
4. atualizar mapeamentos no `service`
5. atualizar testes e documentacao

### Alterar regra de permissao

- revisar `SecurityConfig`
- revisar `@PreAuthorize` no controller
- revisar `Role` se houver papel novo
- adicionar/ajustar teste de seguranca

## Definition of Done

Uma alteracao so esta pronta quando:

1. compila sem erro
2. `test` passa 100%
3. regras ArchUnit continuam verdes
4. endpoints alterados estao validados no Swagger
5. migracoes Flyway sobem em base limpa (quando aplicavel)
6. documentacao (README + exemplos) foi atualizada
7. nenhum segredo sensivel novo foi commitado

## Troubleshooting

### `JAVA_HOME environment variable is not defined correctly`

Causa: JDK nao configurado no ambiente.

Solucao:

1. instalar JDK 17
2. configurar `JAVA_HOME`
3. abrir novo terminal
4. validar com `java -version`

### `mvn` nao reconhecido

Use o Maven Wrapper do projeto:

```bash
.\mvnw.cmd test
```

### Falha de autenticacao (`401`)

Checklist:

- token presente no header `Authorization`
- prefixo `Bearer ` correto
- token nao expirado
- usuario ainda existe no banco

## Divida Tecnica Conhecida

- existem entradas duplicadas de `flyway-core` no `pom.xml`
- o projeto usa duas bibliotecas JWT (`java-jwt` e `jjwt`)
- credenciais e segredo JWT estao em `application.properties` (recomendado mover para variaveis de ambiente)

## Contribuicao

Padrao esperado para PR:

- objetivo claro
- impacto tecnico descrito
- evidencias de teste
- atualizacao de documentacao

Se voce entrou agora no projeto: comece por `SecurityConfig`, `AuthController`, `RegistroConsumoController`, `AuthenticationService` e `RegistroConsumoService`. Esse conjunto explica quase todo o fluxo funcional da aplicacao.