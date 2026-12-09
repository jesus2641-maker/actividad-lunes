# Microservicio API REST - Gestión de Ofertas (CRUD Completo)

API REST construida con **Spring Boot**, conectada mediante **Spring JDBC** (`JdbcTemplate`) a **MySQL**. Implementa el **CRUD completo** (Crear, Consultar paginado, Consultar por ID, Actualizar y Eliminar) sobre la tabla `oferta`, con soporte para peticiones externas (**CORS**), respuestas estandarizadas (`200`, `201`, `400`, `404`, `500`), captura de excepciones, persistencia de trazas en **archivos de log del sistema**, pruebas unitarias e interfaz web completa en `static/index.html`.

---

## 📋 Tabla de Contenido
- [Arquitectura y Tecnologías](#-arquitectura-y-tecnologías)
- [Requisitos Previos](#-requisitos-previos)
- [Base de Datos](#-base-de-datos)
- [Configuración de la Aplicación](#-configuración-de-la-aplicación)
- [Sistema de Logs](#-sistema-de-logs)
- [Configuración de CORS](#-configuración-de-cors)
- [Documentación de Endpoints](#-documentación-de-endpoints)
  - [1. Consultar Ofertas (Paginado)](#1-consultar-ofertas-paginado)
  - [2. Consultar Oferta por ID](#2-consultar-oferta-por-id)
  - [3. Crear Oferta](#3-crear-oferta)
  - [4. Actualizar Oferta](#4-actualizar-oferta)
  - [5. Eliminar Oferta por ID](#5-eliminar-oferta-por-id)
- [Códigos de Estado y Manejo de Errores](#-códigos-de-estado-y-manejo-de-errores)
- [Panel Web CRUD](#-panel-web-crud)
- [Cómo Ejecutar el Proyecto](#-cómo-ejecutar-el-proyecto)

---

## 🏛 Arquitectura y Tecnologías

El proyecto sigue una arquitectura en capas desacoplada:

```
com.microservicioHSest.api/
├── ApiApplication.java                 # Punto de entrada de la aplicación Spring Boot
├── config/
│   └── CorsConfig.java                 # Configuración global de CORS para peticiones externas
├── controller/
│   └── OfertaController.java        # Controlador REST (@RestController) - /api/ofertas
├── dto/
│   ├── ApiResponse.java                # Envoltorio estándar de respuesta (timestamp, status, message, data)
│   └── PageResponse.java               # Estructura de respuesta paginada
├── exception/
│   ├── BadRequestException.java        # Excepción personalizada para solicitudes inválidas (400)
│   ├── ResourceNotFoundException.java  # Excepción para recursos no encontrados (404)
│   └── GlobalExceptionHandler.java     # Manejador global centralizado (@RestControllerAdvice)
├── model/
│   └── Oferta.java                  # Modelo POJO de la entidad Oferta
├── repository/
│   ├── OfertaRepository.java        # Interfaz de acceso a datos JDBC
│   └── OfertaRepositoryImpl.java    # Implementación con JdbcTemplate y RowMapper
└── service/
    ├── OfertaService.java           # Interfaz de lógica de negocio
    └── OfertaServiceImpl.java       # Implementación con validaciones, try-catch y logging
```

- **Lenguaje:** Java 21
- **Framework:** Spring Boot 4.2.0
- **Acceso a Datos:** Spring JDBC (`spring-boot-starter-jdbc` con `JdbcTemplate`)
- **Driver de BD:** `mysql-connector-j`
- **Gestor de Dependencias:** Apache Maven Wrapper (`./mvnw`)
- **Base de Datos:** MySQL 8.x / MariaDB
- **Frontend:** HTML5 + CSS3 + JavaScript Vanilla (`api/src/main/resources/static/`)

---

## ⚙️ Requisitos Previos

1. **Java JDK 21** o superior instalado y configurado en el `PATH` o `JAVA_HOME`.
2. **MySQL Server** en ejecución en el puerto `3306`.
3. Usuario `root` sin contraseña (o ajustado en `api/src/main/resources/application.properties`).

---

## 🗄 Base de Datos

### Estructura de la Tabla `oferta`

Diseñada con base en el modelo Java `Oferta.java`:

| Campo | Tipo en Java | Tipo en MySQL | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `int` | `INT AUTO_INCREMENT PRIMARY KEY` | Identificador único de la oferta |
| `nombre` | `String` | `VARCHAR(150) NOT NULL` | Nombre de la oferta |
| `descripcion` | `String` | `VARCHAR(255) NULL` | Descripción o detalle de la oferta |
| `estado` | `boolean` | `BOOLEAN NOT NULL DEFAULT TRUE` | Estado activo (`true`) o inactivo (`false`) |

### Script SQL de Inicialización

Disponible en [`database.sql`](database.sql) y [`api/src/main/resources/schema.sql`](api/src/main/resources/schema.sql):

```bash
mysql -u root -p < database.sql
```

---

## 🔧 Configuración de la Aplicación

Archivo [`api/src/main/resources/application.properties`](api/src/main/resources/application.properties):

```properties
spring.application.name=api-ofertas
server.port=8080

spring.datasource.url=jdbc:mysql://localhost:3306/microservicio_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

logging.file.name=logs/api-ofertas.log
logging.logback.rollingpolicy.max-file-size=10MB
logging.logback.rollingpolicy.max-history=30
logging.level.root=INFO
logging.level.com.microservicioHSest.api=DEBUG
logging.level.org.springframework.jdbc=DEBUG
```

---

## 🪵 Sistema de Logs

La aplicación utiliza **SLF4J** con **Logback**:
- **Archivo en disco:** `logs/api-ofertas.log` (rotación automática a `10MB`, historial de 30 días).
- **Niveles:** `INFO` (operaciones exitosas), `WARN` (errores de validación 400 o recursos no encontrados 404), `ERROR` (fallos de BD/servidor 500), `DEBUG` (consultas SQL y parámetros).

---

## 🌐 Configuración de CORS

Autorizado mediante:
1. `CorsConfig.java` global para `/**`.
2. `@CrossOrigin` en `OfertaController`.

---

## 🚀 Documentación de Endpoints

Base URL: `http://localhost:8080/api/ofertas`

### 1. Consultar Ofertas (Paginado)
- **Método:** `GET`
- **Ruta:** `/api/ofertas?page=0&size=10`
- **Respuesta `200 OK`:**
```json
{
  "timestamp": "2026-12-02T23:00:00",
  "status": 200,
  "message": "Consulta de ofertas realizada exitosamente",
  "data": {
    "content": [
      {
        "id": 1,
        "nombre": "Computadores y Laptops",
        "descripcion": "Equipos portátiles, de escritorio y estaciones de trabajo",
        "estado": true
      }
    ],
    "page": 0,
    "size": 10,
    "totalElements": 12,
    "totalPages": 2,
    "first": true,
    "last": false
  }
}
```

### 2. Consultar Oferta por ID
- **Método:** `GET`
- **Ruta:** `/api/ofertas/{id}`
- **Respuesta `200 OK`:**
```json
{
  "timestamp": "2026-12-02T23:01:00",
  "status": 200,
  "message": "Oferta encontrada exitosamente",
  "data": {
    "id": 1,
    "nombre": "Computadores y Laptops",
    "descripcion": "Equipos portátiles, de escritorio y estaciones de trabajo",
    "estado": true
  }
}
```

### 3. Crear Oferta
- **Método:** `POST`
- **Ruta:** `/api/ofertas`
- **Body JSON:**
```json
{
  "nombre": "Tablets y E-Readers",
  "descripcion": "Tabletas digitales y lectores de libros electrónicos",
  "estado": true
}
```
- **Respuesta `201 Created`:**
```json
{
  "timestamp": "2026-12-02T23:02:00",
  "status": 201,
  "message": "Oferta creada exitosamente",
  "data": {
    "id": 13,
    "nombre": "Tablets y E-Readers",
    "descripcion": "Tabletas digitales y lectores de libros electrónicos",
    "estado": true
  }
}
```

### 4. Actualizar Oferta
- **Método:** `PUT`
- **Ruta:** `/api/ofertas/{id}`
- **Body JSON:**
```json
{
  "nombre": "Tablets Profesionales",
  "descripcion": "Tabletas para diseño y productividad",
  "estado": true
}
```
- **Respuesta `200 OK`:** Devuelve la oferta actualizada dentro de `ApiResponse`.

### 5. Eliminar Oferta por ID
- **Método:** `DELETE`
- **Ruta:** `/api/ofertas/{id}`
- **Respuesta `200 OK`:**
```json
{
  "timestamp": "2026-12-02T23:05:00",
  "status": 200,
  "message": "Oferta con ID 13 eliminada exitosamente",
  "data": null
}
```

---

## 🚦 Códigos de Estado y Manejo de Errores

| Código HTTP | Nombre | Cuándo se Genera |
| :--- | :--- | :--- |
| **200** | `OK` | Consulta, actualización o eliminación exitosa. |
| **201** | `Created` | Oferta creada exitosamente (`POST`). |
| **400** | `Bad Request` | Parámetros inválidos (`page < 0`, `size <= 0`, `id <= 0`), nombre vacío o longitud excedida, JSON inválido o tipo incorrecto. |
| **404** | `Not Found` | No existe ninguna oferta con el ID especificado. |
| **500** | `Internal Server Error` | Fallos de conectividad con MySQL o errores inesperados del servidor. |

---

## 🖥 Panel Web CRUD

Al iniciar la aplicación, abre `http://localhost:8080` en tu navegador. El panel incluye:
- Listado paginado con selector de tamaño de página y filtro rápido en vista.
- Botón **Nueva Oferta** (`POST /api/ofertas`).
- Botón **Editar** por fila (`PUT /api/ofertas/{id}`).
- Consulta rápida por ID (`GET /api/ofertas/{id}`).
- Eliminación con confirmación modal y eliminación rápida por ID (`DELETE /api/ofertas/{id}`).
- **Consola del Controlador REST** para inspeccionar en vivo el código HTTP, tiempo de respuesta y JSON devuelto.

---

## 💻 Cómo Ejecutar el Proyecto

```powershell
cd api
.\mvnw.cmd clean compile
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

> Si necesitas apuntar a un JDK 21 específico:
> `$env:JAVA_HOME="C:\Ruta\A\Tu\JDK-21"`
