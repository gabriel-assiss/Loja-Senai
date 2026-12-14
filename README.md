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

### Criação da conta inicial de administrador

No início da aplicação, `AdminInitializer` pode criar automaticamente uma conta com papel `VENDEDOR` (papel administrativo disponível no modelo atual). Configure as duas variáveis de ambiente antes de iniciar:

```powershell
$env:APP_ADMIN_EMAIL = "admin@loja.com"
$env:APP_ADMIN_PASSWORD = "uma-senha-forte-e-secreta"
```

No Linux/macOS:

```bash
export APP_ADMIN_EMAIL="admin@loja.com"
export APP_ADMIN_PASSWORD="uma-senha-forte-e-secreta"
```

As variáveis são opcionais em conjunto: se ambas estiverem ausentes, nenhuma conta inicial será criada; se apenas uma estiver configurada, a aplicação falha ao iniciar para evitar uma configuração incompleta. Se já existir usuário com esse e-mail, o inicializador não altera a conta nem a senha. A senha nova é armazenada com BCrypt. Mantenha as credenciais fora do código e do controle de versão.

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

## Configuração detalhada

### Banco de dados

O perfil padrão usa MySQL em `localhost:3306`, banco `lojinha` e usuário `root`. Esses valores estão em `src/main/resources/application.properties`. A senha é lida da variável `SENHA_SQL`; portanto, não é necessário gravar credenciais no arquivo de configuração.

O Hibernate está configurado com `spring.jpa.hibernate.ddl-auto=update`: ao iniciar, ele cria ou ajusta as tabelas conforme as entidades. Essa opção facilita o desenvolvimento, mas não substitui migrações versionadas para ambientes de produção. Faça backup dos dados antes de alterações de esquema.

Além da senha do banco, configure `JWT_SECRET` com pelo menos 32 bytes. O token é assinado com essa chave e sua validade padrão é de 86.400.000 ms (24 horas). Perder ou trocar a chave invalida os tokens já emitidos. Em produção, guarde ambos os segredos em um gerenciador de segredos e não em arquivos versionados.

Para iniciar o MySQL em outra máquina ou porta, altere `spring.datasource.url` no arquivo de propriedades ou forneça uma configuração externa do Spring. O formato usado é `jdbc:mysql://HOST:PORTA/BANCO`.

### Perfis de execução e testes

A aplicação normal usa MySQL. Os testes automatizados usam H2 em memória, configurado em `src/test/resources/application.properties` e `src/main/resources/application-test.properties`, então não precisam do banco MySQL.

Comandos úteis (PowerShell):

```powershell
# Iniciar a API
$env:SENHA_SQL = "sua-senha-do-mysql"
$env:JWT_SECRET = "uma-chave-secreta-com-pelo-menos-32-caracteres"
.\mvnw.cmd spring-boot:run

# Executar a suíte de testes
.\mvnw.cmd test

# Gerar o JAR
.\mvnw.cmd clean package
```

No Linux/macOS, use `export` para definir as variáveis e `./mvnw` no lugar de `mvnw.cmd`.

## Organização do código

O código principal fica em `src/main/java/encomenda/projeto` e segue estas responsabilidades:

| Pacote | Responsabilidade |
|---|---|
| `controller` | Recebe as requisições HTTP, valida os corpos e encaminha para os serviços. |
| `service` | Aplica regras de negócio, verifica permissões sobre os dados e coordena persistência. |
| `repository` | Acessa o banco com Spring Data JPA. |
| `entity` | Representa as tabelas e os estados possíveis do domínio. |
| `dto` | Define os campos aceitos nas requisições e expostos nas respostas. |
| `security` | Configura autenticação stateless, filtro JWT, assinatura e CORS. |
| `exception` | Converte erros de validação e negócio em respostas HTTP. |

As senhas são armazenadas com BCrypt. O cadastro público fixa o papel `CLIENTE`, mesmo se o JSON incluir um campo `role`. O filtro JWT autentica as rotas protegidas pelo cabeçalho `Authorization`.

## Validações e regras dos dados

- Campos de texto obrigatórios (`nome`, `descricao`, `email` e `senha`) não podem ser vazios ou conter apenas espaços. O e-mail também precisa ter formato válido.
- A senha não possui, atualmente, regra mínima de tamanho além de não estar vazia.
- `statusProduto` aceita `ATIVO` ou `INATIVO`; `idCategoria` precisa apontar para uma categoria existente.
- Cada item de encomenda contém um `idProduto` obrigatório. A lista `itensEncomenda` deve ter pelo menos um elemento.
- A descrição da encomenda não define preço ou quantidade. Cada ocorrência de um produto na lista cria um item, e a resposta inclui o nome do produto registrado no momento do pedido.
- Categorias não podem ser apagadas enquanto houver produtos associados. Produtos não podem ser apagados quando já aparecem em encomendas.
- Ao marcar a encomenda como `PRONTA_PARA_BUSCAR`, `dataEntrega` recebe a hora atual. Repetir essa atualização define novamente a data.

## Fluxo de chamadas com cURL

Os exemplos abaixo assumem que a API está rodando localmente. Primeiro, cadastre um cliente e guarde o token retornado:

```bash
curl -X POST http://localhost:8080/auth/cadastro \
  -H 'Content-Type: application/json' \
  -d '{"nome":"Ana Silva","email":"ana@example.com","senha":"minha-senha"}'
```

Para as rotas protegidas, copie o valor de `token` e envie-o como `Bearer`. Criar categorias e produtos requer uma conta com papel `VENDEDOR`, promovida por um operador autorizado no banco, conforme a seção de autenticação.

```bash
curl http://localhost:8080/categorias \
  -H 'Authorization: Bearer SEU_TOKEN_JWT'

curl -X POST http://localhost:8080/encomendas \
  -H 'Authorization: Bearer SEU_TOKEN_JWT' \
  -H 'Content-Type: application/json' \
  -d '{"descricao":"Pedido para retirada","itensEncomenda":[{"idProduto":10},{"idProduto":11}]}'

curl http://localhost:8080/encomendas/25 \
  -H 'Authorization: Bearer SEU_TOKEN_JWT'
```

Para alterar o status, use o token de vendedor. O parâmetro `status` deve corresponder exatamente a um dos valores do enum:

```bash
curl -X PATCH 'http://localhost:8080/encomendas/25/status?status=PRONTA_PARA_BUSCAR' \
  -H 'Authorization: Bearer TOKEN_DE_VENDEDOR'
```

No PowerShell, `curl` pode ser um alias do cmdlet `Invoke-WebRequest`. Para usar os exemplos acima sem adaptação, execute `curl.exe` explicitamente.

## Respostas HTTP

Além dos erros descritos na tabela anterior, considere estes comportamentos:

- Respostas de criação, consulta e atualização usam o DTO correspondente. Atualmente, os métodos de criação retornam `200 OK`, não `201 Created`.
- Exclusões bem-sucedidas retornam `200 OK` sem corpo.
- Erros gerados pelo tratamento global incluem `mensagem` e `data`. A data é local no formato ISO e não contém fuso horário.
- Erros de autorização por papel podem ser gerados pelo Spring Security; rotas que verificam o dono do recurso retornam `403` com a mensagem de negócio.
- Um token expirado ou malformado deve ser substituído por um novo token obtido no login.

## Estrutura de diretórios

```text
src/
├── main/
│   ├── java/encomenda/projeto/
│   │   ├── controller/  # Endpoints REST
│   │   ├── dto/         # Contratos JSON
│   │   ├── entity/      # Entidades e enums
│   │   ├── exception/   # Tratamento uniforme de erros
│   │   ├── repository/  # Repositórios JPA
│   │   ├── security/    # JWT, filtros e configuração de segurança
│   │   └── service/     # Regras de negócio
│   └── resources/       # Configuração do perfil principal
└── test/
    ├── java/            # Testes de serviço e integração
    └── resources/       # Configuração H2 para testes
```
