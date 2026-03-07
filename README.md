# 🏛️ ForumHub - API REST com Spring Boot

Projeto de fórum com API REST completa, utilizando Java 17+ e Spring Boot 3, com autenticação via JWT e persistência no MySQL.

A aplicação usa:
* Spring Boot 3
* Spring Security + JWT (Auth0)
* Spring Data JPA + Hibernate
* MySQL 8 + Flyway
* Lombok

## 🚀 Como funciona

A API permite gerenciar tópicos de um fórum com autenticação obrigatória:
```
POST   /login         → autenticar e receber token JWT
POST   /topicos       → criar novo tópico
GET    /topicos       → listar todos os tópicos
GET    /topicos/{id}  → detalhar um tópico específico
PUT    /topicos/{id}  → atualizar um tópico
DELETE /topicos/{id}  → excluir um tópico
```

## 🛠 Tecnologias utilizadas

* Java 17+
* Spring Boot 3.2.0
* Spring Security com autenticação stateless
* JWT (Auth0 java-jwt 4.4.0)
* Spring Data JPA + Hibernate
* MySQL 8
* Flyway Migration
* Lombok
* Maven

## 📦 Principais dependências do pom.xml
```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
  <groupId>com.auth0</groupId>
  <artifactId>java-jwt</artifactId>
  <version>4.4.0</version>
</dependency>
<dependency>
  <groupId>org.flywaydb</groupId>
  <artifactId>flyway-core</artifactId>
</dependency>
```

## ▶️ Como executar

Configure o banco no `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/forumhub
spring.datasource.username=root
spring.datasource.password=SUA_SENHA
```

Execute pelo Maven:
```
mvn spring-boot:run
```

Ou execute a classe principal:
```
ForumhubApplication.java
```

## 🔐 Autenticação

Faça login para receber o token JWT:
```
POST http://localhost:8080/login
{
  "email": "aluno@alura.com.br",
  "senha": "123456"
}
```

Use o token nas próximas requisições:
```
Authorization: Bearer SEU_TOKEN
```

## 📂 Estrutura do projeto
```
src/
 └── main/
      └── java/
           └── com/alura/forumhub/
                ├── ForumhubApplication.java
                ├── controller/
                │    ├── AutenticacaoController.java
                │    └── TopicoController.java
                ├── dto/
                ├── entity/
                ├── repository/
                ├── service/
                └── infra/security/
```

## 🗄️ Diagrama do Banco de Dados
```
usuarios
  - id, nome, email, senha

topicos
  - id, titulo, mensagem, data_criacao
  - status, autor_id (FK), curso
```

## 📌 Objetivo do projeto

Projeto feito para prática de:
* API REST com Spring Boot
* Autenticação e autorização com JWT
* Persistência com JPA e MySQL
* Migrations com Flyway
* Boas práticas REST (CRUD completo)

## ✍ Autor
Kelwin Zambarda
