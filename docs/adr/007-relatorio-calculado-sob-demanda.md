# ADR 007: Relatório mensal calculado sob demanda, com a soma feita no banco

## Status
Aceito

## Contexto
O relatório mensal mostra, para um mês (e opcionalmente uma conta): total de receitas, total de
despesas, saldo do mês e o total de cada categoria com a sua porcentagem. Precisamos decidir
**quando** esses números são calculados e **onde** a soma acontece.

## Opções consideradas
1. **Tabela de resumo** (`monthly_summaries`) atualizada a cada transação criada, editada ou excluída.
2. **Carregar as transações do mês** e somar em Java.
3. **Uma consulta agregada** (`SUM` + `GROUP BY` por categoria) a cada requisição, e o resto da conta
   (totais, saldo, porcentagens) em Java.

## Decisão
Opção 3, seguindo o mesmo princípio do saldo calculado (ADR 005).

- `ReportRepository.sumByCategory` devolve **uma linha por categoria**, já somada pelo banco.
  O filtro de conta é opcional na mesma consulta: `(:accountId is null or t.account.id = :accountId)`.
- `MonthlyReport.calculate` é um **value object** (como o `GoalProgress`): função pura que separa
  receitas de despesas, soma os totais, calcula o saldo e a porcentagem de cada categoria.
- `ReportRepository` estende `Repository` (interface vazia), e não `JpaRepository`: é só leitura,
  não expõe `save`/`delete`.
- Sem mês informado, o relatório é do mês atual, vindo do `Clock` injetado.

Regras:
- A porcentagem de uma categoria é relativa ao **seu tipo**: uma despesa é uma fatia do total de
  despesas, não da receita. Arredondada para o inteiro mais próximo, então as linhas podem somar 99 ou 101.
- Categorias sem transações no mês não aparecem (não há linha para agrupar).
- Conta inexistente é **404**, e não um relatório vazio: provavelmente o cliente mandou um id errado.
- Mês inválido (`2026-13`) é **400**, convertido pelo próprio Spring para `YearMonth`.

## Consequências
+ Uma única fonte da verdade: editar ou excluir uma transação de outubro já muda o relatório de outubro,
  sem nenhuma tabela para manter sincronizada.
+ O banco devolve poucas linhas (uma por categoria), não milhares de transações.
+ A matemática do relatório é testável sem Spring, sem banco e sem mocks (`MonthlyReportTest`).
- Cada requisição refaz a soma. Com o índice que já existe em `transactions (occurred_on)` isso continua rápido
  para o volume de uma pessoa; com muitos usuários e anos de histórico, a opção 1 (ou um cache
  dos meses já fechados) passaria a valer a pena.
