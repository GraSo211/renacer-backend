# Renacer — Backend

API REST de **Renacer**, tienda online de velas y aromas. Expone catálogo, aromas, usuarios, direcciones, pedidos (con estado de envío), cupones de descuento, pagos con Mercado Pago, reseñas y preguntas frecuentes. La consume el [frontend en Next.js](https://github.com/GraSo211/renacer-frontend).

## Stack

- Java 21 + Spring Boot 3.4 (Web, Data JPA, Security, Validation)
- PostgreSQL 16
- Autenticación con JWT (`java-jwt`)
- Cloudinary para las imágenes de productos
- Mercado Pago SDK para pagos y webhook de notificaciones
- Lombok, Maven Wrapper, Docker

## Estructura

```
src/main/java/com/renacer/renacer/
├── app/
│   ├── address/      # direcciones de envío
│   ├── coupons/      # cupones de descuento porcentual
│   ├── faqs/         # preguntas frecuentes
│   ├── fragrances/   # aromas
│   ├── orders/       # pedidos y comprobantes
│   ├── payments/     # Mercado Pago (preferencias + webhook)
│   ├── products/     # productos, filtros y búsqueda
│   ├── reviews/      # reseñas de productos y moderación
│   └── users/        # usuarios, roles y activación de cuentas
├── auth/             # login y registro
├── configuration/    # seguridad (JWT, SecurityConfig)
├── error/            # manejo de errores y excepciones
└── util/cloudinary/  # subida de imágenes
```

Cada módulo sigue el esquema `controllers/` → `services/` → `repository/` + `models/`.

## Variables de entorno

Se leen desde el entorno (en local, un `.env` que no se versiona):

| Variable | Descripción |
|---|---|
| `DB_URL` | URL JDBC de PostgreSQL, p. ej. `jdbc:postgresql://localhost:5432/renacer_db` |
| `DB_USERNAME`, `DB_PASSWORD` | Credenciales de la base |
| `SECURITY_KEY` | Secreto para firmar los JWT |
| `CLOUDINARY_KEY`, `CLOUDINARY_SECRET`, `CLOUDINARY_NAME` | Credenciales de Cloudinary |
| `MERCADOPAGO_ACCESS_TOKEN` | Access token de Mercado Pago |
| `MERCADOPAGO_NOTIFICATION_URL` | (Opcional) URL pública del webhook: `https://<backend>/api/payment/mp/notification` |
| `FRONTEND_URL` | URL pública del frontend, a la que Mercado Pago redirige al comprador (por defecto `http://localhost:3000`) |
| `SERVER_PORT` | Puerto del servidor (por defecto `3000`) |

El esquema de la base lo crea y actualiza Hibernate (`ddl-auto: update`); no hay migraciones.

## Correr en local

> **Importante:** usar **JDK 21**. Con JDKs más nuevos el procesamiento de anotaciones de Lombok falla.

### Opción A — Docker Compose (incluye PostgreSQL)

```bash
docker compose up --build
```

Levanta el backend y un PostgreSQL 16 (`renacer_db`) con un volumen persistente. Toma las variables del `.env`.

### Opción B — Maven con un PostgreSQL propio

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
./mvnw spring-boot:run
```

Para compilar o generar el jar:

```bash
./mvnw -q compile
./mvnw package -DskipTests   # target/renacer-0.0.1-SNAPSHOT.jar
```

El único test (`contextLoads`) necesita una base de datos accesible.

## API

Todas las rutas cuelgan de `/api`. La autenticación es con `Authorization: Bearer <jwt>`, que se obtiene en `/api/auth/login`.

| Recurso | Rutas principales | Acceso |
|---|---|---|
| Auth | `POST /auth/login`, `POST /auth/signup` | Público |
| Productos | `GET /products/`, `/paginated`, `/search`, `/featured`, `/category/{category}`, `/slug/{slug}`, `/id/{id}`, `/ids` | Lectura pública |
| | `POST /products/` (multipart), `PUT /products/{id}`, `PUT /products/{id}/delete-img`, `DELETE /products/{id}` | Admin |
| Aromas | `GET /fragrances/`, `/paginated`, `/id/{id}` | Lectura pública |
| | `POST`, `PUT`, `DELETE /fragrances/...` | Admin |
| Preguntas frecuentes | `GET /faqs/` | Público |
| | `POST /faqs/`, `PUT /faqs/{id}`, `PUT /faqs/order`, `DELETE /faqs/{id}` | Admin |
| Reseñas | `GET /reviews/product/{productId}` | Público |
| | `GET /reviews/admin` | Admin |
| | `GET /reviews/product/{productId}/me`, `POST /reviews/product/{productId}`, `DELETE /reviews/{id}` | Autenticado |
| Pedidos | `GET /orders/id/{id}`, `/id/{id}/comprobantes`, `/user/{id}`, `POST /orders/`, `POST /orders/comprobante`, `PUT /orders/{id}` | Autenticado |
| | `GET /orders/`, `/paginated`, `PUT /orders/id/{id}/controlled/{estado}`, `PUT /orders/id/{id}/status/{status}` (`RECEIVED`, `PREPARING`, `SHIPPED`, `DELIVERED`) | Admin |
| Direcciones | `GET /address/id/{id}`, `/user/{id}`, `POST`, `PUT`, `DELETE` | Autenticado |
| | `GET /address/` | Admin |
| Usuarios | `GET /users/user/{username}`, `/email/{email}`, `PUT /users/{id}` | Autenticado |
| | `GET /users/`, `/paginated`, `PUT /users/{id}/role/{role}`, `PUT /users/{id}/active/{active}` | Admin |
| Cupones | `GET /coupons/validate/{code}` | Autenticado |
| | `GET /coupons/`, `POST /coupons/`, `PUT /coupons/{id}/active/{active}`, `DELETE /coupons/{id}` | Admin |
| Pagos | `POST /payment/mp/preference/{id}` | Autenticado |
| | `POST /payment/mp/notification` (webhook de Mercado Pago) | Público |

Las reglas de acceso están en `configuration/security/SecurityConfig.java`.

## Deploy

El backend se despliega en **Koyeb** a partir del `Dockerfile` (build multi-stage con Temurin 21). Hay que cargar en Koyeb las mismas variables de entorno del `.env`. Los cambios se ven en producción recién después de redeployar el servicio.
