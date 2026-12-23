# Plataforma de Estudos

API Spring Boot para organizar matérias e anotações, gerar e corrigir perguntas com Ollama e conversar com um tutor de estudos.

## Pré-requisitos

- JDK 25 ou compatível com a versão Java configurada no `pom.xml`.
- PostgreSQL em `localhost:5432`.
- Ollama instalado e em execução.
- Maven Wrapper do projeto (com Java disponível no PATH).

## Banco de dados

No PostgreSQL, crie o banco `plataforma_estudos` com um usuário que possa criar e alterar tabelas nesse banco. Pelo pgAdmin, conectado ao banco `postgres`, você pode executar

```sql
CREATE DATABASE plataforma_estudos;
```

Em desenvolvimento, `spring.jpa.hibernate.ddl-auto=update` atualiza o esquema automaticamente. O SQL é exibido no console.

## Ollama

Baixe um modelo e confirme que ele está disponível. O exemplo usa `gemma3:4b`.

```powershell
ollama pull gemma3:4b
ollama list
```

Se o serviço não estiver em execução, abra o Ollama ou execute `ollama serve` em outro terminal. O endereço padrão é `http://localhost:11434`.

## Variáveis de ambiente no Windows

No PowerShell, configure as variáveis na mesma sessão em que iniciará a API. Substitua o usuário e a senha pelos dados do PostgreSQL local.

```powershell
$env:DB_USERNAME = "seu_usuario_postgres"
$env:DB_PASSWORD = "sua_senha_postgres"
$env:OLLAMA_BASE_URL = "http://localhost:11434"
$env:OLLAMA_MODEL = "gemma3:4b"
$env:JWT_EXPIRATION = "3600000"
```

`JWT_EXPIRATION` está em milissegundos no `TokenProvider`; `3600000` corresponde a uma hora.

Para gerar uma chave JWT aleatória, execute o trecho abaixo uma vez na sessão. Guarde a chave em um local seguro se precisar manter os tokens válidos após reiniciar. O `TokenProvider` usa os bytes do texto da chave.

```powershell
$jwtBytes = New-Object byte[] 32
$jwtRng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try { $jwtRng.GetBytes($jwtBytes) } finally { $jwtRng.Dispose() }
$env:JWT_SECRET = [Convert]::ToBase64String($jwtBytes)
```

Se executar pelo IntelliJ, configure as mesmas variáveis em **Run > Edit Configurations > Environment variables**. Não publique senhas ou a chave JWT no Git.

## Executar

Na raiz do projeto, com o PostgreSQL e o Ollama ativos

```powershell
.\mvnw.cmd spring-boot:run
```

A API fica disponível em `http://localhost:8080`. O login é feito com `POST /auth/login`. Envie o token retornado como Bearer Token nas rotas protegidas.

## CORS

A configuração de segurança permite a origem `http://localhost:5173` para o frontend local. Ajuste a origem em `SecurityConfig` se usar outra porta.

## Integração com o frontend

Use `http://localhost:8080` como URL base da API durante o desenvolvimento. Envie e receba JSON usando `Content-Type: application/json`.

### Autenticação

O cadastro e o login são públicos. Após autenticar, envie o token JWT em todas as outras rotas:

```http
Authorization: Bearer <token>
```

Cadastro (`POST /usuarios`):

```json
{
  "nome": "João da Silva",
  "email": "joao@example.com",
  "senha": "senha-segura"
}
```

Login (`POST /auth/login`):

```json
{
  "email": "joao@example.com",
  "senha": "senha-segura"
}
```

A resposta do login contém o token:

```json
{
  "token": "<jwt>"
}
```

O backend não fornece endpoint de logout; para sair, descarte o token no frontend.

### Rotas disponíveis

Todas as rotas abaixo exigem JWT, exceto `POST /usuarios` e `POST /auth/login`. As operações de criação, edição e remoção de categorias exigem também o perfil `ADMIN`.

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/usuarios` | Cadastrar usuário |
| `POST` | `/auth/login` | Autenticar e obter token |
| `GET` | `/categorias` | Listar categorias |
| `POST` | `/categorias` | Criar categoria (`ADMIN`) |
| `PUT` | `/categorias/{categoriaId}` | Atualizar categoria (`ADMIN`) |
| `DELETE` | `/categorias/{categoriaId}` | Remover categoria (`ADMIN`) |
| `POST` | `/materias` | Criar matéria |
| `GET` | `/materias` | Listar matérias do usuário |
| `GET` | `/materias/categoria/{categoriaId}` | Listar matérias por categoria |
| `GET` | `/materias/{materiaId}/desempenho` | Consultar desempenho |
| `PATCH` | `/materias/{materiaId}/nome` | Renomear matéria |
| `PATCH` | `/materias/{materiaId}/categoria` | Alterar categoria da matéria |
| `DELETE` | `/materias/{materiaId}` | Remover matéria |
| `POST` | `/anotacoes` | Criar anotação |
| `GET` | `/anotacoes/materia/{materiaId}` | Listar anotações da matéria |
| `PUT` | `/anotacoes/{anotacaoId}` | Atualizar anotação |
| `DELETE` | `/anotacoes/{anotacaoId}` | Remover anotação |
| `POST` | `/perguntas` | Criar pergunta manualmente |
| `POST` | `/perguntas/gerar` | Gerar perguntas a partir de uma anotação |
| `GET` | `/perguntas/materias/{materiaId}` | Listar perguntas da matéria |
| `PUT` | `/perguntas/{perguntaId}` | Atualizar pergunta |
| `DELETE` | `/perguntas/{perguntaId}` | Remover pergunta |
| `POST` | `/respostas` | Responder e corrigir uma pergunta |
| `POST` | `/conversas` | Criar conversa com o tutor |
| `GET` | `/conversas` | Listar conversas do usuário |
| `PATCH` | `/conversas/{conversaId}/titulo` | Renomear conversa |
| `DELETE` | `/conversas/{conversaId}` | Remover conversa |
| `POST` | `/conversas/{conversaId}/mensagens` | Enviar mensagem ao tutor |
| `GET` | `/conversas/{conversaId}/mensagens` | Consultar histórico da conversa |

### Exemplos de operações

Criar matéria:

```json
{
  "nome": "Biologia",
  "categoriaId": 1
}
```

Criar anotação:

```json
{
  "titulo": "Citologia",
  "conteudo": "Anotações sobre a estrutura das células.",
  "materiaId": 1
}
```

Gerar perguntas a partir de uma anotação. `nivel` aceita `FACIL`, `MEDIO` ou `DIFICIL`; `tipo` aceita `ABERTA` ou `MULTIPLA_ESCOLHA`; `quantidade` deve ser positiva e no máximo 10.

```json
{
  "anotacaoId": 1,
  "nivel": "MEDIO",
  "tipo": "ABERTA",
  "quantidade": 5
}
```

Enviar uma resposta:

```json
{
  "perguntaId": 1,
  "conteudo": "A resposta do estudante."
}
```

Enviar mensagem ao tutor:

```json
{
  "conteudo": "Pode explicar este conceito de outro jeito?"
}
```

### Respostas e erros

Operações de criação normalmente retornam `201 Created`; consultas e atualizações retornam `200 OK`; remoções retornam `204 No Content`. Os erros de validação, conflitos e recursos não encontrados podem retornar um JSON com este formato:

```json
{
  "dataHorarioErro": "2026-12-22T20:00:00",
  "status": 400,
  "erro": "Bad request",
  "mensagem": "nome : O nome é obrigatório.",
  "path": "/materias"
}
```

As respostas dependentes de IA (`/perguntas/gerar`, `/respostas` e mensagens ao tutor) precisam que o Ollama esteja acessível e o modelo configurado.

## Testes

Para executar os testes disponíveis, com as variáveis e os serviços necessários configurados

```powershell
.\mvnw.cmd test
```
