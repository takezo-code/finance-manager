# ADR 008: Sistema em inglês e português (internacionalização)

## Status
Aceito

## Contexto
O sistema precisa funcionar em **inglês e português**: a tela e as mensagens que a API devolve
(erros de validação, de regra de negócio, recurso não encontrado). Precisamos decidir **como o
idioma é escolhido**, **onde os textos ficam** e **o que é traduzido**.

## Opções consideradas
1. **Parâmetro na URL** (`?lang=pt`) ou um caminho por idioma (`/pt/api/...`).
2. **Cabeçalho `Accept-Language`**, o padrão HTTP para o cliente dizer em que idioma quer a resposta.
3. **Só traduzir na tela**: a API responde sempre em inglês e o front traduz os erros.

## Decisão
Opção 2.

**API**
- O idioma vem do cabeçalho `Accept-Language` (`LocaleConfig`). `pt`, `pt-BR` e `pt-PT` viram português;
  qualquer outro idioma, ou nenhum cabeçalho, vira inglês. O padrão é fixo em inglês, e não o idioma do
  servidor, para a mesma requisição ter a mesma resposta em qualquer máquina.
- Os textos ficam em `messages.properties` (inglês) e `messages_pt.properties` (português), com as mesmas chaves.
- Os services **não escrevem frases**: lançam exceções com um código e argumentos
  (`new BusinessRuleException("account.has-transactions", nome)`). Só o `GlobalExceptionHandler`
  transforma o código em texto, no idioma da requisição.
- As validações dos DTOs usam chaves (`message = "{validation.required}"`), traduzidas pelo Spring Boot.
- Os erros do próprio Spring (parâmetro inválido) também são traduzidos, pelas chaves `problemDetail.*`.

**Tela**
- Um seletor English/Português no topo. A escolha fica salva no navegador (`localStorage`); na primeira
  visita, vale o idioma do navegador.
- Os textos ficam em `js/i18n.js`. O HTML marca cada texto com `data-i18n="chave"`, e o JavaScript usa `t("chave")`.
- Toda chamada à API envia `Accept-Language`, então os erros chegam no mesmo idioma da tela.
- Valores e datas seguem o idioma (`R$ 1.234,56` / `R$1,234.56`); a moeda continua sendo o real.

**O que não é traduzido:** os dados do usuário (nomes de contas e categorias, descrições) e os valores
de enum da API (`INCOME`, `CHECKING`), que são o contrato da API, não texto para pessoas.

## Consequências
+ Padrão HTTP: navegadores, Postman e outros clientes já sabem mandar o idioma, sem nada específico deste projeto.
+ Sem cabeçalho, a API responde exatamente como antes: os testes antigos, em inglês, continuam valendo
  e provam isso.
+ Regra de negócio separada de texto: o service decide **o que** aconteceu; a camada web decide **como dizer**.
+ `MessagesConsistencyTest` falha se uma chave existir em um idioma e não no outro, em vez de a
  tradução faltar em silêncio.
- Os textos ficam em dois lugares: `messages*.properties` (API) e `i18n.js` (tela). Um terceiro idioma
  exige mexer nos dois.
- Os dados de exemplo (seed) estão em inglês e continuam em inglês na tela em português.
