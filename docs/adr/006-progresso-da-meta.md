# ADR 006: Progresso da meta calculado a partir do saldo de uma conta

## Status
Aceito

## Contexto
Uma meta ("juntar R$ 15.000 até junho de 2027") precisa mostrar quanto já foi guardado, quanto
falta, a porcentagem, o status (em andamento, concluída, atrasada) e quanto guardar por mês.
Precisamos decidir **de onde vem o "quanto já foi guardado"** e **como lidar com a data de hoje**.

## Opções consideradas
1. **Depósitos próprios da meta**: o usuário registra "guardei R$ 500 na meta X".
2. **Meta vinculada a uma conta**: o valor guardado é o saldo atual da conta.

## Decisão
Opção 2. Cada meta aponta para uma conta (`goals.account_id`), e o valor guardado é o saldo
atual dessa conta (ADR 005), nunca abaixo de zero.

O progresso é um **value object** (`GoalProgress`): uma função pura que recebe o valor alvo,
o saldo, o prazo e a data de hoje, e devolve o resultado. Nada é guardado no banco.

A data de hoje vem de um `Clock` injetado (`ClockConfig`), e não de `LocalDate.now()` direto.

Regras:
- **Concluída** quando o saldo alcança o alvo, mesmo depois do prazo.
- **Atrasada** quando o prazo passou e o alvo não foi alcançado. O dia do prazo ainda conta
  como "em andamento".
- Porcentagem arredondada **para baixo**, limitada a 100: 99,99% aparece como 99, não como concluída.
- Valor mensal sugerido = quanto falta ÷ meses restantes (contando o mês atual),
  arredondado **para cima** no centavo, para não faltar dinheiro no fim.

## Consequências
+ Nenhum dado duplicado: o usuário já registra receitas e despesas; a meta só observa a conta.
+ `GoalProgress` é testável sem Spring, sem banco e sem mocks (`GoalProgressTest`).
+ Com `Clock` injetado, os testes congelam "hoje" (`Clock.fixed`) e não quebram com o passar do tempo.
- Duas metas na mesma conta "dividem" o mesmo saldo (cada uma vê o saldo inteiro).
  Uma conta separada por objetivo resolve isso, e é o que o seed faz.
- O status muda sozinho com o tempo (uma meta "em andamento" vira "atrasada" quando o prazo passa).
  É o comportamento esperado, mas significa que o seed mostra situações diferentes dependendo
  do dia em que o projeto é rodado.
