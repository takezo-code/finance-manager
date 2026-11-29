# 💰 Finance Manager

![CI](https://github.com/takezo-code/finance-manager/actions/workflows/ci.yml/badge.svg)

API REST para controle de finanças pessoais: contas, categorias, receitas, despesas, metas e relatório mensal.
Primeiro projeto do meu portfólio backend, focado em **fundamentos bem feitos**: REST, JPA, validação,
tratamento de erros e testes.

<!-- TODO: gravar um GIF da tela (ScreenToGif) e salvar em docs/demo.gif -->
<!-- ![demo](docs/demo.gif) -->

## 🏗️ Arquitetura

Monolito em camadas, organizado por funcionalidade ([ADR 001](docs/adr/001-arquitetura-em-camadas.md)).

```
Navegador / Swagger
        │  HTTP + JSON
        ▼
┌────────────────────┐
│ Controller         │  status HTTP, validação de formato (@Valid)
├────────────────────┤
│ Service            │  regras de negócio, transações
├────────────────────┤
│ Repository (JPA)   │  acesso a dados
└────────┬───────────┘
         ▼
   PostgreSQL  ←  schema versionado pelo Flyway
```

## ✨ Funcionalidades

- [x] Categorias de receita e despesa (CRUD, paginação, filtro por tipo, nome único por tipo)
- [x] Contas: corrente, poupança e carteira (CRUD, nome único, **saldo atual calculado** a partir das transações)
- [x] Transações vinculadas a conta e categoria, com filtros combináveis (conta, categoria, tipo, período)
- [x] Proteção: não é possível excluir conta ou categoria que tenha transações (nem conta com metas)
- [x] Metas de economia vinculadas a uma conta: progresso, status (em andamento, concluída, atrasada) e valor mensal sugerido
- [x] Relatório mensal: receitas, despesas, saldo do mês e total de cada categoria com porcentagem (geral ou por conta)

## 🛠️ Tecnologias

Java 21 · Spring Boot 4 · Spring Data JPA · PostgreSQL 17 · Flyway · Bean Validation ·
springdoc-openapi (Swagger) · JUnit 5 · Mockito · Testcontainers · Docker · GitHub Actions

## 🧠 Decisões técnicas

| Decisão | Por quê |
|---|---|
| Camadas por funcionalidade | Código de cada funcionalidade junto, fácil de navegar e de separar no futuro ([ADR 001](docs/adr/001-arquitetura-em-camadas.md)) |
| Flyway + `ddl-auto: validate` | Schema versionado e igual em todos os ambientes ([ADR 002](docs/adr/002-flyway-para-versionar-o-banco.md)) |
| `BigDecimal` + `NUMERIC(19,2)` para dinheiro | Cálculos exatos, sem erro de arredondamento ([ADR 003](docs/adr/003-bigdecimal-para-dinheiro.md)) |
| Tipo da transação vem da categoria | Impossível lançar "receita" numa categoria de despesa ([ADR 004](docs/adr/004-tipo-da-transacao-vem-da-categoria.md)) |
| Saldo calculado, não armazenado | Uma única fonte da verdade, sem problema de concorrência ([ADR 005](docs/adr/005-saldo-calculado.md)) |
| Progresso da meta como value object + `Clock` injetado | Lógica pura e testável; testes congelam "hoje" e não quebram com o tempo ([ADR 006](docs/adr/006-progresso-da-meta.md)) |
| Relatório calculado sob demanda, soma no banco | Uma consulta `SUM` + `GROUP BY` devolve uma linha por categoria; sem tabela de resumo para manter sincronizada ([ADR 007](docs/adr/007-relatorio-calculado-sob-demanda.md)) |
| `@EntityGraph` na listagem de transações | Evita o problema N+1: 1 consulta em vez de ~10 (provado em `TransactionQueryCountTest`) |
| Filtros com `Specification` | Filtros opcionais combináveis sem um método de repository por combinação |
| DTOs com `record` | O contrato da API não depende da entidade JPA |
| Erros no padrão `ProblemDetail` (RFC 9457) | Formato padronizado de erro para qualquer cliente |
| `open-in-view: false` | Nenhuma consulta escondida na camada web |
| Testcontainers | Testes de integração contra um PostgreSQL real, não um banco em memória |

## ▶️ Como rodar

Pré-requisito: apenas **Docker**.

```bash
docker compose up --build
```

- App: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- Health check: http://localhost:8080/actuator/health

O banco já sobe com contas, categorias, dois meses de transações e metas de exemplo. Há requisições prontas em [`requests.http`](requests.http).

### Rodando pela IDE

Suba só o banco com `docker compose up postgres` e rode a classe `FinanceApplication`.

## 🧪 Testes

Requer Java 21, Maven e Docker rodando (para o Testcontainers).

```bash
mvn verify
```

Cada funcionalidade tem os três níveis de teste:

| Tipo | Classes | O que testa |
|---|---|---|
| Unitário puro | `GoalProgressTest`, `MonthlyReportTest` | Cálculos de progresso e do relatório: só entrada e saída, sem Spring nem mocks |
| Unitário | `*ServiceTest` | Regras de negócio, com repository mockado |
| Web | `*ControllerTest` | Status HTTP, JSON, validação, filtros e erros |
| Integração | `*IntegrationTest` | Aplicação inteira + PostgreSQL real + migrations |
| Performance | `TransactionQueryCountTest` | Conta as consultas SQL da listagem para garantir que não há N+1 |

## 📚 O que aprendi

<!-- Preencher ao longo do projeto: o que foi difícil, o que você faria diferente. -->
