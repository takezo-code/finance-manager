# ADR 002: Flyway para versionar o schema do banco

## Status
Aceito

## Contexto
O schema do PostgreSQL vai mudar conforme novas funcionalidades entram (contas, transações, metas).
Precisamos que qualquer pessoa que clonar o projeto tenha exatamente o mesmo banco, e que os
testes de integração rodem contra o schema real.

## Opções consideradas
1. `spring.jpa.hibernate.ddl-auto=update` (Hibernate cria e altera as tabelas)
2. **Flyway** (migrations SQL versionadas)
3. Liquibase (migrations em XML/YAML/SQL)

## Decisão
Flyway, com migrations em SQL puro em `src/main/resources/db/migration`, e o Hibernate em
modo `validate` (só confere se as entidades batem com o banco, nunca altera nada).

Convenções:
- `V{n}__description.sql` em inglês, por exemplo `V3__create_transactions_table.sql`.
- Migration aplicada **nunca é editada**: qualquer mudança vira uma nova migration.
- Dados de exemplo (seed) também são migrations, para o projeto já abrir com dados.

## Consequências
+ Histórico do banco versionado junto com o código, revisável em PR.
+ O mesmo schema em dev, testes (Testcontainers) e produção.
+ SQL puro: controle total sobre índices, constraints e tipos (ex: índice único com `LOWER(name)`).
- É preciso escrever o SQL à mão a cada mudança de entidade.
- O seed como migration roda em todo ambiente. Se um dia houver produção real, mover o seed
  para um perfil `dev` (ex: `spring.flyway.locations` diferente por perfil).
