# ADR 001: Arquitetura em camadas, organizada por funcionalidade

## Status
Aceito

## Contexto
Projeto inicial do portfólio: uma API REST de gestão financeira pessoal, com domínio simples
(contas, categorias, transações, metas) e um único desenvolvedor. O objetivo é ter código fácil
de entender e testar, sem complexidade antes da hora.

## Opções consideradas
1. **Camadas organizadas por tipo** (`controllers/`, `services/`, `repositories/`)
2. **Camadas organizadas por funcionalidade** (`category/`, `transaction/`, cada uma com controller, service e repository)
3. **Arquitetura hexagonal** (domínio isolado com ports e adapters)

## Decisão
Opção 2: camadas `controller → service → repository`, **agrupadas por funcionalidade**.

```
com.portfolio.finance
├── category/           ← tudo de categoria junto
│   ├── Category, CategoryRepository, CategoryService, CategoryController
│   └── dto/
└── shared/exception/   ← o que é comum a todas as funcionalidades
```

Regras:
- Controller só cuida de HTTP (status, validação de formato) e delega ao service.
- Regra de negócio fica no service.
- Entidades JPA não saem do service: a API recebe e devolve DTOs (`record`).
- `open-in-view` desligado: nenhuma consulta ao banco acontece escondida na camada web.

## Consequências
+ Fácil de navegar: para mexer em categoria, tudo está numa pasta só.
+ Cada funcionalidade pode virar um módulo ou serviço separado no futuro com pouco esforço.
+ Testável: service testado com Mockito, controller com `@WebMvcTest`.
- O service depende diretamente do Spring Data (`JpaRepository`). Trocar a persistência
  exigiria mudar o service. Para este projeto é aceitável; no projeto 2 a arquitetura
  hexagonal resolve isso.
- Com `open-in-view` desligado, relacionamentos lazy precisam ser carregados no service
  (`JOIN FETCH` / `@EntityGraph`), senão dão `LazyInitializationException`.
