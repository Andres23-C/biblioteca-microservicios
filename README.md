# Sistema de Préstamos de Biblioteca

Aplicación web basada en **microservicios** con Spring Boot, PostgreSQL y Docker para gestionar el catálogo, los lectores y los préstamos de una biblioteca.

Proyecto final de **Desarrollo de Software III** · Universidad del Valle, Sede Tuluá.
Autores: Marlon Andrés Romero y Nicol Vanessa Peña Jiménez.

## Qué permite hacer

- Iniciar sesión con roles: **ADMIN**, **BIBLIOTECARIO** y **LECTOR**.
- Consultar el catálogo con búsqueda y ver cuántos ejemplares hay realmente disponibles.
- Agregar, editar y eliminar libros, categorías y lectores.
- Llevar el control de las copias físicas (ejemplares): agregar más cuando llegan, y marcarlas en reparación o de baja.
- Registrar préstamos y devoluciones, con estados **En curso**, **Vencido** y **Devuelto**.

## Arquitectura

```mermaid
flowchart LR
    N[Navegador] --> G[API Gateway :8080]
    G --> F[frontend :8084<br/>Thymeleaf]
    G --> U[usuarios-service :8081]
    G --> C[catalogo-service :8082]
    G --> P[prestamos-service :8083]
    F -- REST con token --> G
    P -- valida lector --> U
    P -- valida libro y ejemplares --> C
    U --- UD[(usuarios_db)]
    C --- CD[(catalogo_db)]
    P --- PD[(prestamos_db)]
```

- El navegador solo entra por el **gateway** (puerto 8080). Él valida el token JWT y reparte las peticiones.
- Cada servicio tiene su propia base de datos PostgreSQL.
- `prestamos-service` consulta a `usuarios-service` y `catalogo-service` (reenviando el token) antes de registrar un préstamo.

| Carpeta | Puerto | Base de datos | Tablas | Responsable |
|---|---|---|---|---|
| api-gateway | 8080 | - | - | A |
| usuarios-service | 8081 | usuarios_db | usuarios, lectores (A) | A |
| catalogo-service | 8082 | catalogo_db | libros (B), categorias, ejemplares (D) | B |
| prestamos-service | 8083 | prestamos_db | prestamos (C) | B |
| frontend | 8084 | - | - | B |

Tecnologías: Java 21, Spring Boot 4.1.2, Spring Cloud Gateway 2025.1.2, Spring Data JPA, Thymeleaf, Bootstrap 5, PostgreSQL 17 y Docker Compose.

### Patrones aplicados

- **API Gateway** como punto único de entrada.
- **DTO + Service + Repository** en cada microservicio (paquetes `model`, `repository`, `dto`, `service`, `web`).
- **Autenticación con JWT**: el token se genera en el login y se envía como `Authorization: Bearer <token>`.
- **Base de datos por servicio**, con validación entre servicios por REST.

## Modelo de datos

```mermaid
erDiagram
    CATEGORIAS ||--o{ LIBROS : clasifica
    LIBROS ||--o{ EJEMPLARES : tiene
    LECTORES ||--o{ PRESTAMOS : solicita
    LIBROS ||--o{ PRESTAMOS : "se presta en"

    CATEGORIAS { long id string nombre }
    LIBROS { long id string titulo string autor long categoria_id }
    EJEMPLARES { long id string codigo string estado long libro_id }
    LECTORES { long id string nombre string documento string email string tipo }
    PRESTAMOS { long id long lector_id long libro_id date fecha_salida date fecha_limite date fecha_devolucion }
```

- `libros.categoria_id` y `ejemplares.libro_id` son llaves foráneas reales (misma base `catalogo_db`).
- `prestamos.lector_id` y `prestamos.libro_id` **no** son llaves foráneas reales porque viven en otras bases de datos; el servicio comprueba que existan llamando a `GET /api/lectores/{id}` y `GET /api/libros/{id}`.
- Estados de un ejemplar: `DISPONIBLE`, `EN_REPARACION`, `DE_BAJA`.
- Un ejemplar está **disponible para prestar** si su estado es `DISPONIBLE` y no tiene un préstamo sin devolver.

## Cómo ejecutarlo

Requisitos: Git y Docker. No hace falta instalar Java ni Maven.

```bash
git clone https://github.com/Andres23-C/biblioteca-microservicios.git
cd biblioteca-microservicios
docker compose up --build
```

La primera vez puede tardar bastante (descarga las imágenes y las dependencias de Maven). Cuando aparezcan los mensajes `Started ...Application` de los cinco servicios, entra a **http://localhost:8080**.

| Rol | Correo | Clave |
|---|---|---|
| Administrador (solo desarrollo) | admin@biblioteca.local | Admin12345 |

Para cambiar claves, copia `.env.example` como `.env`.

Para detener todo: `Ctrl + C` o `docker compose down`.
Para borrar también los datos y volver a cargar los datos iniciales: `docker compose down -v`.

### Datos iniciales

- 3 lectores, 3 categorías y 4 libros con 2 ejemplares cada uno.
- 3 préstamos de demostración (uno vencido, uno en curso y uno devuelto). Se cargan solo si la tabla de préstamos está vacía.

## Pantallas

| Ruta | Quién la ve | Qué hace |
|---|---|---|
| `/login` | Todos | Inicio de sesión |
| `/` | Todos | Resumen: libros, ejemplares disponibles, préstamos activos y vencidos |
| `/libros` | Todos | Listado con búsqueda y disponibilidad |
| `/libros/nuevo`, `/libros/{id}/editar` | Personal | Crear y editar libros |
| `/libros/{id}/ejemplares` | Personal | Agregar copias, cambiar su estado, eliminar |
| `/categorias` | Personal | CRUD de categorías |
| `/lectores` | Personal | CRUD de lectores |
| `/prestamos` | Personal | Listado con filtros y devolución |
| `/prestamos/nuevo` | Personal | Formulario de préstamo |

"Personal" son los roles ADMIN y BIBLIOTECARIO.

## API REST

Todas las rutas pasan por el gateway (`http://localhost:8080`) y exigen token, excepto `/api/auth/**`.

| Recurso | Rutas |
|---|---|
| Autenticación | `POST /api/auth/login`, `POST /api/auth/registro` |
| Lectores (ADMIN, BIBLIOTECARIO) | `GET/POST /api/lectores`, `GET/PUT/DELETE /api/lectores/{id}` |
| Usuarios (ADMIN) | `/api/usuarios` |
| Libros | `GET/POST /api/libros`, `GET/PUT/DELETE /api/libros/{id}` |
| Categorías | `GET/POST /api/categorias`, `GET/PUT/DELETE /api/categorias/{id}` |
| Ejemplares | `GET/POST /api/libros/{id}/ejemplares`, `GET/PUT/DELETE /api/libros/{id}/ejemplares/{ejemplarId}` |
| Préstamos | `GET/POST /api/prestamos`, `GET/PUT/DELETE /api/prestamos/{id}` |
| Devolución | `PUT /api/prestamos/{id}/devolucion` |

### Reglas de negocio

- No se puede prestar un libro si todos sus ejemplares disponibles ya están prestados.
- Un lector no puede tener dos veces el mismo libro sin devolver.
- La fecha límite no puede ser anterior a la fecha de salida.
- No se puede eliminar un libro ni un lector que tengan préstamos sin devolver.
- Una categoría con libros no se puede eliminar.

### Ejemplo con curl

```bash
# Login del administrador (credenciales solo de desarrollo)
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"admin@biblioteca.local","password":"Admin12345"}'

# Listar libros con el token recibido
curl http://localhost:8080/api/libros -H "Authorization: Bearer TOKEN"

# Registrar un lector con acceso
curl -X POST http://localhost:8080/api/auth/registro -H "Content-Type: application/json" \
  -d '{"nombre":"Ana","documento":"123","email":"ana@uni.edu","password":"Secreta123","tipo":"ESTUDIANTE"}'
```

## Estructura del repositorio

```
api-gateway/        Gateway y validación del token
usuarios-service/   Lectores, usuarios y login
catalogo-service/   Libros, categorías y ejemplares
prestamos-service/  Préstamos y devoluciones
frontend/           Vistas Thymeleaf
docker-compose.yml  Orquesta los 5 servicios y las 3 bases de datos
```

Cada servicio tiene su `Dockerfile`, su `pom.xml` y sus datos iniciales en `src/main/resources/data.sql`.

## Problemas comunes

- **"Servicio no disponible" al entrar:** algún servicio todavía está arrancando. Espera unos segundos y recarga.
- **La página se ve sin estilos:** Bootstrap y los íconos se cargan desde internet (CDN); hace falta conexión.
- **Cambié el código y no se refleja:** vuelve a construir el servicio, por ejemplo `docker compose up --build frontend`.
- **Quiero empezar de cero:** `docker compose down -v` borra las bases de datos y se recargan los datos iniciales.
