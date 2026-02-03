# Voting System

System zarządzania głosowaniem w wyborach - REST API w Spring Boot.

## Tech Stack

Java 21, Spring Boot 3.2.2, Spring Data JPA, PostgreSQL/H2, Liquibase, MapStruct, Lombok, Maven, Docker Compose

## Quick Start

```bash
# Lokalne (H2)
mvn spring-boot:run

# Docker (PostgreSQL)
docker-compose up

# Testy
mvn test
```

**Aplikacja:** http://localhost:8080  
**Swagger UI:** http://localhost:8080/swagger-ui.html  
**H2 Console:** http://localhost:8080/h2-console (JDBC: `jdbc:h2:mem:voting_db`, user: `sa`)

## Dokumentacja API

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs
- **Przykłady requestów:** `api-examples.http` (40+ przykładów dla IntelliJ/VS Code)

## Docker

### Uruchomienie
```bash
docker-compose up
```

## Profile

- **default** - H2 in-memory (szybki start, bez Docker)
- **docker** - PostgreSQL w Docker Compose
- **test** - H2 dla testów jednostkowych

---

Projekt wykonany jako zadanie rekrutacyjne.
