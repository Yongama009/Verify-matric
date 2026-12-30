# Verify-matric

Spring Boot service for secure South African matric certificate verification and owner downloads.

## Run

```bash
mvn spring-boot:run
```

The default profile uses H2. Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`,
`ID_ENCRYPTION_KEY`, and `JWT_SECRET` for Azure SQL and production use.

## API

- `POST /api/auth/register`
- `POST /api/auth/otp`
- `POST /api/auth/login`
- `POST /api/certificates/matric-records`
- `POST /api/certificates/upload`
- `GET /api/certificates/{certificateId}/download`
- `GET /api/verify/certificate/{sha256}`