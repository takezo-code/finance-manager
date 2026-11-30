<div align="center">

# 💰 Finance Manager

**API REST de finanças pessoais: contas, receitas, despesas, metas de economia e relatório mensal.**

[![CI](https://github.com/takezo-code/finance-manager/actions/workflows/ci.yml/badge.svg)](https://github.com/takezo-code/finance-manager/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white)
![Testcontainers](https://img.shields.io/badge/tested%20with-Testcontainers-2496ED?logo=docker&logoColor=white)

[Sobre](#-sobre-o-projeto) ·
[Funcionalidades](#-funcionalidades) ·
[Como rodar](#-como-rodar) ·
[API](#-explorando-a-api) ·
[Arquitetura](#-arquitetura) ·
[Decisões](#-decisões-técnicas) ·
[Testes](#-testes)

<img src="docs/screenshot.png" alt="Tela do Finance Manager: relatório mensal com receitas, despesas, saldo e gastos por categoria" width="720">

</div>

---

## 📌 Sobre o projeto

Quem tenta controlar o próprio dinheiro costuma ter as mesmas perguntas: **quanto eu tenho em cada
conta?**, **para onde foi o meu dinheiro este mês?** e **quanto falta para a minha meta?**

O Finance Manager responde a essas três perguntas. Você cadastra suas contas (corrente, poupança,
carteira) e lança receitas e despesas em categorias. A partir disso a API calcula o saldo de cada
conta, o progresso das metas de economia e um relatório mensal com o peso de cada categoria.

É o **primeiro projeto do meu portfólio backend**, e o foco é fazer **os fundamentos bem feitos**:

- uma API REST com verbos, status HTTP e erros padronizados (RFC 9457);
- regras de negócio isoladas e testáveis, longe do controller e do banco;
- dinheiro tratado com `BigDecimal`, schema versionado com Flyway e consultas sem N+1;
- testes em todos os níveis, incluindo integração contra um PostgreSQL real;
- cada decisão importante registrada num [ADR](docs/adr/).

Roda inteiro com **um único comando** (`docker compose up`) e já abre com dados de exemplo.

## ✨ Funcionalidades

| Módulo | O que faz | Regras de negócio |
|---|---|---|
| **Categorias** | CRUD, paginação, filtro por tipo | Cada categoria é de **receita** ou **despesa**; nome único dentro do tipo (sem diferenciar maiúsculas) |
| **Contas** | CRUD de conta corrente, poupança e carteira, com saldo atual | O saldo **não é digitado**: é o saldo inicial + receitas − despesas, calculado a partir das transações |
| **Transações** | CRUD e listagem com filtros combináveis: conta, categoria, tipo e período | O tipo (receita/despesa) vem da categoria, então é impossível lançar uma receita numa categoria de despesa; valor sempre positivo |
| **Metas** | CRUD de metas de economia vinculadas a uma conta | Calcula quanto já foi guardado, quanto falta, a porcentagem, o status (**em andamento**, **concluída**, **atrasada**) e quanto guardar por mês para chegar no prazo |
| **Relatório mensal** | Receitas, despesas e saldo do mês, com o total e a porcentagem de cada categoria | Pode ser geral ou de uma conta; sem mês informado, mostra o mês atual |
| **Proteções** | Integridade dos dados | Não é possível excluir uma conta ou categoria que tenha transações, nem uma conta que tenha metas (resposta `409 Conflict` com a explicação) |
| **Tela web** | Página em HTML, CSS e JavaScript puro, servida pela própria aplicação | Mostra o relatório, cadastra e filtra transações, metas com barra de progresso, contas e categorias |
| **Inglês e português** | Tela com seletor de idioma e API que responde no idioma pedido (`Accept-Language`) | Tudo é traduzido: textos da tela, erros de validação e de regra de negócio, formato de valores e datas. Os dados do usuário não são traduzidos |

## 🚀 Como rodar

### Pré-requisitos

| Para... | Você precisa de |
|---|---|
| Só **rodar** a aplicação | [Git](https://git-scm.com/) e [Docker](https://www.docker.com/products/docker-desktop/) |
| **Desenvolver** e rodar os testes | Os itens acima + **Java 21** e **Maven 3.9+** |

Não é preciso instalar Java nem PostgreSQL para rodar: o Docker compila o projeto e sobe o banco.

### 1. Clonar

```bash
git clone https://github.com/takezo-code/finance-manager.git
cd finance-manager
```

### 2. Subir tudo

```bash
docker compose up --build
```

Na primeira vez demora alguns minutos (o Maven baixa as dependências dentro do Docker). Quando aparecer
`Started FinanceApplication`, está pronto:

| O quê | Endereço |
|---|---|
| Tela da aplicação | http://localhost:8080 |
| Documentação interativa (Swagger) | http://localhost:8080/swagger-ui.html |
| Health check | http://localhost:8080/actuator/health |

### 3. Dados de exemplo

O banco já sobe com dados para você explorar sem cadastrar nada:

- **3 contas:** Main Checking, Emergency Fund e Wallet;
- **7 categorias:** Salary e Freelance (receitas); Groceries, Housing, Transportation, Entertainment e Health (despesas);
- **13 transações** em outubro e novembro de 2026;
- **4 metas**, com status diferentes (em andamento, concluída e atrasada).

> As metas dependem da data de hoje, então o status delas pode mudar conforme o dia em que você roda o projeto.

### Parar e recomeçar do zero

```bash
docker compose down      # para os containers e mantém os dados
docker compose down -v   # para e APAGA o banco: na próxima subida, os dados de exemplo voltam
```

### Rodando pela IDE (para desenvolver)

```bash
docker compose up postgres   # sobe só o banco
```

Depois rode a classe `FinanceApplication` na IDE, ou `mvn spring-boot:run` no terminal.
Sem variáveis de ambiente, a aplicação conecta no PostgreSQL de `localhost:5432`.

### Variáveis de ambiente

Nenhuma senha fica no código: tudo vem de variáveis de ambiente, com um padrão para rodar localmente.

| Variável | Padrão | Para que serve |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/finance` | Endereço do banco |
| `DB_USERNAME` | `finance` | Usuário do banco |
| `DB_PASSWORD` | `finance` | Senha do banco |

## 🔌 Explorando a API

A forma mais fácil é o **Swagger** (http://localhost:8080/swagger-ui.html), onde dá para testar cada
endpoint no navegador. Também há requisições prontas em [`requests.http`](requests.http), que rodam
direto no IntelliJ ou no VS Code (extensão REST Client).

### Endpoints

| Recurso | Endpoints | Filtros na listagem |
|---|---|---|
| Categorias | `GET` `POST` `/api/categories` · `GET` `PUT` `DELETE` `/api/categories/{id}` | `type` |
| Contas | `GET` `POST` `/api/accounts` · `GET` `PUT` `DELETE` `/api/accounts/{id}` | `type` |
| Transações | `GET` `POST` `/api/transactions` · `GET` `PUT` `DELETE` `/api/transactions/{id}` | `accountId`, `categoryId`, `type`, `from`, `to` |
| Metas | `GET` `POST` `/api/goals` · `GET` `PUT` `DELETE` `/api/goals/{id}` | `accountId` |
| Relatório | `GET /api/reports/monthly` | `month` (`yyyy-MM`), `accountId` |

Todas as listagens são paginadas e ordenáveis: `?page=0&size=20&sort=date,desc`.

### Exemplo: relatório de novembro

```http
GET /api/reports/monthly?month=2026-11
```

```json
{
  "month": "2026-11",
  "from": "2026-11-01",
  "to": "2026-11-30",
  "account": null,
  "totalIncome": 6000.00,
  "totalExpense": 3214.00,
  "balance": 2786.00,
  "income": [
    { "category": { "id": 1, "name": "Salary" }, "total": 6000.00, "percentage": 100 }
  ],
  "expenses": [
    { "category": { "id": 4, "name": "Housing" },        "total": 2200.00, "percentage": 68 },
    { "category": { "id": 3, "name": "Groceries" },      "total": 594.00,  "percentage": 18 },
    { "category": { "id": 6, "name": "Entertainment" },  "total": 240.00,  "percentage": 7 },
    { "category": { "id": 5, "name": "Transportation" }, "total": 180.00,  "percentage": 6 }
  ]
}
```

### Erros

Todos os erros seguem o mesmo formato, o **ProblemDetail** ([RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)).
Assim qualquer cliente trata erro de um jeito só:

```json
// 400: campos inválidos, com a mensagem de cada campo
{
  "status": 400,
  "title": "Invalid data",
  "detail": "One or more fields are invalid",
  "errors": { "description": "is required", "amount": "must be greater than zero" }
}

// 409: regra de negócio violada
{
  "status": 409,
  "title": "Business rule violated",
  "detail": "Account 'Main Checking' has transactions and cannot be deleted"
}
```

| Status | Quando |
|---|---|
| `200 OK` / `201 Created` / `204 No Content` | Leitura, criação (com header `Location`) e exclusão |
| `400 Bad Request` | Campo inválido, JSON malformado, valor de enum ou data inválidos |
| `404 Not Found` | Recurso inexistente (inclusive uma conta ou categoria citada no corpo) |
| `409 Conflict` | Regra de negócio: nome duplicado, exclusão bloqueada |

### Idioma das respostas

A API responde em **inglês** ou **português**, conforme o cabeçalho padrão `Accept-Language`
([ADR 008](docs/adr/008-internacionalizacao.md)). Sem o cabeçalho, ou com um idioma não suportado, a resposta é em inglês.

```http
DELETE /api/accounts/1
Accept-Language: pt-BR
```

```json
{
  "status": 409,
  "title": "Regra de negócio violada",
  "detail": "A conta 'Main Checking' tem transações e não pode ser excluída"
}
```

Só as **mensagens** mudam de idioma. Os nomes dos campos e os valores de enum (`INCOME`, `CHECKING`)
são o contrato da API e ficam sempre iguais.

## 🧱 Arquitetura

**Monolito em camadas, organizado por funcionalidade** ([ADR 001](docs/adr/001-arquitetura-em-camadas.md)).
Para o tamanho deste domínio é a arquitetura mais simples que resolve bem; microsserviços só trariam
custo (rede, deploy, consistência) sem benefício.

```
 Navegador (HTML/CSS/JS)  ·  Swagger  ·  requests.http
                 │  HTTP + JSON
                 ▼
┌───────────────────────────────────────────────────────────────────┐
│ Controller   recebe a requisição, valida o formato (@Valid),     │
│              devolve o status HTTP certo. Trabalha só com DTOs.  │
├───────────────────────────────────────────────────────────────────┤
│ Service      regras de negócio e @Transactional.                 │
│              Cálculos puros ficam em value objects               │
│              (GoalProgress, MonthlyReport).                      │
├───────────────────────────────────────────────────────────────────┤
│ Repository   Spring Data JPA: consultas, Specifications          │
│              para filtros e agregações (SUM / GROUP BY).         │
└───────────────────────────────┬───────────────────────────────────┘
                                ▼
              PostgreSQL 17  ←  schema versionado pelo Flyway
```

Erros de qualquer camada viram ProblemDetail num único lugar: o `GlobalExceptionHandler`.

### Modelo de dados

```mermaid
erDiagram
    ACCOUNTS ||--o{ TRANSACTIONS : "recebe"
    CATEGORIES ||--o{ TRANSACTIONS : "classifica"
    ACCOUNTS ||--o{ GOALS : "acompanha"

    ACCOUNTS {
        bigint id PK
        varchar name "único"
        varchar type "CHECKING | SAVINGS | WALLET"
        numeric initial_balance
    }
    CATEGORIES {
        bigint id PK
        varchar name "único por tipo"
        varchar type "INCOME | EXPENSE"
    }
    TRANSACTIONS {
        bigint id PK
        varchar description
        numeric amount "sempre > 0"
        date occurred_on
        bigint account_id FK
        bigint category_id FK
    }
    GOALS {
        bigint id PK
        varchar name
        numeric target_amount
        date deadline
        bigint account_id FK
    }
```

Repare no que **não** está nas tabelas: saldo da conta, tipo da transação, progresso da meta e
totais do relatório. Tudo isso é calculado, para nunca existirem duas versões da mesma informação.

### Estrutura de pastas

Cada funcionalidade tem o seu pacote com todas as suas camadas. Para entender "metas", basta abrir `goal/`.

```
src/main/java/com/portfolio/finance
├── account/       Account, AccountController, AccountService, AccountRepository, dto/
├── category/      ...mesma estrutura
├── transaction/   ...+ TransactionSpecifications (filtros dinâmicos)
├── goal/          ...+ GoalProgress (cálculo do progresso)
├── report/        ReportController, ReportService, ReportRepository, MonthlyReport
└── shared/        config (Clock, OpenAPI, idioma), exception (erros globais), dto (Reference)

src/main/resources
├── db/migration/  V1 a V8: tabelas e dados de exemplo (Flyway)
├── static/        a tela: index.html, css/, js/ (app.js e i18n.js, com as traduções da tela)
├── messages*.properties   mensagens da API em inglês e português
└── application.yml

docs/adr/          as decisões de arquitetura
requests.http      requisições prontas para testar a API
```

## 🧠 Decisões técnicas

As decisões mais importantes estão registradas como **ADRs** (*Architecture Decision Records*) em
[`docs/adr/`](docs/adr/). Cada um explica o contexto, as opções consideradas e as consequências.

| # | Decisão | Por quê |
|---|---|---|
| [001](docs/adr/001-arquitetura-em-camadas.md) | Monolito em camadas, por funcionalidade | Simples para o tamanho do domínio, fácil de navegar e de separar no futuro |
| [002](docs/adr/002-flyway-para-versionar-o-banco.md) | Flyway + `ddl-auto: validate` | Schema versionado e igual em todos os ambientes; o Hibernate só confere, não altera |
| [003](docs/adr/003-bigdecimal-para-dinheiro.md) | `BigDecimal` + `NUMERIC(19,2)` para dinheiro | `double` erra centavos (`0.1 + 0.2 = 0.30000000000000004`) |
| [004](docs/adr/004-tipo-da-transacao-vem-da-categoria.md) | Tipo da transação vem da categoria | Torna impossível lançar receita numa categoria de despesa |
| [005](docs/adr/005-saldo-calculado.md) | Saldo calculado, não armazenado | Uma única fonte da verdade, sem saldo dessincronizado nem problema de concorrência |
| [006](docs/adr/006-progresso-da-meta.md) | Progresso da meta como value object + `Clock` injetado | Lógica pura e testável; os testes congelam "hoje" e não quebram com o passar do tempo |
| [007](docs/adr/007-relatorio-calculado-sob-demanda.md) | Relatório calculado sob demanda, com a soma no banco | Uma consulta `SUM` + `GROUP BY` devolve uma linha por categoria; nenhuma tabela de resumo para manter sincronizada |
| [008](docs/adr/008-internacionalizacao.md) | Inglês e português pelo cabeçalho `Accept-Language` | Padrão HTTP; services lançam códigos de mensagem e só a camada web escolhe as palavras |

Outras escolhas que valem destacar:

| Escolha | Por quê |
|---|---|
| `@EntityGraph` na listagem de transações | Evita o problema **N+1**: 1 consulta em vez de ~10. Provado em `TransactionQueryCountTest` |
| Saldos de várias contas numa consulta só | A listagem de contas e de metas busca os totais de **todas** as contas da página de uma vez, não uma por conta |
| Filtros com `Specification` | Filtros opcionais combináveis, sem um método de repository para cada combinação |
| DTOs com `record`, separados das entidades | O contrato da API não muda quando a tabela muda, e a entidade nunca sai da camada de serviço |
| Entidades sem setters públicos | O estado só muda por métodos com significado (`update(...)`), não campo a campo |
| `open-in-view: false` | Nenhuma consulta escondida acontecendo na camada web |
| `ProblemDetail` (RFC 9457) | Formato de erro padrão de mercado, igual em todos os endpoints |
| Dockerfile multi-stage, usuário sem root | Imagem final só com o JRE (menor) e mais segura |

## 🧪 Testes

Requer **Java 21**, **Maven** e o **Docker rodando** (os testes de integração sobem um PostgreSQL de verdade).

```bash
mvn verify                       # todos os testes
mvn test -Dtest='*ServiceTest'   # só um grupo
```

São **74 testes**, e cada funcionalidade é testada em vários níveis:

| Nível | Classes | O que garante | Precisa de |
|---|---|---|---|
| Unitário puro | `GoalProgressTest`, `MonthlyReportTest` | Os cálculos: só entrada e saída, sem Spring nem mocks | nada |
| Unitário | `*ServiceTest` | Regras de negócio, com o repository simulado (Mockito) | nada |
| Web | `*ControllerTest` | Status HTTP, JSON, validação e formato dos erros | nada |
| Integração | `*IntegrationTest` | A aplicação inteira contra um **PostgreSQL real** (Testcontainers), com as migrations | Docker |
| Idiomas | `LocalizationIntegrationTest`, `MessagesConsistencyTest` | Erros em português pelo `Accept-Language`, e as mesmas chaves nos dois arquivos de tradução | Docker (o primeiro) |
| Performance | `TransactionQueryCountTest` | Conta as consultas SQL da listagem para garantir que o N+1 não volte | Docker |

O **GitHub Actions** roda o build e todos os testes a cada push e pull request ([workflow](.github/workflows/ci.yml)).

## 🛠️ Tecnologias

| Camada | Tecnologias |
|---|---|
| Linguagem e framework | Java 21, Spring Boot 4 (Web MVC, Data JPA, Validation, Actuator) |
| Banco de dados | PostgreSQL 17, Flyway, Hibernate |
| Documentação da API | springdoc-openapi (Swagger UI) |
| Testes | JUnit 5, Mockito, AssertJ, MockMvc, Testcontainers |
| Infraestrutura | Docker (multi-stage), Docker Compose, GitHub Actions |
| Front-end | HTML, CSS e JavaScript puro (sem framework) |

## 🔭 O que eu mudaria se este projeto crescesse?

Hoje o projeto é feito para **uma pessoa** e **alguns milhares de transações**. As escolhas acima
foram conscientes para esse tamanho; é isto que eu mudaria se ele crescesse:

| Se crescesse para... | Problema que apareceria | O que eu faria |
|---|---|---|
| **Vários usuários** | Não existe dono dos dados: qualquer cliente vê e altera tudo | Autenticação com Spring Security + JWT, coluna `user_id` em contas, categorias, transações e metas, e **toda** consulta filtrando pelo dono (senão um usuário acessa o recurso de outro só trocando o id na URL) |
| **Anos de histórico** | Saldo e relatório são recalculados a cada requisição ([ADR 005](docs/adr/005-saldo-calculado.md), [ADR 007](docs/adr/007-relatorio-calculado-sob-demanda.md)) | "Fechamento" de mês: meses fechados viram um resumo gravado (não mudam mais), e só o mês aberto é somado na hora. Índice composto `(account_id, occurred_on)` para as consultas por conta e período |
| **Listas muito grandes** | Paginação por `OFFSET` fica lenta nas últimas páginas (o banco percorre tudo o que pula) | Paginação por cursor (keyset): "me dê as 20 transações anteriores à de id X" |
| **Edição simultânea** | Duas pessoas editando a mesma transação: a última gravação apaga a outra sem aviso | Optimistic locking com `@Version` e resposta `409 Conflict` |
| **Outras moedas** | Todo valor é um `BigDecimal` "solto", em reais implícitos | Value object `Money(amount, currency)` e saldo por moeda |
| **Mais funcionalidades** | Transferência entre contas hoje são duas transações manuais, que podem ficar pela metade | Transferência como operação própria (débito + crédito na mesma `@Transactional`), transações recorrentes e importação de extrato (CSV/OFX) |
| **Mais gente no código** | Os pacotes são separados por funcionalidade, mas nada impede que um dependa do outro de qualquer jeito | Spring Modulith (ou testes com ArchUnit) para garantir as fronteiras entre módulos. **Não** dividiria em microsserviços: o domínio é pequeno e as partes mudam juntas |
| **Produção de verdade** | Sem visibilidade do que acontece depois do deploy | Logs estruturados, métricas com Micrometer + Prometheus (o Actuator já está no projeto) e alertas

## 👤 Autor

Feito por **Thales Ribeiro**, desenvolvido com o apoio do Claude Code como forma de estudar a estrutura de um projeto Spring Boot completo. Revisei e estudo cada decisão registrada nos ADRs.

[![GitHub](https://img.shields.io/badge/GitHub-takezo--code-181717?logo=github)](https://github.com/takezo-code)
