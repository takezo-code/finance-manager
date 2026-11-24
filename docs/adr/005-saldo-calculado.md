# ADR 005: Saldo da conta calculado, não armazenado

## Status
Aceito

## Contexto
Cada conta precisa mostrar seu saldo atual: saldo inicial + receitas − despesas.
Transações podem ser criadas, editadas (inclusive trocando de conta) e excluídas.

## Opções consideradas
1. **Coluna `balance` em `accounts`**, atualizada a cada operação com transação.
2. **Saldo calculado** a cada leitura, somando as transações no banco.

## Decisão
Opção 2. O saldo atual não existe no banco: `AccountRepository.sumTransactionsByAccount`
faz um `SUM` com `GROUP BY` e o `AccountResponse` soma isso ao saldo inicial.

Para a listagem de contas, os totais de **todas as contas da página** vêm em **uma única
consulta** (`WHERE account_id IN (...)`), e não uma consulta por conta.

## Consequências
+ **Uma única fonte da verdade**: as transações. O saldo nunca diverge delas.
+ Editar, excluir ou mover uma transação entre contas não exige lógica extra de ajuste.
+ Sem problema de concorrência: com a opção 1, duas transações criadas ao mesmo tempo
  poderiam ler o mesmo saldo e uma atualização sobrescrever a outra (exigiria lock).
- Cada leitura de conta faz uma consulta de soma. Com o índice em `transactions.account_id`,
  isso é rápido para o volume de um app pessoal.
- Se o volume crescer muito (milhões de transações por conta), a alternativa seria guardar
  saldos consolidados por mês (snapshot) e somar só as transações depois do último snapshot.

## Nota de implementação
A consulta está em JPQL dentro de `AccountRepository` e referencia a entidade `Transaction`
como texto. Isso evita que o pacote `account` dependa do código do pacote `transaction`
(a dependência continua sendo só `transaction → account`).
