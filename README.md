# Sistema de Préstamos de Biblioteca (microservicios)

| Carpeta | Puerto | Base de datos | Tablas | Responsable |
|---|---|---|---|---|
| api-gateway | 8080 | - | - | A |
| usuarios-service | 8081 | usuarios_db | usuarios, lectores (A) | A |
| catalogo-service | 8082 | catalogo_db | libros (B), categorias, ejemplares (D) | B |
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

## Parte B

- Web: http://localhost:8080 (admin@biblioteca.local / Admin12345)
- CRUD: `/api/libros`, `/api/categorias`, `/api/libros/{id}/ejemplares`, `/api/prestamos`
- Devolución: `PUT /api/prestamos/{id}/devolucion`
- `libros.categoria_id` y `ejemplares.libro_id` son llaves foráneas. `prestamos.lector_id` y `libro_id`
  se validan por REST porque cada servicio tiene su base de datos.
