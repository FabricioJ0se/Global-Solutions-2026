# 🌱 AgroAlert — Plataforma de Monitoramento Agroclimático

> API REST para monitoramento climático de propriedades rurais, geração inteligente de
> alertas e suporte à decisão do agricultor. Coleta o clima **real por satélite (NASA POWER)**
> a partir da coordenada da propriedade e usa **Spring AI** (RAG, Tooling e MCP) rodando
> **localmente via Ollama** — sem serviços pagos.

---

## 📐 Arquitetura

```
┌──────────────────────────────────────────────────────────────────┐
│                          CLIENTES                                │
│                  Swagger UI  |  cURL                             │
└─────────────────────────┬────────────────────────────────────────┘
                          │ HTTPS (JWT)
┌─────────────────────────▼─────────────────────────────────────────┐
│                   MAIN SERVICE  :8080                             │
│                                                                   │
│  Controllers (REST + HATEOAS): Auth | Agricultor    | Propriedade │
│                              Alerta | DadoClimatico | Regra | IA  │
│  ┌─────────────────────────────────────────────────────────────┐  │
│  │            Spring Security + JWT Filter                     │  │
│  └─────────────────────────────────────────────────────────────┘  │
│                                                                   │
│  Services: AuthService | AgricultorService | PropriedadeService   │
│            AlertaService (Cache + Publisher) | DadoClimaticoSvc   │
│            (motor de regras) | ColetaClimaticaService | SpringAi  │
│                                                                   │
│  ┌───────────────┐  ┌──────────────┐  ┌──────────────────────┐    │
│  │ Spring AI     │  │ NasaPowerCli │  │ RabbitTemplate       │    │
│  │ RAG+Tool+MCP  │  │ (Feign+CB)   │  │ (Publisher)          │    │
│  └──────┬────────┘  └──────┬───────┘  └──────────┬───────────┘    │
│         │                  │                     │                │
│  ┌──────▼────────┐  ┌──────▼───────┐      ┌──────▼──────────┐     │
│  │ Ollama (local)│  │ NASA POWER   │      │   RabbitMQ      │     │
│  │ llama3.2 +    │  │ (clima real  │      │   :5672         │     │
│  │ nomic-embed   │  │  por lat/lon)│      └──────┬──────────┘     │
│  └───────────────┘  └──────────────┘             │                │
│                                                  │                │
│  Servidor MCP (SSE) em /sse  ◄── clientes MCP externos            │
│                                                  │                │
│  ┌───────────────────────────────────────────┐   │                │
│  │           Oracle Database (AGR_*)         │   │                │
│  │  AGR_AGRICULTOR | AGR_PROPRIEDADE         │   │                │
│  │  AGR_DADO_CLIMATICO | AGR_ALERTA          │   │                │
│  │  AGR_REGRA_ALERTA | AGR_HISTORICO_ACESSO  │   │                │
│  └───────────────────────────────────────────┘   │                │
└──────────────────────────────────────────────────┼────────────────┘
                                                   │ AMQP Consumer
┌──────────────────────────────────────────────────▼──────────────┐
│                  ALERTA SERVICE  :8081                          │
│  AlertaConsumerService (@RabbitListener)                        │
│      → NotificacaoService → log estruturado / e-mail            │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🏗️ Estrutura de Pacotes

```
agro-alert/
├── main-service/                          # Serviço principal (porta 8080)
│   └── src/main/java/br/com/agroalert/
│       ├── AgroAlertApplication.java
│       ├── controller/                    # REST Controllers com HATEOAS
│       │   ├── AuthController.java        # /auth (login, register) — JWT
│       │   ├── AgricultorController.java
│       │   ├── PropriedadeController.java
│       │   ├── AlertaController.java
│       │   ├── DadoClimaticoController.java  # registro manual + coleta NASA
│       │   ├── RegraAlertaController.java
│       │   └── AiController.java          # /ia/consultar (RAG + Tooling)
│       ├── service/
│       │   ├── AuthService.java
│       │   ├── AgricultorService.java
│       │   ├── PropriedadeService.java
│       │   ├── AlertaService.java         # Cache + RabbitMQ Publisher
│       │   ├── DadoClimaticoService.java  # Motor de regras (gera alertas)
│       │   ├── ColetaClimaticaService.java   # Coleta NASA (manual + agendada)
│       │   ├── NasaPowerClient.java       # OpenFeign → NASA POWER
│       │   ├── NasaPowerClientFallback.java  # Fallback via circuit breaker
│       │   └── SpringAiService.java       # ChatClient (RAG + Tooling), AgroAiTools
│       ├── repository/                    # JPA Repositories
│       ├── model/                         # Entidades JPA + SimNaoConverter ('S'/'N')
│       ├── dto/                           # DTOs (entrada/saída via @Schema)
│       ├── config/                        # AiConfig, Security, RabbitMQ, Swagger, CORS
│       ├── security/                      # JWT Filter + JwtUtil
│       └── exception/                     # GlobalExceptionHandler
│   └── src/main/resources/
│       ├── application.properties         # Oracle + Ollama + NASA + MCP
│       ├── rag/base-conhecimento-agro.md  # Base indexada (RAG)
│       └── db/migration/                  # Scripts Oracle (referência do schema)
│
├── alerta-service/                        # Microserviço (porta 8081)
│   └── src/main/java/br/com/alertaservice/
│       ├── service/AlertaConsumerService.java # RabbitMQ Consumer
│       ├── service/NotificacaoService.java
│       └── config/RabbitMQConfig.java
│
└── docker-compose.yml                     # RabbitMQ
```

---

## 🚀 Como Executar

### Pré-requisitos
- **Java 17+** e **Maven 3.9+**
- **Docker** (RabbitMQ)
- **Oracle** acessível (configurado em `application.properties`)
- **Ollama** (IA local) — https://ollama.com/download

### Passo a passo
```bash
# 1. Ollama + modelos (chat + embeddings)
ollama pull llama3.2
ollama pull nomic-embed-text

# 2. RabbitMQ via Docker
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3.12-management

# 3. main-service (Ollama precisa estar rodando em :11434)
cd main-service && mvn spring-boot:run

# 4. alerta-service
cd ../alerta-service && mvn spring-boot:run
```

**Endpoints após subir:**
- Swagger Main: http://localhost:8080/swagger-ui.html
- Swagger Alerta: http://localhost:8081/swagger-ui.html
- RabbitMQ Management: http://localhost:15672 (guest/guest)
- Servidor MCP (SSE): http://localhost:8080/sse

> **Banco:** exclusivamente **Oracle**. O schema (tabelas `AGR_*`) deve existir; os scripts em
> `db/migration` documentam o DDL. O Flyway vem desligado pois o schema já está provisionado.

---

## 🛰️ Coleta automática de clima (NASA POWER)

Em vez de depender de entrada manual, o sistema busca o clima **real** pela coordenada
(lat/lon) da propriedade na **NASA POWER API** (gratuita, sem chave), registra o dado e
dispara o motor de regras. Disponível de duas formas:

- **Sob demanda:** `POST /dados-climaticos/propriedade/{id}/coletar`
- **Agendada:** job `@Scheduled` que coleta para todas as propriedades periodicamente
  (intervalo em `nasa.power.coleta-intervalo-ms`).

A integração usa **OpenFeign + Resilience4j**: se a NASA estiver indisponível, o
`NasaPowerClientFallback` assume (degradação graciosa). O registro manual
(`POST /dados-climaticos/propriedade/{id}`) continua disponível para estações manuais,
correções e testes determinísticos do motor de regras.

---

## 🤖 Spring AI — RAG, Tooling e MCP

Implementado com **Spring AI 1.0 GA** sobre o `ChatClient` (em `AiConfig`), usando **Ollama
local** (chat `llama3.2`, embeddings `nomic-embed-text`).

| Recurso     | Onde | Como funciona |
|-------------|------|---------------|
| **RAG**     | `AiConfig` + `KnowledgeBaseSeeder` + `POST /ia/consultar` | A base `rag/base-conhecimento-agro.md` é indexada num `SimpleVectorStore` (embeddings). O `QuestionAnswerAdvisor` recupera trechos relevantes por similaridade e injeta no prompt. |
| **Tooling** | `AgroAiTools` (`@Tool`) | Ferramentas (`obterUltimoClima`, `listarAlertasRecentes`) registradas no `ChatClient`; o modelo decide quando chamá-las para obter dados reais da propriedade (veja `[TOOL]` no log). |
| **MCP**     | `spring-ai-starter-mcp-server-webmvc` | As mesmas `@Tool` expostas por um **servidor MCP** (SSE em `/sse`), consumível por clientes MCP externos (ex.: MCP Inspector). |

> Testar MCP: `npx @modelcontextprotocol/inspector` → SSE → `http://localhost:8080/sse` → List Tools.

---

## 📡 Exemplos de Requests (cURL)

```bash
# 1. Registrar (retorna dados.token = JWT)
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"nome":"Maria Campos","email":"maria@fazenda.com.br","senha":"senha123","telefone":"11999990001"}'

# guarde: TOKEN="eyJ..."

# 2. Login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"maria@fazenda.com.br","senha":"senha123"}'

# 3. Meu perfil
curl http://localhost:8080/agricultores/me -H "Authorization: Bearer $TOKEN"

# 4. Criar propriedade
curl -X POST http://localhost:8080/propriedades/agricultor/1 \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"nome":"Fazenda Boa Vista","lat":-23.5,"lon":-46.6,"areaHa":120,"cultura":"soja"}'

# 5. Registrar dado climático manual (dispara regras -> alertas -> RabbitMQ)
curl -X POST http://localhost:8080/dados-climaticos/propriedade/1 \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"temperatura":42.0,"umidade":15.0,"precipitacao":60.0,"velocidadeVento":70.0,"dtColeta":"2026-06-07T15:40:00"}'

# 6. Coletar clima REAL da NASA para a propriedade (sem body)
curl -X POST http://localhost:8080/dados-climaticos/propriedade/1/coletar \
  -H "Authorization: Bearer $TOKEN"

# 7. Listar alertas (cache + HATEOAS)
curl "http://localhost:8080/alertas/propriedade/1" -H "Authorization: Bearer $TOKEN"

# 8. Consultar IA (RAG + Tooling)
curl -X POST "http://localhost:8080/ia/consultar?query=Quais+cuidados+com+a+soja+em+onda+de+calor" \
  -H "Authorization: Bearer $TOKEN"
```

---

## ⚙️ Justificativa da Arquitetura de Microserviços

| Critério            | Justificativa |
|---------------------|---------------|
| **Desacoplamento**  | O main-service não depende do envio de notificações para concluir o registro de dados/alertas. |
| **Escalabilidade**  | Em picos de alertas, o alerta-service escala de forma independente. |
| **Resiliência**     | Falhas de notificação não afetam a API principal. |
| **Extensibilidade** | Novos canais (push, SMS, webhook) entram só no alerta-service. |
| **Mensageria**      | O RabbitMQ garante que nenhum evento se perde mesmo com o alerta-service offline. |

---

## 🛠️ Tecnologias

| Tecnologia                   | Versão | Uso |
|------------------------------|--------|-----|
| Spring Boot                  | 3.4.5 | Framework base |
| Spring Security + JWT (jjwt) | 6.4 / 0.12.5 | Autenticação e autorização |
| Spring Data JPA              | 3.4 | Persistência (Oracle) |
| Spring HATEOAS               | 3.4 | Links de navegação nas respostas |
| Spring Cache + Caffeine      | 3.4 | Cache de alertas |
| Spring AMQP / RabbitMQ       | 3.4 | Mensageria entre microserviços |
| Spring AI                    | 1.0.0 (GA) | ChatClient, RAG, Tooling (@Tool), servidor MCP |
| Ollama                       | llama3.2 / nomic-embed-text | LLM e embeddings locais (gratuitos) |
| OpenFeign + Resilience4j     | 4.2 / Spring Cloud 2024.0.1 | Cliente HTTP (NASA POWER) com circuit breaker + fallback |
| SpringDoc OpenAPI            | 2.7.0 | Swagger UI |
| Oracle Database              | 19c+/23ai | Banco de dados (booleans em 'S'/'N') |
| Docker                       | - | RabbitMQ |
| Lombok                       | - | Boilerplate |

---

## 📊 Modelo de Dados

```
AGR_AGRICULTOR (1) ── (N) AGR_PROPRIEDADE (1) ── (N) AGR_DADO_CLIMATICO
                            │
                            └── (N) AGR_ALERTA

AGR_AGRICULTOR (1) ── (N) AGR_HISTORICO_ACESSO

AGR_REGRA_ALERTA (independente) ← avaliada a cada dado climático registrado
```

---

## 🔒 Segurança

- **JWT** com expiração configurável e **BCrypt** para hash de senhas.
- **Rotas protegidas** por padrão; públicas: `/auth/**`, `/swagger-ui/**`, `/api-docs/**` e os endpoints do servidor MCP (`/sse`, `/mcp/**`).
- **CORS** configurado para os clientes web/mobile.
- **UserDetails** implementado no `Agricultor` para integração nativa com Spring Security.

---

## 📬 Fluxo de Mensageria

```
main-service                 RabbitMQ                 alerta-service
    │── registra/coleta dado ►│                            │
    │── avalia regras         │                            │
    │── gera alerta (Oracle)  │                            │
    │── publica evento ─────► │ agro.alertas.exchange      │
    │                         │── routing ───────────────► │ @RabbitListener
    │                         │                            │── log / e-mail
```

---

## 📎 Links Úteis

- **Swagger Main**: http://localhost:8080/swagger-ui.html
- **Swagger Alerta**: http://localhost:8081/swagger-ui.html
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)
- **Servidor MCP (SSE)**: http://localhost:8080/sse

---