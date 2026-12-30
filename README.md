# DSCommerce

API de comércio eletrônico em **Java 17** e **Spring Boot 4**: catálogo de produtos, pedidos e acesso por perfil com OAuth2 e JWT.

Desenvolvi o projeto durante a formação da [DevSuperior](https://devsuperior.com.br). Depois revisei o código, corrigi falhas e criei os testes automatizados.

## O que a API faz

- Lista produtos com paginação, ordenação e busca por nome.
- Permite que o administrador cadastre, altere e exclua produtos.
- Permite que o cliente faça pedidos e consulte os próprios pedidos.
- Autentica por e-mail e senha e devolve um token JWT.

## Regras de negócio

- O preço do pedido vem sempre do catálogo. Um valor enviado pelo cliente é ignorado.
- O mesmo produto repetido no pedido vira um item só, com a quantidade somada.
- A quantidade por item vai de 1 a 9999.
- O cliente só vê os próprios pedidos. O administrador vê todos.
- Um produto que já foi vendido não pode ser excluído.
- Os valores usam `BigDecimal`, para não perder centavos na soma.

## Rotas

| Método | Rota | Quem acessa |
|---|---|---|
| `POST` | `/oauth2/token` | Público (login) |
| `GET` | `/products` | Público |
| `GET` | `/products/{id}` | Público |
| `POST` | `/products` | Administrador |
| `PUT` | `/products/{id}` | Administrador |
| `DELETE` | `/products/{id}` | Administrador |
| `GET` | `/categories` | Público |
| `GET` | `/users/me` | Usuário logado |
| `POST` | `/orders` | Cliente |
| `GET` | `/orders/{id}` | Dono do pedido ou administrador |

Os erros de regra de negócio e de validação usam o mesmo formato. Dados inválidos respondem 422 e dizem qual campo corrigir:

```json
{
  "timestamp": "2026-12-30T21:00:00Z",
  "status": 422,
  "error": "Dados inválidos",
  "path": "/orders",
  "errors": [
    { "fieldName": "items[0].quantity", "message": "A quantidade precisa ser maior que zero" }
  ]
}
```

## Como rodar

Você só precisa do Java 17 ou mais novo. O banco H2 roda em memória e já vem com dados de exemplo.

```bash
git clone https://github.com/Guga-Nascimento/DSCommerce.git
cd DSCommerce
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd` no lugar de `./mvnw`. A API abre em `http://localhost:8080`.

Usuários de exemplo, os dois com a senha `123456`:

| E-mail | Perfil |
|---|---|
| `maria@gmail.com` | Cliente |
| `alex@gmail.com` | Cliente e administrador |

Para entrar e fazer um pedido:

```bash
# 1. Login: copie o access_token da resposta
curl -u myclientid:myclientsecret http://localhost:8080/oauth2/token \
  -d grant_type=password -d username=maria@gmail.com -d password=123456

# 2. Pedido
curl http://localhost:8080/orders \
  -H "Authorization: Bearer SEU_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"items": [{"productId": 1, "quantity": 2}]}'
```

As credenciais acima servem só para desenvolvimento. Em outro ambiente, defina `CLIENT_ID`, `CLIENT_SECRET`, `JWT_DURATION` e `CORS_ORIGINS`.

## Testes

```bash
./mvnw test
```

São 46 testes. Eles usam o banco H2 e fazem login de verdade, então conferem a segurança junto com as regras: catálogo, validação, permissões de cada perfil, pedidos e CORS. Um deles sobe o servidor em uma porta real, para garantir que a aplicação inicia.

## Organização do código

```
controllers/   rotas e tratamento de erros
services/      regras de negócio
repositories/  acesso ao banco
entities/      tabelas
DTO/           dados que entram e saem da API
config/        segurança, OAuth2 e CORS
```
