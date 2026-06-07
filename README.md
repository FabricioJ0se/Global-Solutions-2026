# 🌱 AgroAlert — Plataforma de Monitoramento Agroclimático

> API REST para monitoramento climático de propriedades rurais, geração inteligente de
> alertas e suporte à tomada de decisão do agricultor, com **Spring AI** (RAG, Tooling e MCP)
> rodando **localmente via Ollama** — sem dependência de serviços pagos.

---

## 📐 Arquitetura

```
┌──────────────────────────────────────────────────────────────────┐
│                          CLIENTES                                │
│      App Mobile (Firebase Auth)  |  Swagger UI  |  cURL          │
└─────────────────────────┬────────────────────────────────────────┘
                          │ HTTPS
┌─────────────────────────▼────────────────────────────────────────┐
│                   MAIN SERVICE  :8080                             │
│                                                                  │
│  Controllers (REST + HATEOAS): Auth | Agricultor | Propriedade   │
│                                Alerta | DadoClimatico | Regra | IA│
│  ┌─────────────────────────────────────────────────────────────┐ │
│  │   Spring Security  →  Firebase Filter  →  JWT Filter         │ │
│  └─────────────────────────────────────────────────────────────┘ │
│                                                                  │
│  Services: AuthService | AgricultorService | PropriedadeService  │
│            AlertaService (Cache + Publisher) | DadoClimaticoSvc  │
│            (motor de regras) | SpringAiService                   │
│                                                                  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐  │
│  │ Spring AI     │  │ InpeClient   │  │ RabbitTemplate       │  │
│  │ RAG+Tool+MCP  │  │ (Feign+CB)   │  │ (Publisher)          │  │
│  └──────┬────────┘  └──────┬───────┘  └──────────┬───────────┘  │
│         │                  │                      │              │
│  ┌──────▼────────┐  ┌──────▼───────┐      ┌──────▼──────────┐  │
│  │ Ollama (local)│  │  INPE API    │      │   RabbitMQ      │  │
│  │ llama3.2 +    │  │ (fallback    │      │   :5672         │  │
│  │ nomic-embed   │  │  mock)       │      └──────┬──────────┘  │
│  └───────────────┘  └──────────────┘             │             │
│                                                  │             │
│  Servidor MCP (SSE) exposto em /sse  ◄── clientes MCP externos  │
│                                                  │             │
│  ┌───────────────────────────────────────────┐   │             │
│  │           Oracle Database (AGR_*)         │   │             │
│  │  AGR_AGRICULTOR | AGR_PROPRIEDADE         │   │             │
│  │  AGR_DADO_CLIMATICO | AGR_ALERTA          │   │             │
│  │  AGR_REGRA_ALERTA | AGR_HISTORICO_ACESSO  │   │             │
│  └───────────────────────────────────────────┘   │             │
└──────────────────────────────────────────────────┼─────────────┘
                                                   │ AMQP Consumer
┌──────────────────────────────────────────────────▼─────────────┐
│                  ALERTA SERVICE  :8081                          │
│  AlertaConsumerService (@RabbitListener)                        │
│      → NotificacaoService → log estruturado / e-mail            │
│      → [futuro] Push / SMS / Webhook                            │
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
│       │   ├── AuthController.java        # /auth (login, register, firebase)
│       │   ├── AgricultorController.java
│       │   ├── PropriedadeController.java
│       │   ├── AlertaController.java
│       │   ├── DadoClimaticoController.java
│       │   ├── RegraAlertaController.java
│       │   └── AiController.java          # Endpoints de IA (RAG / análise)
│       ├── service/
│       │   ├── AuthService.java
│       │   ├── AgricultorService.java
│       │   ├── PropriedadeService.java
│       │   ├── AlertaService.java         # Cache + RabbitMQ Publisher
│       │   ├── DadoClimaticoService.java  # Motor de regras (gera alertas)
│       │   ├── SpringAiService.java       # Orquestra o ChatClient (RAG + Tooling)
│       │   ├── AgroAiTools.java           # Ferramentas @Tool (Tooling + MCP)
│       │   ├── KnowledgeBaseSeeder.java   # Indexa a base agro no vector store
│       │   ├── InpeClient.java            # OpenFeign → INPE API
│       │   └── InpeClientFallback.java    # Fallback (dados mock) via circuit breaker
│       ├── repository/                    # JPA Repositories
│       ├── model/                         # Entidades JPA
│       │   ├── Agricultor.java
│       │   ├── Propriedade.java
│       │   ├── DadoClimatico.java
│       │   ├── Alerta.java
│       │   ├── RegraAlerta.java
│       │   ├── HistoricoAcesso.java
│       │   └── SimNaoConverter.java       # Boolean ↔ 'S'/'N' (schema Oracle)
│       ├── dto/                           # Data Transfer Objects
│       ├── config/                        # AiConfig, Security, Firebase, RabbitMQ, Swagger, CORS
│       ├── security/                      # JWT + Firebase filters, JwtUtil
│       └── exception/                     # GlobalExceptionHandler + exceções
│   └── src/main/resources/
│       ├── application.properties         # Oracle + Ollama + MCP
│       ├── rag/
│       │   └── base-conhecimento-agro.md  # Base de conhecimento indexada (RAG)
│       └── db/migration/                  # Scripts Oracle (referência do schema)
│           ├── V1__schema_inicial.sql
│           ├── V2__dados_iniciais.sql
│           └── V3__rename_tables_agr_prefix.sql
│
├── alerta-service/                        # Microserviço (porta 8081)
│   └── src/main/java/br/com/alertaservice/
│       ├── AlertaServiceApplication.java
│       ├── controller/HealthController.java
│       ├── service/
│       │   ├── AlertaConsumerService.java # RabbitMQ Consumer (@RabbitListener)
│       │   └── NotificacaoService.java    # E-mail + logs
│       ├── config/RabbitMQConfig.java
│       └── dto/AlertaEventDTO.java
│
├── reset-schema-oracle.sql                # (opcional) limpa o schema p/ recriar via Flyway
└── docker-compose.yml                     # RabbitMQ + serviços
```

---

## 🚀 Como Executar

### Pré-requisitos
- **Java 17+** e **Maven 3.9+**
- **Docker** (para o RabbitMQ)
- **Oracle** acessível (XE local ou o Oracle da FIAP já configurado em `application.properties`)
- **Ollama** (para a IA local) — https://ollama.com/download
- **(Opcional) Firebase** — para login via Firebase, um `firebase-service-account.json` em `resources/`

### Passo a passo

```bash
# 1. Instalar o Ollama e baixar os modelos (chat + embeddings)
ollama pull llama3.2          # modelo de chat (suporta tool calling)
ollama pull nomic-embed-text  # modelo de embeddings (RAG)
ollama list                   # confirma que os dois estão disponíveis

# 2. Subir o RabbitMQ via Docker
docker run -d --name rabbitmq \
  -p 5672:5672 -p 15672:15672 \
  rabbitmq:3.12-management

# 3. Executar o main-service (o Ollama precisa estar rodando em :11434)
cd main-service
mvn spring-boot:run

# 4. Executar o alerta-service
cd ../alerta-service
mvn spring-boot:run
```

**Endpoints úteis após subir:**
- Swagger Main: http://localhost:8080/swagger-ui.html
- Swagger Alerta: http://localhost:8081/swagger-ui.html
- RabbitMQ Management: http://localhost:15672 (guest/guest)
- Servidor MCP (SSE): http://localhost:8080/sse
- Ollama: http://localhost:11434 ("Ollama is running")

> **Banco de dados:** a aplicação usa **exclusivamente Oracle**. O schema (tabelas `AGR_*`)
> deve existir no banco; os scripts em `db/migration` documentam o DDL. O Flyway vem
> **desligado** (`spring.flyway.enabled=false`) porque o schema já está provisionado. Para
> criar tudo do zero num schema vazio, rode `reset-schema-oracle.sql` e ligue o Flyway.

---

## 🤖 Spring AI — RAG, Tooling e MCP

Implementado com **Spring AI 1.0 GA** sobre o `ChatClient` (configurado em `AiConfig`),
usando **Ollama local** (chat `llama3.2`, embeddings `nomic-embed-text`).

| Recurso | Onde | Como funciona |
|--------|------|---------------|
| **RAG** | `AiConfig` + `KnowledgeBaseSeeder` + `POST /ia/consultar` | A base `rag/base-conhecimento-agro.md` é dividida em documentos e indexada num `SimpleVectorStore` (embeddings). O `QuestionAnswerAdvisor` recupera os trechos relevantes por similaridade e injeta no prompt. |
| **Tooling** | `AgroAiTools` (`@Tool`) | Métodos `@Tool` (`obterUltimoClima`, `listarAlertasRecentes`) são registrados no `ChatClient`. O modelo decide sozinho quando chamá-los para obter dados reais da propriedade no Oracle (veja `[TOOL] ...` no log). |
| **MCP** | `AiConfig#agroToolCallbackProvider` + `spring-ai-starter-mcp-server-webmvc` | As mesmas ferramentas `@Tool` são expostas por um **servidor MCP** (SSE em `/sse`), consumível por clientes MCP externos (ex.: MCP Inspector, Claude Desktop). |

> Testar o MCP: `npx @modelcontextprotocol/inspector` → transporte **SSE** →
> `http://localhost:8080/sse` → **List Tools**.

---

## 📡 Exemplos de Requests (cURL)

> Use `curl.exe` no Windows. Fluxo: registrar → autorizar → criar propriedade →
> registrar dado climático (dispara alertas) → consultar IA.

### 1. Registrar Agricultor
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"nome":"Maria Campos","email":"maria@fazenda.com.br","senha":"senha123","telefone":"62999990001"}'
```
A resposta traz `dados.token` (JWT). Guarde: `TOKEN="eyJ..."`.

### 2. Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"maria@fazenda.com.br","senha":"senha123"}'
```

### 3. Login via Firebase (opcional)
```bash
curl -X POST http://localhost:8080/auth/firebase \
  -H "Content-Type: application/json" \
  -d '{"idToken":"<ID_TOKEN_DO_FIREBASE>"}'
```

### 4. Meu perfil
```bash
curl http://localhost:8080/agricultores/me -H "Authorization: Bearer $TOKEN"
```

### 5. Criar Propriedade
```bash
curl -X POST http://localhost:8080/propriedades/agricultor/1 \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"nome":"Fazenda São João","lat":-15.78,"lon":-47.92,"areaHa":250.5,"cultura":"Soja"}'
```

### 6. Registrar Dado Climático (aciona o motor de regras → alertas → RabbitMQ)
```bash
curl -X POST http://localhost:8080/dados-climaticos/propriedade/1 \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"temperatura":42.0,"umidade":15.0,"precipitacao":60.0,"velocidadeVento":70.0,"dtColeta":"2026-06-07T15:40:00"}'
```

### 7. Listar Alertas (com cache + HATEOAS)
```bash
curl "http://localhost:8080/alertas/propriedade/1?page=0&size=10" -H "Authorization: Bearer $TOKEN"
```

### 8. Consultar IA com RAG
```bash
curl -X POST "http://localhost:8080/ia/consultar?query=Quais+cuidados+com+a+soja+em+onda+de+calor" \
  -H "Authorization: Bearer $TOKEN"
```

### 9. Consultar IA com Tooling (modelo chama ferramentas)
```bash
curl -X POST "http://localhost:8080/ia/consultar?query=Qual+o+risco+climatico+atual+da+propriedade+1" \
  -H "Authorization: Bearer $TOKEN"
```

### 10. Previsão do INPE (Feign + fallback)
```bash
curl "http://localhost:8080/ia/previsao-inpe/saopaulo" -H "Authorization: Bearer $TOKEN"
```

---

## ⚙️ Justificativa da Arquitetura de Microserviços

| Critério | Justificativa |
|----------|---------------|
| **Desacoplamento** | O main-service não depende do envio de notificações para concluir o registro de dados/alertas. |
| **Escalabilidade** | Em picos de alertas (eventos climáticos extremos), o alerta-service escala de forma independente. |
| **Resiliência** | Falhas de e-mail/notificação não afetam a API principal. |
| **Extensibilidade** | Novos canais (push, SMS, webhook) entram só no alerta-service. |
| **Mensageria** | O RabbitMQ garante que nenhum evento se perde mesmo que o alerta-service esteja offline. |

---

## 🛠️ Tecnologias

| Tecnologia | Versão | Uso |
|------------|--------|-----|
| Spring Boot | 3.4.5 | Framework base |
| Spring Security + JWT (jjwt) | 6.4 / 0.12.5 | Autenticação e autorização |
| Firebase Admin SDK | 9.3 | Login via token Firebase |
| Spring Data JPA | 3.4 | Persistência (Oracle) |
| Spring HATEOAS | 3.4 | Links de navegação nas respostas |
| Spring Cache + Caffeine | 3.4 | Cache de alertas |
| Spring AMQP / RabbitMQ | 3.4 | Mensageria entre microserviços |
| Spring AI | 1.0.0 (GA) | ChatClient, RAG (vector store), Tooling (@Tool), servidor MCP |
| Ollama | llama3.2 / nomic-embed-text | LLM e embeddings locais (gratuitos) |
| OpenFeign + Resilience4j | 4.2 / Spring Cloud 2024.0.1 | Cliente HTTP (INPE) com circuit breaker e fallback |
| SpringDoc OpenAPI | 2.7.0 | Swagger UI |
| Flyway | 10.x | Versionamento de schema (referência) |
| Oracle Database | 19c+/23ai | Banco de dados (booleans em 'S'/'N') |
| Docker | - | RabbitMQ |
| Lombok / MapStruct | - | Boilerplate / mapeamento |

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
- **Login via Firebase**: o backend valida o `idToken` (Firebase Admin SDK) e emite o JWT próprio.
- **Rotas protegidas** por padrão; públicas: `/auth/**`, `/swagger-ui/**`, `/api-docs/**` e os endpoints do servidor MCP (`/sse`, `/mcp/**`).
- **CORS** configurado para os clientes web/mobile.

---

## 📬 Fluxo de Mensageria

```
main-service                 RabbitMQ                 alerta-service
    │── registra dado ─────►  │                            │
    │── avalia regras         │                            │
    │── gera alerta (Oracle)  │                            │
    │── publica evento ─────► │ agro.alertas.exchange      │
    │                         │── routing ───────────────► │ @RabbitListener
    │                         │                            │── log estruturado
    │                         │                            │── e-mail (ALTO/CRITICO)
```

---

## 📎 Links Úteis

- **Swagger Main**: http://localhost:8080/swagger-ui.html
- **Swagger Alerta**: http://localhost:8081/swagger-ui.html
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)
- **Servidor MCP (SSE)**: http://localhost:8080/sse

---

## 👥 Equipe

Projeto desenvolvido para a Global Solution / disciplina de **Frameworks Java** — FIAP.