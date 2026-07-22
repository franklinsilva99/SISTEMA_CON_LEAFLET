# Sistema de Áreas Informativas con Leaflet

Sistema de gestión de **áreas informativas en mapas** (alertas viales, zonas restringidas, etc.)
que permite a un administrador dibujar **polígonos** sobre un mapa y a la ciudadanía visualizarlos
en una vista pública.

> **Alcance**: solo se gestionan **polígonos** (no círculos). La librería gratuita
> `@geoman-io/leaflet-geoman-free` es suficiente; no se requiere Geoman Pro.

## Stack tecnológico

| Capa        | Tecnología                                       |
|-------------|--------------------------------------------------|
| Backend     | Java 17, Spring Boot 3.2.x, Maven multi-módulo    |
| Persistencia| PostgreSQL 15 + PostGIS 3.3, Hibernate Spatial    |
| Geometría   | `org.locationtech.jts` (GeoJsonReader/Writer)     |
| Frontend    | Angular 17, Leaflet, @geoman-io/leaflet-geoman-free |
| Orquestación| Docker Compose (db + backend + frontend)          |

## Arquitectura (Clean Architecture)

Las dependencias van de afuera hacia adentro:

```
+----------------------------------------------------------+
| Infrastructure (REST, JPA, PostGIS, GeoJson mapper, CORS) |
|       depends on ->                                       |
|   +----------------------------------------------------+ |
|   | Application (Use Cases, DTOs)                      | |
|   |       depends on ->                                | |
|   |   +------------------------------------+           | |
|   |   | Domain (Entidades, Puertos, Enums) |           | |
|   |   | (sin dependencias de framework)    |           | |
|   |   +------------------------------------+           | |
|   +----------------------------------------------------+ |
+----------------------------------------------------------+
```

```
backend/
├── pom.xml                 (parent aggregator)
├── domain/                 (modelo + puertos; cero dependencias Spring/JPA)
├── application/            (use cases + DTOs; solo depende de domain)
└── infrastructure/         (REST, JPA, adapters; arranque Spring Boot)
```

## Estructura del repositorio

```
SISTEMA_CON_LEAFLET/
├── .gitignore
├── .env.example
├── README.md
├── sistema con Leaflet.txt   (diseño original, formateado)
├── docker-compose.yml
├── db/
│   └── init/01-schema.sql    (PostGIS + tabla + índice + seed)
├── backend/                  (multi-módulo Maven)
└── frontend/                 (Angular 17)
```

## Arranque rápido (Docker)

Requisitos: Docker + Docker Compose.

```bash
cp .env.example .env
docker compose up -d --build
```

| Servicio   | URL                              |
|------------|----------------------------------|
| Frontend   | http://localhost:8082            |
| Backend    | http://localhost:8080/api/areas  |
| PostGIS    | localhost:5432                   |

## Arranque en desarrollo (sin Docker)

### Backend

```bash
cd backend
mvn -q spring-boot:run -pl infrastructure
# Requiere JDK 17 + Maven 3.9 instalados localmente
```

### Frontend

```bash
cd frontend
npm install
npm start        # ng serve --open, http://localhost:4200
```

### Base de datos (local)

```bash
docker compose up -d db
```

o levanta tu propio PostGIS y ejecuta `db/init/01-schema.sql`.

## Modelo de datos

```sql
CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE areas_informativas (
    id           BIGSERIAL PRIMARY KEY,
    titulo       VARCHAR(150) NOT NULL,
    descripcion  TEXT,
    geom         GEOMETRY(Polygon, 4326) NOT NULL
);

CREATE INDEX idx_areas_geom ON areas_informativas USING GIST(geom);
```

## API REST

| Método  | Ruta                | Descripción                         |
|---------|---------------------|-------------------------------------|
| GET     | `/api/areas`        | Lista todas las áreas (público)     |
| POST    | `/api/areas`        | Crea un área (valida negocio)      |
| DELETE  | `/api/areas/{id}`   | Elimina un área                     |

Errores con `application/problem+json` (RFC-7807).

## Mejoras aplicadas respecto al diseño original

1. **CORS configurable** por ambiente (`application.yml` + `.env`) en lugar de `@CrossOrigin("*")`.
2. **`@RestControllerAdvice`** con `ProblemDetails` RFC-7807 para errores uniformes.
3. **DTOs separados** de entidades JPA.
4. **Manejo de Geometría**: `GeoJsonMapper` con `GeoJsonReader`/`GeoJsonWriter` de JTS.
5. **Validaciones de negocio**: título no vacío, área máxima configurable (`app.areas.area-max-km2`).
6. **Modal Angular** en lugar de `prompt()` (form reactivo con validación).
7. **Logback** + logs estructurados mínimos.
8. **Tests unitarios** para `GestionarAreaUseCase` (mock del puerto) y `GeoJsonMapper`.
9. **Polígonos únicamente**: se eliminó `radio_metros` y `TipoGeometria.CIRCLE`.

## Configuración principal (`.env`)

```dotenv
POSTGRES_DB=areas_db
POSTGRES_USER=areas_user
POSTGRES_PASSWORD=areas_pass

SPRING_PROFILES_ACTIVE=prod
CORS_ALLOWED_ORIGINS=http://localhost:4200,http://localhost:8082
APP_AREAS_AREA_MAX_KM2=500
```

## Referencias

- [Clean Architecture](https://www.mentorestech.com/resource-blog-content/arquitectura-limpia-clean-architecture)
- [PostGIS Documentation](https://postgis.net)
- [Leaflet](https://leafletjs.com)
- [Geoman](https://geoman.io)