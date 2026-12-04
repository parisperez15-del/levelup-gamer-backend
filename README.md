# Level-Up Gamer · Backend (API REST) — EP3 Desarrollo Fullstack II

API REST en **Spring Boot 3.3 (Java 17)** con **MySQL**, **Spring Data JPA**, **Spring Security + JWT** y documentación **Swagger (springdoc-openapi)**. La consume el frontend React `levelup-gamer-frontend`.

## Requisitos

- JDK 17 o superior
- Maven 3.9+ (o abrir el proyecto en IntelliJ / Spring Tool Suite / VS Code, que traen Maven)
- MySQL 8 (XAMPP, Laragon o MySQL Server). **Opcional**: hay un perfil `h2` que no necesita instalar nada.

## Cómo levantarlo

```bash
# Opción A: MySQL (usuario root / clave root por defecto; la BD levelup_gamer se crea sola)
mvn spring-boot:run

# Si tu MySQL tiene otra clave:
#   Windows PowerShell:  $env:DB_PASSWORD="miClave"; mvn spring-boot:run
#   Linux/Mac:           DB_PASSWORD=miClave mvn spring-boot:run

# Opción B: sin MySQL (H2 en archivo ./data)
mvn spring-boot:run -Dspring-boot.run.profiles=h2

# Pruebas de integración (H2 en memoria)
mvn test
```

- API: `http://localhost:8080/api/v1`
- **Swagger UI: `http://localhost:8080/swagger-ui.html`**
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Al primer arranque `DataInitializer` carga 10 categorías, 14 productos y estas cuentas:

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@duoc.cl | admin123 |
| Vendedor | vendedor@gmail.com | vend123 |
| Cliente | cliente@gmail.com | cli123 |

### Probar endpoints protegidos en Swagger
1. `POST /api/v1/auth/login` → *Try it out* → `{"correo":"admin@duoc.cl","contrasena":"admin123"}`
2. Copiar el `token` de la respuesta.
3. Botón **Authorize** (candado) → pegar el token → *Authorize*.

## Arquitectura (capas)

```
cl.duoc.levelup
├── controller/   Endpoints REST (@RestController) + anotaciones Swagger
├── service/      Lógica de negocio (checkout, reglas de stock, validaciones)
├── repository/   Spring Data JPA (consultas derivadas y JPQL)
├── model/        Entidades JPA: Usuario, Categoria, Producto, Orden, DetalleOrden
├── dto/          Records de entrada/salida con validaciones (@NotBlank, @Min...)
├── security/     JwtService, JwtAuthFilter, SecurityConfig (roles, CORS, 401/403)
├── exception/    ApiException + GlobalExceptionHandler (errores JSON uniformes)
└── config/       OpenApiConfig (Swagger + Bearer), DataInitializer (datos semilla)
```

## Modelo de datos

```
categorias (id PK, nombre UNIQUE)
   1 ──< N
productos (codigo PK, nombre, descripcion, precio, precio_oferta, stock, stock_critico, imagen, categoria_id FK)

usuarios (id PK, run UNIQUE, nombre, apellidos, correo UNIQUE, contrasena[BCrypt], rol, region, comuna, direccion)
   1 ──< N (opcional: se puede comprar sin cuenta)
ordenes (id PK, numero UNIQUE, fecha, estado, total, cliente_*, calle, departamento, region, comuna, indicaciones, usuario_id FK)
   1 ──< N
detalle_orden (id PK, orden_id FK, codigo_producto, nombre, precio, cantidad, subtotal)
```

## Endpoints y permisos

| Método | Ruta | Acceso |
|---|---|---|
| POST | /api/v1/auth/login | Público |
| POST | /api/v1/auth/registro | Público (crea Cliente) |
| GET | /api/v1/auth/me | Con sesión |
| POST | /api/v1/auth/renovar | Con sesión (token vigente) → entrega token nuevo |
| GET | /api/v1/productos, /api/v1/productos/{codigo}, /api/v1/productos/ofertas | Público |
| GET | /api/v1/productos/criticos | Administrador, Vendedor |
| POST / PUT / DELETE | /api/v1/productos[/{codigo}] | Administrador |
| GET | /api/v1/categorias | Público |
| POST / PUT / DELETE | /api/v1/categorias[/{id}] | Administrador |
| GET / POST / PUT / DELETE | /api/v1/usuarios[/{run}] | Administrador |
| GET | /api/v1/usuarios/{run}/ordenes | Administrador |
| POST | /api/v1/ordenes | Público (si hay JWT se asocia al usuario) |
| GET | /api/v1/ordenes | Administrador, Vendedor |
| GET | /api/v1/ordenes/mias | Con sesión |
| GET | /api/v1/ordenes/{numero} | Admin/Vendedor, o el dueño de la orden |
| GET | /api/v1/reportes/resumen | Administrador |

Errores: `400` datos inválidos · `401` sin token / token inválido o expirado · `403` rol sin permiso · `404` no existe · `409` duplicado o regla de negocio.

## Variables de entorno (opcionales)

| Variable | Defecto |
|---|---|
| DB_HOST / DB_PORT / DB_NAME | localhost / 3306 / levelup_gamer |
| DB_USER / DB_PASSWORD | root / root |
| JWT_SECRET | (clave Base64 de ejemplo; cambiar en producción) |
| CORS_ORIGINS | http://localhost:5173,http://127.0.0.1:5173 |

Para AWS EC2 usar `instalar-ec2.sh` (carpeta raíz de la entrega): instala MySQL, crea el usuario de la base, compila el jar y lo deja corriendo con pm2.
