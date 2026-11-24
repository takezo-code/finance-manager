# ADR 004: O tipo da transação (receita/despesa) vem da categoria

## Status
Aceito

## Contexto
Toda transação é uma receita ou uma despesa, e toda transação tem uma categoria. As categorias
já têm um tipo (`INCOME` ou `EXPENSE`). Precisamos decidir onde fica a informação
"isso é receita ou despesa".

## Opções consideradas
1. **Campo `type` na transação**, enviado pelo cliente.
2. **Sinal do valor**: positivo é receita, negativo é despesa.
3. **Tipo derivado da categoria**: a transação não guarda tipo; ele vem de `category.type`.

## Decisão
Opção 3. O valor (`amount`) é sempre positivo (`CHECK (amount > 0)` no banco e `@Positive`
no DTO), e o tipo é calculado por `Transaction.getType()`, que retorna `category.getType()`.

## Consequências
+ **Impossível ficar inconsistente**: não existe "receita na categoria Groceries".
  Com a opção 1, essa combinação seria possível e exigiria validação extra.
+ O cliente envia menos dados e não precisa pensar em sinal.
+ Filtrar por tipo é filtrar por `category.type` (um JOIN que já fazemos para mostrar a categoria).
- Mudar o tipo de uma categoria muda retroativamente o tipo de todas as suas transações.
  Aceitável aqui; se fosse um problema, o tipo da categoria poderia ser imutável.
- Transferência entre contas (sai de uma, entra em outra) não se encaixa bem nesse modelo.
  Fica fora do escopo por enquanto; se entrar, será um conceito próprio.
