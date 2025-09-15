# DummyJSON Auth API

API REST desarrollada en Java con Spring Boot que permite autenticación contra DummyJSON y registro de logins en PostgreSQL.

## Requisitos

- Java 21+
- Maven 3.6+
- PostgreSQL 12+

## Configuración

### 1. Base de datos

Crear una base de datos PostgreSQL:

```sql
CREATE DATABASE dummyjson_auth;
```

### 2. Configuración de la aplicación

El archivo `application.yml` está configurado para conectarse a:
- Host: localhost
- Puerto: 5432
- Base de datos: dummyjson_auth
- Usuario: postgres
- Contraseña: admin

Modifica estos valores según tu configuración local.

### 3. Ejecutar la aplicación

```bash
cd dummyjson-auth-api
mvn spring-boot:run
```

La aplicación estará disponible en `http://localhost:8080`

## Endpoints

### POST /api/auth/login
Autentica un usuario contra DummyJSON.

**Request:**
```json
{
  "username": "emilys",
  "password": "emilyspass"
}
```

**Response:**
```json
{
  "id": "1",
  "username": "emilys",
  "email": "emily@example.com",
  "firstName": "Emily",
  "lastName": "Smith",
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### GET /api/auth/me
Obtiene información del usuario autenticado.

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:**
```json
{
  "id": "1",
  "username": "emilys",
  "email": "emily@example.com",
  "firstName": "Emily",
  "lastName": "Smith"
}
```


## Guía de Pruebas Paso a Paso

### 1. Consultar usuarios de prueba

Primero, obtén usuarios de prueba desde DummyJSON:

```cmd
curl --request GET --url https://dummyjson.com/users
```

Algunos usuarios de ejemplo que puedes usar:
- Username: `emilys`, Password: `emilyspass`
- Username: `michaelw`, Password: `michaelwpass`
- Username: `sophiab`, Password: `sophiabpass`

### 2. Probar el endpoint de login (POST)

```cmd
curl --request POST --url http://localhost:8080/api/auth/login --header "Content-Type: application/json" --data "{\"username\": \"emilys\", \"password\": \"emilyspass\"}"
```

**Respuesta esperada:**
```json
{
  "id": "1",
  "username": "emilys",
  "email": "emily.johnson@x.dummyjson.com",
  "firstName": "Emily",
  "lastName": "Johnson",
  "gender": "female",
  "image": "https://dummyjson.com/icon/emilys/128",
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### 3. Probar el endpoint de usuario autenticado (GET)

Usa el `accessToken` del paso anterior:

```cmd
curl --request GET --url http://localhost:8080/api/auth/me --header "Authorization: Bearer TU_ACCESS_TOKEN_AQUI"
```

**Respuesta esperada:**
```json
{
  "id": "1",
  "username": "emilys",
  "email": "emily.johnson@x.dummyjson.com",
  "firstName": "Emily",
  "lastName": "Johnson",
  "gender": "female",
  "image": "https://dummyjson.com/icon/emilys/128"
}
```

### 4. Verificar que la información se almacenó en la base de datos

Abre pgAdmin y ejecuta:

```sql
SELECT * FROM login_log ORDER BY login_time DESC;
```

Deberías ver el registro del login con:
- `id` (UUID)
- `username`
- `login_time`
- `access_token`
- `refresh_token`

### 5. Ejecutar las pruebas unitarias

```cmd
mvn test
```

**Resultado esperado:**
```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```


## Funcionalidades Implementadas

### ✅ Autenticación con DummyJSON
- Endpoint `POST /api/auth/login` que valida credenciales contra DummyJSON
- Verificación adicional con `/auth/me` para confirmar la identidad del usuario
- Manejo de tokens JWT (access_token y refresh_token)

### ✅ Consulta de Usuario Autenticado
- Endpoint `GET /api/auth/me` que devuelve información del usuario
- Mapeo correcto de la respuesta de DummyJSON a formato limpio
- Validación de token de autorización

### ✅ Persistencia en PostgreSQL
- Registro automático de cada login exitoso en la tabla `login_log`
- Campos almacenados: ID único (UUID), username, timestamp, access_token, refresh_token
- Configuración con `ddl-auto: update` para persistencia entre reinicios

### ✅ Integración con APIs Externas
- Feign Client para consumir DummyJSON
- Manejo de errores y respuestas HTTP
- Mapeo de respuestas JSON a DTOs

### ✅ Pruebas Unitarias
- Cobertura de casos de éxito y error
- Mocking de dependencias externas
- Validación de flujo completo de autenticación

## Estructura del proyecto

```
src/main/java/com/example/dummyjsonauthapi/
├── DummyjsonAuthApiApplication.java    # Clase principal
├── client/
│   └── DummyJsonClient.java           # Feign client para DummyJSON
├── controller/
│   └── AuthController.java            # Controlador REST
├── dto/
│   ├── LoginRequest.java              # DTO para request de login
│   ├── LoginResponse.java             # DTO para response de login
│   └── UserInfo.java                  # DTO para información de usuario
├── entity/
│   └── LoginLog.java                  # Entidad JPA para log de logins
├── repository/
│   └── LoginLogRepository.java        # Repositorio JPA
└── service/
    └── AuthService.java               # Lógica de negocio
```

## Pruebas

Ejecutar las pruebas unitarias:

```bash
mvn test
```

## Tecnologías utilizadas

- Java 21
- Spring Boot 3.2.0
- Spring Data JPA
- Spring Cloud OpenFeign
- PostgreSQL
- Maven
- JUnit 5
- Mockito
