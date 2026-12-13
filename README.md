# Sistema de Préstamos de Biblioteca (microservicios)

| Carpeta | Puerto | Base de datos | Tablas | Responsable |
|---|---|---|---|---|
| api-gateway | 8080 | - | - | A |
| usuarios-service | 8081 | usuarios_db | usuarios, lectores (A) | A |
| catalogo-service | 8082 | catalogo_db | libros (B), categorias (D) | B |
| prestamos-service | 8083 | prestamos_db | prestamos (C) | B |
| frontend | 8084 | - | - | B |

Java 21, Spring Boot 4.1.2, Spring Cloud 2025.1.2, PostgreSQL 17.

## Levantar

    docker compose up --build

## Probar (parte A)

    # Login del administrador (credenciales solo de desarrollo)
    curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
      -d '{"email":"admin@biblioteca.local","password":"Admin12345"}'

    # Registrar un lector
    curl -X POST http://localhost:8080/api/auth/registro -H "Content-Type: application/json" \
      -d '{"nombre":"Ana","documento":"123","email":"ana@uni.edu","password":"Secreta123","tipo":"ESTUDIANTE"}'

    # Listar lectores (con el token del admin)
    curl http://localhost:8080/api/lectores -H "Authorization: Bearer TOKEN"

Para cambiar claves, copiar `.env.example` como `.env`.

## Contrato para el Integrante B

- Usar las mismas versiones y un `Dockerfile` igual al de `usuarios-service`.
- Puertos de la tabla y variables `DB_URL`, `DB_USER`, `DB_PASSWORD`.
- Rutas: `/api/libros`, `/api/categorias`, `/api/prestamos`. Las vistas van en cualquier otra ruta.
- El gateway exige `Authorization: Bearer <token>` en toda `/api/**` excepto `/api/auth/**`.
- El frontend hace login en `/api/auth/login`, guarda el token en sesión y lo envía en cada llamada a `GATEWAY_URL`.
- `prestamos` guarda `lectorId` y `libroId` sin llave foránea real (están en otras bases de datos).
  Valida que existan llamando a `GET /api/lectores/{id}` y `GET /api/libros/{id}`, reenviando el token.
  Ojo: consultar lectores requiere rol ADMIN o BIBLIOTECARIO.
- Dentro de `catalogo_db`, `libros.categoria_id` sí es llave foránea.
- Requisito del profesor: capas DTO + Service + Repository (ver `usuarios-service`) y datos iniciales en `data.sql`.
- CRUD completo en al menos 3 de las 4 entidades (lectores ya está).
