# ForumHub

API REST de fórum desenvolvida por Kelwin Zambarda para o desafio ONE / Alura. Cada usuário pode ler os tópicos do fórum, criar os seus e gerenciar as próprias publicações.

O projeto usa Java 17, Spring Boot 4.1, Spring Security, JWT, BCrypt, Spring Data JPA, Flyway e MySQL 8.4. O Swagger UI permite experimentar a API pelo navegador.

## Início rápido com Docker

No Windows, abra o Docker Desktop com contêineres Linux. Extraia o projeto, abra o PowerShell na pasta que contém `pom.xml` e execute o inicializador.

```powershell
.\iniciar.cmd
```

No Linux ou macOS, com Docker Compose e OpenSSL disponíveis, use `sh iniciar.sh`.

O inicializador gera as três chaves locais em `.env` uma única vez e chama `docker compose up --build`. Na primeira vez, o Docker precisa de internet para baixar as imagens e dependências. O banco fica em um volume local, separado do MySQL instalado na máquina.

1. Aguarde a mensagem `Started ForumhubApplication`.
2. Abra [Swagger UI](http://localhost:8080/swagger-ui/index.html).
3. Em **POST /usuarios**, clique em **Try it out**, preencha nome, e-mail e senha e clique em **Execute**. Aguarde o código 201.
4. Em **POST /login**, envie o mesmo e-mail e senha. Copie apenas o valor do campo `token`.
5. Clique em **Authorize**, cole o token sem aspas e sem o prefixo `Bearer`, confirme e feche a janela.
6. Em **POST /topicos**, crie um tópico. Use **GET /topicos** para encontrá-lo.

Para encerrar, pressione Ctrl+C. O comando `docker compose down` remove os contêineres e mantém o volume. Preserve o arquivo `.env` enquanto usar esse volume. Trocar o arquivo sozinho não muda a senha de um MySQL já inicializado.

Se a porta 8080 estiver ocupada, adicione `PORT=8081` ao `.env`, inicie novamente e use a nova porta no endereço do Swagger.

## Exemplos de requisição

### 1. Cadastrar um usuário

`POST /usuarios` retorna apenas o identificador. Use uma senha exclusiva de pelo menos 8 caracteres e no máximo 72 bytes em UTF-8.

```json
{
  "nome": "Ana",
  "email": "ana@example.org",
  "senha": "SubstituaPorUmaSenhaPessoal"
}
```

### 2. Entrar

`POST /login` retorna um token válido por duas horas. Para clientes HTTP, envie o cabeçalho `Authorization: Bearer SEU_TOKEN` nas rotas de tópicos.

```json
{
  "email": "ana@example.org",
  "senha": "SubstituaPorUmaSenhaPessoal"
}
```

### 3. Criar um tópico

`POST /topicos` identifica o autor pelo token. Remova o antigo campo `emailAutor` dos clientes. O título aceita até 200 caracteres, a mensagem até 16.000 e o curso até 100.

```json
{
  "titulo": "Como testar um serviço em Java?",
  "mensagem": "Quando devo usar o Mockito?",
  "curso": "Spring Boot"
}
```

### 4. Atualizar um tópico

Em `PUT /topicos/{id}`, envie apenas os campos que deseja alterar. O status aceita `ABERTO`, `RESPONDIDO`, `NAO_RESPONDIDO` ou `FECHADO`.

```json
{
  "status": "FECHADO"
}
```

## Rotas

| Método e caminho | Acesso | Sucesso |
| --- | --- | --- |
| POST /usuarios | Público | 201 |
| POST /login | Público | 200 |
| POST /topicos | Autenticado | 201 com Location |
| GET /topicos | Autenticado | 200 |
| GET /topicos/{id} | Autenticado | 200 |
| PUT /topicos/{id} | Autor | 200 |
| DELETE /topicos/{id} | Autor | 204 |

A listagem usa páginas a partir de zero, com 10 itens por padrão e limite de 100. Exemplo de consulta `GET /topicos?page=0&size=10&sort=dataCriacao,desc`. A ordenação aceita `id`, `titulo`, `curso`, `status` e `dataCriacao`.

| Código | Significado |
| --- | --- |
| 400 | JSON, parâmetro ou campo inválido |
| 401 | Credenciais inválidas ou token ausente, inválido ou vencido |
| 403 | O tópico pertence a outro usuário |
| 404 | Tópico inexistente |
| 409 | E-mail repetido ou mesmo par de título e mensagem |

## Executar pelo IntelliJ sem Docker

Instale o JDK 17 ou 21 e o MySQL 8.4. Crie um banco local chamado `forumhub` com um usuário próprio que possa executar migrations nesse banco. Abra o `pom.xml` no IntelliJ como projeto Maven e selecione o JDK em **File > Project Structure > Project SDK**.

Defina estas variáveis na configuração de execução do IntelliJ ou no arquivo `.env` na raiz. O Maven Wrapper já vem no projeto.

| Variável | Valor local |
| --- | --- |
| DB_URL | `jdbc:mysql://localhost:3306/forumhub` |
| DB_USER | Usuário do banco, por padrão `forumhub` |
| DB_PASSWORD | Senha local do banco |
| JWT_SECRET | Segredo aleatório de pelo menos 32 bytes |
| PORT | Opcional, por padrão 8080 |
| MYSQL_ROOT_PASSWORD | Usada somente pelo contêiner do MySQL |

No PowerShell, gere um valor aleatório para `JWT_SECRET` e copie a saída para o seu arquivo local.

```powershell
$bytes = New-Object byte[] 32
$gerador = [Security.Cryptography.RandomNumberGenerator]::Create()
$gerador.GetBytes($bytes)
$gerador.Dispose()
[Convert]::ToBase64String($bytes)
```

Execute a classe `ForumhubApplication` ou rode `.\mvnw.cmd spring-boot:run` no Windows. No Linux e macOS, use `./mvnw spring-boot:run`.

## Atualizar uma instalação antiga

Faça backup e teste uma cópia do banco antes de aplicar migrations em dados existentes. Mantenha V1 e V2 intactas para preservar o histórico do Flyway. A V3 desativa a conta de demonstração que ainda usa a senha pública, preservando os tópicos. Crie uma conta própria pelo cadastro. Os tokens antigos precisam ser substituídos por um novo login.

A V4 cria uma chave única com o título e a mensagem completos, ignorando maiúsculas e minúsculas e espaços externos. Para conferir duplicatas antes de iniciar em uma base antiga, execute a consulta abaixo. Se aparecerem linhas, revise esses registros antes da atualização. A migration preserva os dados e a criação do índice falha se houver duplicatas.

```sql
SELECT GROUP_CONCAT(id ORDER BY id) AS ids, COUNT(*) AS quantidade
FROM topicos
GROUP BY SHA2(CONCAT(HEX(LOWER(TRIM(titulo))), ':', LOWER(TRIM(mensagem))), 256)
HAVING COUNT(*) > 1;
```

Substitua a senha do MySQL e o segredo JWT que já tenham sido publicados no repositório. Não versione o arquivo `.env`. A configuração do Compose foi feita para uso local. Antes de disponibilizar a API na internet, configure HTTPS, revise o cadastro público e os limites de requisições e restrinja a documentação conforme necessário.

## Executar os testes

- `.\mvnw.cmd clean verify` compila, executa os testes unitários e gera o JAR em `target`. Os testes HTTP ficam desabilitados quando a porta do banco de testes não foi informada.
- Para testar as rotas, prepare um banco **isolado** chamado `forumhub_test` no MySQL local, com usuário `forumhub`. Os testes criam registros e aplicam migrations apenas nessa base. Defina as variáveis abaixo no PowerShell e execute a verificação.

```powershell
$env:FORUMHUB_TEST_MYSQL_PORT = "3306"
$env:FORUMHUB_TEST_MYSQL_PASSWORD = Read-Host "Senha do banco de teste"
.\mvnw.cmd clean verify
```

O fluxo em `.github/workflows/ci.yml` prepara um MySQL separado para o GitHub Actions e executa a suíte completa em pushes e pull requests. A cobertura inclui autenticação, expiração, autorização, CRUD, paginação, validações, duplicatas simultâneas e documentação OpenAPI.
