# Spring Boot eCommerce API

Java Spring Boot eCommerce 강의를 따라 직접 작성하며 학습한 REST API 프로젝트입니다.

## Features

- Category CRUD
- Product CRUD, pagination, sorting, and keyword search
- Spring Data JPA with H2
- Validation and global exception handling
- Spring Security and JWT authentication
- Product image upload

## Tech Stack

- Java 21
- Spring Boot 3.5.4
- Spring Web
- Spring Data JPA
- Spring Security
- H2 Database
- Maven

## Run

Set a sufficiently long Base64-encoded JWT secret before starting the application.

```powershell
$env:JWT_SECRET="your-base64-encoded-secret"
.\mvnw.cmd spring-boot:run
```

The H2 database is stored in memory and is reset whenever the application restarts.

## Test

```powershell
$env:JWT_SECRET="your-base64-encoded-secret"
.\mvnw.cmd test
```

## Project Background

This is a course-based learning project. I implemented and tested the backend code while studying Spring Boot, JPA, REST API design, exception handling, and JWT authentication.
