## First — API Spring Boot (Users & Tasks)

Aplicação Spring Boot simples com CRUD básico de usuários e tarefas, autenticação Basic para endpoints de tarefas, validações de domínio e persistência via JPA/Hibernate usando banco H2 em memória.

### Stack
- **Java 17+**, **Spring Boot**, **Spring Web**, **Spring Data JPA**
- **H2** (banco em memória)
- **Lombok**
- **BCrypt** para hash de senhas

### Como rodar
1. Pré-requisitos: Java 17+ e Maven instalados.
2. Clonar o repositório e acessar a pasta do projeto.
3. Executar:

```bash
mvn spring-boot:run
```

Aplicação inicia (por padrão) em `http://localhost:8080`.

Para gerar o JAR e executar:

```bash
mvn clean package
java -jar target/first-0.0.1-SNAPSHOT.jar
```

### Configuração
Arquivo: `src/main/resources/application.properties`

- Banco H2 em memória (URL padrão configurada).
- Usuário/senha do datasource: `admin/admin` (para H2).
- Dialeto Hibernate configurado para H2.

Observação: Há uma configuração para o console H2. Caso precise acessá-lo, o caminho padrão costuma ser `/h2-console` (verifique a propriedade `spring.h2.console.enabled=true`).

### Endpoints

- GET `/`  
  Retorna uma mensagem simples de status da aplicação.

#### Users
Base path: `/users`

- POST `/users/`  
  Cria usuário. Faz validação de existência por `username` e armazena a senha com hash BCrypt (custo 12).
  - Body (JSON):
    ```json
    {
      "username": "alice",
      "name": "Alice",
      "password": "minha_senha"
    }
    ```
  - Responses:
    - 201 Created: retorna o usuário criado (com `id`, `username`, `name`, `createdAt`).
    - 400 Bad Request: se `username` já existir.

- GET `/users/`  
  Placeholder que retorna uma string informativa.

Exemplo curl (criar usuário):
```bash
curl -X POST http://localhost:8080/users/ \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","name":"Alice","password":"minha_senha"}'
```

#### Tasks
Base path: `/tasks`

Requer autenticação **Basic** em todos os endpoints (ver filtro `FilterTaskAuth`). O usuário é resolvido a partir do header `Authorization: Basic <base64(username:password)>`. A senha é verificada com BCrypt contra o hash armazenado.

Campos do modelo `TaskModel`:
- `id` (UUID, gerado)
- `title` (String, máx. 50 chars — validação em setter)
- `description` (String)
- `startAt` (LocalDateTime)
- `endAt` (LocalDateTime)
- `priority` (String)
- `idUser` (UUID do dono; preenchido automaticamente pelo filtro)
- `createdAt` (LocalDateTime, timestamp de criação)

Regras/validações principais:
- `startAt` e `endAt` devem ser maiores que a data/hora atual no momento da criação.
- `startAt` deve ser anterior a `endAt`.
- `title` não pode exceder 50 caracteres (lança exceção).
- Atualização permite alteração parcial: somente campos não-nulos do body são copiados para a entidade existente.
- Somente o dono (usuario autenticado) pode atualizar sua própria tarefa.

- POST `/tasks/`  
  Cria tarefa para o usuário autenticado.
  - Body (JSON exemplo):
    ```json
    {
      "title": "Estudar Spring",
      "description": "Revisar controllers e filtros",
      "startAt": "2025-01-01T10:00:00",
      "endAt": "2025-01-01T12:00:00",
      "priority": "HIGH"
    }
    ```
  - Responses:
    - 200 OK: tarefa criada.
    - 400 Bad Request: datas inválidas, título > 50, JSON inválido etc.
    - 401 Unauthorized: credenciais ausentes/incorretas.

- GET `/tasks/`  
  Lista as tarefas do usuário autenticado.
  - Responses:
    - 200 OK: lista de tarefas do dono.
    - 401 Unauthorized: credenciais ausentes/incorretas.

- PUT `/tasks/{id}`  
  Atualiza parcialmente uma tarefa (apenas campos não-nulos são aplicados). Exige que a tarefa pertença ao usuário autenticado.
  - Path params: `id` (UUID da tarefa).
  - Responses:
    - 200 OK: tarefa atualizada.
    - 400 Bad Request: tarefa não encontrada ou tarefa não pertence ao usuário.
    - 401 Unauthorized: credenciais ausentes/incorretas.

Exemplos curl com Basic Auth:

```bash
# Montando header Authorization (username:password) => alice:minha_senha
# Em bash: echo -n 'alice:minha_senha' | base64
# Supondo que o base64 seja YWxpY2U6bWluaGFac2VuaGE= (exemplo)

curl -X POST http://localhost:8080/tasks/ \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic YWxpY2U6bWluaGFac2VuaGE=" \
  -d '{"title":"Estudar Spring","description":"Revisar controllers","startAt":"2025-01-01T10:00:00","endAt":"2025-01-01T12:00:00","priority":"HIGH"}'

curl -X GET http://localhost:8080/tasks/ \
  -H "Authorization: Basic YWxpY2U6bWluaGFac2VuaGE="

curl -X PUT http://localhost:8080/tasks/{id-da-tarefa} \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic YWxpY2U6bWluaGFac2VuaGE=" \
  -d '{"priority":"LOW"}'
```

### Tratamento de erros
- Requests com JSON malformatado retornam `400 Bad Request` com a mensagem específica da exceção de parsing.
- Para endpoints de tarefas, ausência de header `Authorization` ou credenciais inválidas retornam `401 Unauthorized`.

### Observações de segurança
- Senhas são armazenadas com hash BCrypt. Nunca envie/guarde senhas em texto puro.
- Para produção, evite expor o console H2 e substitua o banco em memória por um banco persistente.
- Troque o esquema de autenticação básica por algo mais robusto (JWT/OAuth2) se necessário.

### Estrutura principal do código
- `HomeController`: endpoint raiz `/`
- `UserController`: criação e listagem de usuários `/users`
- `TaskController`: criação, listagem e atualização de tarefas `/tasks`
- `FilterTaskAuth`: autenticação Basic nos endpoints `/tasks/**`
- `ExceptionHandlerController`: lida com `HttpMessageNotReadableException` retornando 400

### Desenvolvimento
Recompilar e rodar testes:
```bash
mvn -q -DskipTests=false test
```

Rodar formatadores/linters (se configurados no seu IDE/CI) e ajustar o código conforme necessário.


