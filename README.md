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
- [x] Contas: corrente, poupança e carteira (CRUD, saldo inicial com valor exato, nome único)
- [ ] Transações vinculadas a conta e categoria, com filtros por período
- [ ] Metas de economia com progresso
- [ ] Relatório mensal (total por categoria, saldo do mês)

## 🛠️ Tecnologias

Java 21 · Spring Boot 4 · Spring Data JPA · PostgreSQL 17 · Flyway · Bean Validation ·
springdoc-openapi (Swagger) · JUnit 5 · Mockito · Testcontainers · Docker · GitHub Actions

## 🧠 Decisões técnicas

| Decisão | Por quê |
|---|---|
| Camadas por funcionalidade | Código de cada funcionalidade junto, fácil de navegar e de separar no futuro ([ADR 001](docs/adr/001-arquitetura-em-camadas.md)) |
| Flyway + `ddl-auto: validate` | Schema versionado e igual em todos os ambientes ([ADR 002](docs/adr/002-flyway-para-versionar-o-banco.md)) |
| `BigDecimal` + `NUMERIC(19,2)` para dinheiro | Cálculos exatos, sem erro de arredondamento ([ADR 003](docs/adr/003-bigdecimal-para-dinheiro.md)) |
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

O banco já sobe com contas e categorias de exemplo. Há requisições prontas em [`requests.http`](requests.http).

### Rodando pela IDE

Suba só o banco com `docker compose up postgres` e rode a classe `FinanceApplication`.

## 🧪 Testes

Requer Java 21, Maven e Docker rodando (para o Testcontainers).

```bash
mvn verify
```

| Tipo | Classe | O que testa |
|---|---|---|
Cada funcionalidade tem os três níveis de teste:

| Tipo | Classes | O que testa |
|---|---|---|
| Unitário | `CategoryServiceTest`, `AccountServiceTest` | Regras de negócio, com repository mockado |
| Web | `CategoryControllerTest`, `AccountControllerTest` | Status HTTP, JSON, validação e erros |
| Integração | `CategoryIntegrationTest`, `AccountIntegrationTest` | Aplicação inteira + PostgreSQL real + migrations |

## 📚 O que aprendi

<!-- Preencher ao longo do projeto: o que foi difícil, o que você faria diferente. -->
