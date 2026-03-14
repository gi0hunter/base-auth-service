# base-auth-service

Esqueleto funcional de um serviço base de autenticação/autorização com Spring Boot.

## Stack
- Java 21
- Spring Boot 3.5.11
- Spring Security
- Spring Data JPA
- Flyway
- PostgreSQL
- Redis
- JJWT

## Endpoints
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `GET /api/v1/auth/me`
- `GET /actuator/health`

## Usuário seed
Ao subir a aplicação, ela cria:
- email: `admin@local.test`
- senha: `Admin@123`

## Subir infra local com Docker
```yaml
services:
  postgres:
    image: postgres:16
    environment:
      POSTGRES_DB: base_auth
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"

  redis:
    image: redis:7
    ports:
      - "6379:6379"
```

## Rodar
```bash
./mvnw spring-boot:run
```

## Testar login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"admin@local.test","password":"Admin@123"}'
```
