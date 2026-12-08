# PicPay Simplificado

API de transferências financeiras em Java 17 com Spring Boot 3.

## Visão geral

A aplicação expõe o endpoint de transferência:

- `POST /transfer`
- Body esperado: `{ "value": 100.0, "payer": 4, "payee": 15 }`

A regra de negócio cobre:

- validação de usuário pagador e recebedor;
- pagamento de merchants bloqueado;
- saldo insuficiente rejeitado;
- autorização externa obrigatória;
- transação atômica para débito/crédito;
- notificação pós-sucesso sem reverter a operação.

## Requisitos

- Java 17
- Maven Wrapper (incluído no projeto)

## Executando a aplicação

```bash
./mvnw clean spring-boot:run
```

A API fica disponível em `http://localhost:8080`.

Na inicialização, são criados idempotentemente os usuários de desenvolvimento `common.payer@example.com` (COMMON, saldo inicial de `1000.00`) e `merchant.payee@example.com` (MERCHANT, saldo inicial de `0.00`), ambos com carteira. Em um banco H2 vazio, eles recebem os IDs `1` e `2`, respectivamente.

## Executando com Docker

Construa a imagem e inicie o container:

```bash
docker build -t picpay-simplificado .
docker run --rm -p 8080:8080 picpay-simplificado
```

A imagem compila o projeto com Java 17 e executa o JAR em uma imagem Java 17 runtime. A API fica disponível em `http://localhost:8080`. O perfil padrão continua usando o banco H2 em memória configurado em `src/main/resources/application.yml`; os dados são descartados quando o container é encerrado.

## Exemplo de requisição

```bash
curl -X POST http://localhost:8080/transfer \
  -H "Content-Type: application/json" \
  -d '{"value":100.0,"payer":1,"payee":2}'
```

## Testes

Para rodar a suíte automatizada:

```bash
./mvnw test
```

### Testes manuais no Postman

Importe `postman/PicPay-Simplificado.postman_collection.json` no Postman. Inicie a aplicação e execute os requests da coleção; ela cobre uma transferência válida, merchant como pagador, saldo insuficiente, pagador/recebedor inexistentes e payload inválido. A coleção usa `http://localhost:8080` e os usuários seed `payer=1` e `merchant=2`. O cenário de sucesso depende da aprovação do serviço autorizador externo e pode precisar ser repetido caso ele negue a solicitação.

## Integração contínua

O projeto usa GitHub Actions para executar os testes em cada `push` e `pull_request`.

## Estrutura principal

- `src/main/java/com/estudos/felipe/desafio/service` — regras de transferência
- `src/main/java/com/estudos/felipe/desafio/client` — integrações externas
- `src/main/java/com/estudos/felipe/desafio/domain` — entidades do domínio
- `src/test/java` — testes unitários



