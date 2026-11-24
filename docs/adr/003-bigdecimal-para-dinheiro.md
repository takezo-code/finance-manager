# ADR 003: BigDecimal e NUMERIC(19,2) para valores monetários

## Status
Aceito

## Contexto
Contas têm saldo inicial, e em breve transações terão valores. Precisamos representar dinheiro
sem erros de arredondamento, desde o JSON até o banco.

Tipos de ponto flutuante (`double`, `float` no Java; `REAL`, `DOUBLE PRECISION` no Postgres)
guardam números em base 2 e não conseguem representar exatamente valores como 0,10:

```java
0.1 + 0.2              // 0.30000000000000004  (double)
new BigDecimal("0.1").add(new BigDecimal("0.2"))  // 0.3  (exato)
```

Somando milhares de transações, esses erros se acumulam e o saldo fica errado em centavos.

## Opções consideradas
1. `double` no Java e `DOUBLE PRECISION` no banco
2. `long` guardando centavos (ex: R$ 12,34 → 1234)
3. **`BigDecimal` no Java e `NUMERIC(19,2)` no banco**

## Decisão
Opção 3.

- Java: `BigDecimal` em entidades e DTOs.
- Banco: `NUMERIC(19,2)`, decimal exato com 2 casas e até 17 dígitos na parte inteira.
- Validação: `@Digits(integer = 17, fraction = 2)` no DTO, igual ao limite da coluna.
  Um valor como `10.555` é **rejeitado com 400**, em vez de ser arredondado em silêncio.
- Testes: comparar com `isEqualByComparingTo`, porque `BigDecimal.equals()` considera a escala
  (`1.50` não é `equals` a `1.5`, mas são iguais em valor).
- Criar a partir de String (`new BigDecimal("0.10")`), nunca de double (`new BigDecimal(0.1)`
  vira `0.1000000000000000055511151231257827...`).

## Consequências
+ Cálculos exatos, sem centavos "perdidos".
+ O tipo do banco e o da aplicação têm o mesmo comportamento.
+ No JSON, o valor sai como número (`1234.56`), fácil de consumir.
- `BigDecimal` é mais verboso: `a.add(b)` em vez de `a + b`.
- Uma moeda só (sem campo de moeda). Suportar várias moedas exigiria guardar o código da moeda
  junto com o valor.
- O front ainda faz uma soma em JavaScript (número de ponto flutuante) só para exibição. Os
  cálculos que importam (saldo, relatório) serão feitos no backend.
