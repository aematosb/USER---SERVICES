# Users Service (Spring Boot 3)

Servicio de **autenticación** que emite **JWT** para otros microservicios.

## 🚀 Tech
- Java 17, Spring Boot 3.5.x
- Spring Web, Spring Security, Spring Data JPA, Validation
- MySQL 8
- JJWT (HS256)
- Swagger/OpenAPI: springdoc-openapi

## ⚙️ Requisitos
- JDK 17
- Maven 3.9+
- MySQL en local (o remoto)

## 🗃️ Base de datos (MySQL)
Crea la BD y el usuario (si aún no lo hiciste):

```sql
CREATE DATABASE users_db;
CREATE USER 'app'@'%' IDENTIFIED BY 'app';
GRANT ALL PRIVILEGES ON users_db.* TO 'app'@'%';
FLUSH PRIVILEGES;
```

> JPA crea/actualiza tablas automáticamente con `spring.jpa.hibernate.ddl-auto=update`.

## 🔐 Variables de entorno
Usamos un secreto **largo (≥ 32 chars)** para firmar el JWT.

**Windows (PowerShell):**
```powershell
setx JWT_SECRET "pon-aqui-un-secreto-largo-y-aleatorio"
```

**Linux/macOS (bash):**
```bash
echo 'export JWT_SECRET=pon-aqui-un-secreto-largo-y-aleatorio' >> ~/.bashrc
source ~/.bashrc
```

## 🔧 Configuración (`src/main/resources/application.properties`)
```properties
server.port=8081

spring.datasource.url=jdbc:mysql://localhost:3306/users_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=app
spring.datasource.password=app

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# El valor real viene de la variable de entorno JWT_SECRET
jwt.secret=${JWT_SECRET:change-me-in-dev}
jwt.expiration-minutes=60
```

## ▶️ Ejecutar
```bash
mvn spring-boot:run
# Swagger: http://localhost:8081/swagger-ui/index.html
```

## 🔁 Flujo típico
1) **Registro** → `POST /api/users/register`
2) **Login** → `POST /api/users/login` (devuelve `token`)
3) **Perfil** → `GET /api/users/profile` (requiere token)

## 📡 Endpoints
- `POST /api/users/register`
  ```json
  { "username": "juan", "password": "1234", "role": "CLIENT" }
  ```
  Respuestas: `201 Created`, `409 Conflict`.

- `POST /api/users/login`
  ```json
  { "username": "juan", "password": "1234" }
  ```
  Respuesta `200 OK`:
  ```json
  { "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." }
  ```

- `GET /api/users/profile`
  Header: `Authorization: Bearer <token>`  
  Respuesta:
  ```json
  { "id": 1, "username": "juan", "role": "CLIENT" }
  ```

## 🧪 Pruebas rápidas (cURL)
```bash
# login
curl -s -X POST "http://localhost:8081/api/users/login" \
 -H "Content-Type: application/json" \
 -d '{"username":"juan","password":"1234"}'

# perfil (reemplaza <TOKEN>)
curl -s "http://localhost:8081/api/users/profile" \
 -H "Authorization: Bearer <TOKEN>"
```

## 🔒 Notas de seguridad
- **No** dejes el secreto por defecto en producción.
- Usa **HTTPS** cuando despliegues.
- Ajusta expiración del JWT (`jwt.expiration-minutes`).

## 🧰 Problemas comunes
- `403` en /login o /profile → rutas no permitidas o token inválido.
- `500` en /login → `JWT_SECRET` corto o no definido.
