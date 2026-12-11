# API da Loja

API REST para categorias, produtos, encomendas e autenticação JWT. Foi implementada com Spring Boot, Java 21, Spring MVC, Spring Data JPA e Spring Security.

## Requisitos

- Java 21
- MySQL disponível localmente ou em um servidor acessível
- Maven Wrapper incluído neste projeto

O endereço base local é `http://localhost:8080`.

## Preparar e executar

1. Crie o banco no MySQL:

   ```sql
   CREATE DATABASE lojinha CHARACTER SET utf8mb4;
   ```

2. Configure as variáveis de ambiente antes de iniciar a aplicação. No PowerShell:

   ```powershell
   $env:SENHA_SQL = "sua-senha-do-mysql"
   $env:JWT_SECRET = "coloque-aqui-uma-chave-com-pelo-menos-32-caracteres"
   .\mvnw.cmd spring-boot:run
   ```

   `SENHA_SQL` é a senha do usuário MySQL configurado em `application.properties` (por padrão, `root`). `JWT_SECRET` deve ter pelo menos 32 bytes para assinar os tokens. Não compartilhe nem publique essa chave.

   No Linux ou macOS, use:

   ```bash
   export SENHA_SQL="sua-senha-do-mysql"
   export JWT_SECRET="coloque-aqui-uma-chave-com-pelo-menos-32-caracteres"
   ./mvnw spring-boot:run
   ```

3. A aplicação estará disponível em `http://localhost:8080`.

Para rodar os testes no Windows, use `.\mvnw.cmd test`; no Linux/macOS, use `./mvnw test`. Os testes usam H2 em memória e não precisam de uma instância do MySQL.

## Autenticação e autorização

Somente `POST /auth/cadastro` e `POST /auth/login` dispensam token. Todas as demais rotas exigem o cabeçalho abaixo:

```http
Authorization: Bearer SEU_TOKEN_JWT
```

O token expira após 24 horas. Não envie o token como parâmetro de URL.

Os papéis disponíveis são `CLIENTE` e `VENDEDOR`. O cadastro público sempre cria um `CLIENTE`; o campo `role`, se enviado no JSON, é ignorado. Para promover uma conta a vendedor, um operador autorizado pode executar no banco:

```sql
UPDATE usuarios
SET role = 'VENDEDOR'
WHERE email = 'vendedor@loja.com';
```

| Ação | CLIENTE | VENDEDOR |
|---|---:|---:|
| Consultar categorias | Sim | Sim |
| Criar, editar ou excluir categorias | Não | Sim |
| Consultar produtos | Sim | Sim |
| Criar, editar ou remover produtos | Não | Sim |
| Criar e consultar encomendas | Sim | Sim |
| Excluir encomenda própria | Sim | Sim |
| Consultar/excluir encomendas de outros clientes | Não | Sim |
| Alterar status de encomenda | Não | Sim |

Cada encomenda fica vinculada ao usuário autenticado que a criou. Clientes consultam e excluem apenas as próprias encomendas. Vendedores podem consultar e excluir encomendas de qualquer cliente.

## Endpoints

Todos os corpos e respostas são JSON (`Content-Type: application/json`). Os métodos de criação retornam `200 OK` com o DTO criado.

### Autenticação

#### `POST /auth/cadastro`

Cria uma conta de cliente e já devolve um token.

Requisição:

```json
{
  "nome": "Ana Silva",
  "email": "ana@example.com",
  "senha": "minha-senha"
}
```

Resposta `200 OK`:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "idUsuario": 1,
  "nome": "Ana Silva",
  "role": "CLIENTE"
}
```

Campos obrigatórios: `nome`, `email` válido e `senha` não vazia. Cadastro repetido para o mesmo e-mail retorna `400 Bad Request`.

#### `POST /auth/login`

Autentica uma conta existente.

Requisição:

```json
{
  "email": "ana@example.com",
  "senha": "minha-senha"
}
```

Resposta `200 OK`: o mesmo formato de `TokenResponse` mostrado no cadastro. E-mail ou senha inválidos retornam `401 Unauthorized`.

### Categorias

`GET /categorias` exige token de qualquer papel. Criar, editar e excluir categorias exige `VENDEDOR`.

#### `POST /categorias`

Cria uma categoria.

Requisição:

```json
{
  "nome": "Bebidas"
}
```

Resposta `200 OK`:

```json
{
  "id": 1,
  "nome": "Bebidas"
}
```

`nome` não pode ficar vazio.

#### `GET /categorias`

Lista as categorias.

Resposta `200 OK`:

```json
[
  {
    "id": 1,
    "nome": "Bebidas"
  }
]
```

#### `PUT /categorias/{id}`

Edita o nome da categoria. Exige `VENDEDOR`.

Requisição:

```json
{
  "nome": "Bebidas quentes"
}
```

Resposta `200 OK`: objeto da categoria atualizado. Categoria inexistente retorna `404`; nome já usado por outra categoria retorna `409 Conflict`.

#### `DELETE /categorias/{id}`

Exclui uma categoria. Exige `VENDEDOR`. Sucesso retorna `200 OK` sem corpo; categoria inexistente retorna `404`. Se houver produtos vinculados, retorna `409 Conflict`.

### Produtos

Consultar produtos exige token de qualquer papel. Criar, editar e remover produto exige `VENDEDOR`.

#### `POST /produtos`

Cria um produto associado a uma categoria existente.

Requisição:

```json
{
  "nome": "Café",
  "statusProduto": "ATIVO",
  "idCategoria": 1
}
```

Valores aceitos para `statusProduto`: `ATIVO`, `INATIVO`.

Resposta `200 OK`:

```json
{
  "id": 10,
  "nome": "Café",
  "statusProduto": "ATIVO",
  "idCategoria": 1,
  "nomeCategoria": "Bebidas"
}
```

Campos obrigatórios: `nome`, `statusProduto` e `idCategoria`. Categoria inexistente retorna `404 Not Found`.

#### `GET /produtos`

Lista os produtos.

Resposta `200 OK`:

```json
[
  {
    "id": 10,
    "nome": "Café",
    "statusProduto": "ATIVO",
    "idCategoria": 1,
    "nomeCategoria": "Bebidas"
  }
]
```

#### `PUT /produtos/{id}`

Atualiza nome, status e categoria de um produto. Exige `VENDEDOR` e recebe o mesmo formato de `POST /produtos`.

Requisição:

```json
{
  "nome": "Café especial",
  "statusProduto": "ATIVO",
  "idCategoria": 1
}
```

Resposta `200 OK`: objeto do produto atualizado. Produto ou categoria inexistente retorna `404`.

#### `DELETE /produtos/{id}`

Remove o produto indicado. Exemplo: `DELETE /produtos/10`. Exige `VENDEDOR`. Sucesso retorna `200 OK` sem corpo; produto inexistente retorna `404 Not Found`. Produto usado por uma encomenda retorna `409 Conflict` para preservar o histórico.

### Encomendas

Criar encomenda exige token de qualquer papel. O cliente é obtido do token; não envie `idCliente` no corpo. Um cliente só lista, consulta ou exclui suas próprias encomendas. Vendedores podem consultar e excluir encomendas de qualquer cliente e alterar o status.

#### `POST /encomendas`

Cria uma encomenda. Informe os IDs dos produtos; o nome de cada produto é copiado para o item no momento da criação. A encomenda começa no status `PREPARACAO`; `dataEncomenda` é preenchida pelo servidor e `dataEntrega` começa como `null`.

Requisição:

```json
{
  "descricao": "Pedido para retirada",
  "itensEncomenda": [
    { "idProduto": 10 },
    { "idProduto": 11 }
  ]
}
```

`descricao` não pode ficar vazia e `itensEncomenda` precisa conter pelo menos um item. Cada `idProduto` deve existir.

Resposta `200 OK`:

```json
{
  "id": 25,
  "idCliente": 1,
  "descricao": "Pedido para retirada",
  "statusEncomenda": "PREPARACAO",
  "dataEncomenda": "2026-12-11T15:20:30.123456",
  "dataEntrega": null,
  "itensEncomenda": [
    {
      "id": 40,
      "nomeProduto": "Café",
      "idProduto": 10
    },
    {
      "id": 41,
      "nomeProduto": "Chá",
      "idProduto": 11
    }
  ]
}
```

As datas usam o formato ISO local (`yyyy-MM-dd'T'HH:mm:ss`), sem informação de fuso horário.

#### `GET /encomendas`

Lista encomendas do usuário autenticado. Para `CLIENTE`, retorna apenas as próprias encomendas; para `VENDEDOR`, retorna todas. A resposta é um array de objetos no formato mostrado acima.

#### `GET /encomendas/cliente/{idCliente}`

Lista encomendas de um cliente específico. O próprio cliente pode consultar seu ID; vendedores podem consultar qualquer cliente. Um cliente que tente consultar outro retorna `403 Forbidden`.

#### `GET /encomendas/{id}`

Consulta uma encomenda pelo ID. Exemplo: `GET /encomendas/25`. O cliente dono e vendedores têm acesso; outros clientes recebem `403 Forbidden`. Encomenda inexistente retorna `404 Not Found`.

#### `PATCH /encomendas/{id}/status?status={STATUS}`

Altera o status da encomenda e exige `VENDEDOR`. Valores permitidos:

- `ENVIADA`
- `PREPARACAO`
- `PRONTA_PARA_BUSCAR`

Exemplo: `PATCH /encomendas/25/status?status=PRONTA_PARA_BUSCAR`.

Resposta `200 OK`: objeto da encomenda atualizado. Ao definir `PRONTA_PARA_BUSCAR`, o servidor preenche `dataEntrega` com a data e hora atuais. Atualmente, qualquer um dos status permitidos pode ser escolhido sem uma regra de transição entre estados.

#### `DELETE /encomendas/{id}`

Exclui uma encomenda e seus itens. O cliente dono pode excluir a própria encomenda; vendedores podem excluir qualquer encomenda. Outros clientes recebem `403 Forbidden`; encomenda inexistente retorna `404`. Sucesso retorna `200 OK` sem corpo.

## Exemplo de uso completo

1. Faça `POST /auth/cadastro` e copie o valor de `token` da resposta.
2. Envie `Authorization: Bearer SEU_TOKEN_JWT` nas chamadas protegidas.
3. Use `POST /categorias` para criar uma categoria.
4. Use uma conta `VENDEDOR` para criar produtos com o `idCategoria` retornado.
5. Use `POST /encomendas` com os `idProduto` desejados.
6. Consulte a encomenda com `GET /encomendas/{id}`. Um vendedor pode atualizar seu status com o endpoint `PATCH`.

## Erros e respostas

| Status HTTP | Significado |
|---|---|
| `400 Bad Request` | JSON inválido, validação falhou, e-mail já cadastrado ou valor de enum inválido |
| `401 Unauthorized` | Token ausente/inválido/expirado ou credenciais de login inválidas |
| `403 Forbidden` | Usuário autenticado sem papel `VENDEDOR` tentou uma operação restrita |
| `404 Not Found` | Categoria, produto ou encomenda referenciada não existe |
| `409 Conflict` | Categoria ainda possui produtos, produto consta em encomendas ou nome da categoria já está em uso |

Erros de validação, regra de negócio e recurso não encontrado usam este formato:

```json
{
  "mensagem": "Produto não encontrado: 999",
  "data": "2026-12-11T15:25:00.123456"
}
```

Para `401`, o endpoint de login retorna a mensagem `E-mail ou senha inválidos`; requisições protegidas sem autenticação podem retornar sem corpo. Acesso negado por papel retorna `403`.

## CORS

CORS aceita requisições de qualquer origem, método e cabeçalho. Credenciais de navegador/cookies não são permitidas (`allowCredentials=false`). Frontends devem enviar o JWT no cabeçalho `Authorization`.

## Observações sobre o escopo atual

- Categorias e produtos são gerenciados por vendedores; categorias vinculadas a produtos e produtos usados em encomendas não podem ser excluídos.
- Encomendas são isoladas pelo cliente dono, exceto para vendedores, que podem consultar e excluir qualquer encomenda.
- O endpoint de cadastro público não cria vendedores; a role deve ser atribuída por um operador autorizado.
