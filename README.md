# Microproyecto Hibernate/JPA + PostgreSQL (Java 21)

Acceso a datos con **Java 21**, **Hibernate 6** (JPA / Jakarta Persistence) y **PostgreSQL 16** orquestado con **Docker Compose**. Incluye entidades, DAOs genéricos, consultas HQL y Criteria API, relaciones `@OneToMany` y `@ManyToMany`, pruebas de integración contra una BD real y un script de arranque automático.

## Badges de tecnologías detectadas

[![Java 21](https://img.shields.io/badge/Java-21-007396?style=flat-square&logo=java)](https://www.oracle.com/java/)
[![Maven](https://img.shields.io/badge/Maven-4.0.0-C71A36?style=flat-square&logo=apache-maven)](https://maven.apache.org/)
[![Hibernate 6](https://img.shields.io/badge/Hibernate-6.5.2-59666C?style=flat-square&logo=hibernate)](https://hibernate.org/orm/)
[![Jakarta Persistence](https://img.shields.io/badge/Jakarta%20Persistence-JPA%203.x-2BB389?style=flat-square)](https://jakarta.ee/specifications/persistence/)
[![PostgreSQL 16](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat-square&logo=postgresql)](https://www.postgresql.org/)
[![Docker Compose](https://img.shields.io/badge/Docker%20Compose-2496ED?style=flat-square&logo=docker)](https://docs.docker.com/compose/)
[![Adminer](https://img.shields.io/badge/Adminer-latest-2BB389?style=flat-square)](https://www.adminer.org/)
[![JUnit 5](https://img.shields.io/badge/JUnit-5.11-25A162?style=flat-square&logo=junit5)](https://junit.org/junit5/)
[![SLF4J](https://img.shields.io/badge/SLF4J-2.0.16-0F1E1E?style=flat-square)](https://www.slf4j/)
[![CI - Hibernate & Docker Tests](https://github.com/WolffeX-ESP/docker-hibernate-lab/actions/workflows/ci.yml/badge.svg)](https://github.com/WolffeX-ESP/docker-hibernate-lab/actions/workflows/ci.yml)

---

## Arquitectura del proyecto

### Diagrama de componentes (Mermaid)

```mermaid
flowchart LR
    subgraph Cliente["Cliente Java (JVM 21)"]
        Main["Main.java (demo CRUD)"]
        DAO["Capa DAO<br/>GenericDAO<br/>ProyectoDAO<br/>TareaDAO<br/>CategoriaDAO"]
        Ent["Entidades JPA<br/>Proyecto<br/>Tarea<br/>Categoria"]
        Util["HibernateUtil<br/>SessionFactory"]
    end

    subgraph Config["Configuración y mapeo"]
        hbm["hibernate.cfg.xml<br/>JDBC + dialecto + hbm2ddl=validate"]
    end

    subgraph Docker["Docker Compose (localhost)"]
        db["db: postgres:16-alpine<br/>puerto 5433 → 5432<br/>volumen ./postgres_data"]
        init["docker/init.sql<br/>esquema + datos semilla"]
        adminer["adminer:latest<br/>http://localhost:8082"]
    end

    Main --> DAO
    DAO --> Ent
    DAO --> Util
    Util --> hbm
    hbm --> db
    init --> db
    db -.-> adminer

    style Cliente fill:#e1f5fe,stroke:#01579b,stroke-width:2px
    style Config fill:#fff3e0,stroke:#e65100,stroke-width:2px
    style Docker fill:#e8f5e9,stroke:#1b5e20,stroke-width:2px
```

### Relaciones del modelo de datos (según `docker/init.sql` y las entidades JPA)

- `Proyecto 1:N Tarea` — una tarea pertenece a un proyecto (`@ManyToOne`, `proyecto_id`).
- `Proyecto N:M Categoria` — a través de la tabla intermedia `proyecto_categoria` (`@ManyToMany` bidireccional).

### Árbol de carpetas (archivos reales)

```
docker-hibernate-lab/
├── README.md
├── docker-compose.yml              # Servicios: db (PostgreSQL 16) + adminer
├── pom.xml                         # Maven: Java 21, Hibernate 6, PostgreSQL JDBC, JUnit 5
├── up.sh                           # Script Bash: levanta Docker Compose y ejecuta mvn test
├── .env                            # Variables de entorno reales (no se sube a Git)
├── .env.example                    # Plantilla de variables de entorno
├── .gitignore                      # target/, postgres_data/, .env, *.log, .idea/, *.iml
├── docker/
│   └── init.sql                    # Esquema SQL + datos semilla (montado en /docker-entrypoint-initdb.d)
├── postgres_data/                  # Volumen persistente de PostgreSQL (bind mount)
├── src/
│   ├── main/java/com/example/
│   │   ├── Main.java               # Punto de entrada y demostración de CRUD/HQL/Criteria
│   │   ├── util/
│   │   │   └── HibernateUtil.java  # SessionFactory de Hibernate
│   │   ├── entity/
│   │   │   ├── Categoria.java      # @Entity categorias (N:M con Proyecto)
│   │   │   ├── Proyecto.java       # @Entity proyectos (1:N Tarea, N:M Categoria)
│   │   │   └── Tarea.java          # @Entity tareas (N:1 Proyecto)
│   │   └── dao/
│   │       ├── GenericDAO.java     # DAO genérico CRUD (save, findById, update, delete, count)
│   │       ├── ProyectoDAO.java    # HQL: buscarPorNombreContaining, tareasDeProyecto, contarTotal
│   │       ├── TareaDAO.java       # HQL + Criteria API: buscarPorEstado, buscarPorEstadoCriteria
│   │       └── CategoriaDAO.java   # HQL: buscarPorNombre, contarTotal
│   └── main/resources/
│       └── hibernate.cfg.xml       # Configuración Hibernate: jdbc:postgresql://localhost:5433/proyectos_db
└── src/test/java/com/example/
    └── IntegrationTest.java        # Pruebas de integración contra PostgreSQL real (JUnit 5)
```

---

## Requisitos previos

Antes de empezar, asegúrate de tener instalado:

| Herramienta | Versión mínima | Propósito |
|-------------|----------------|-----------|
| [Docker](https://docs.docker.com/engine/install/) | 20.10+ | Contenedores PostgreSQL y Adminer |
| [Docker Compose](https://docs.docker.com/compose/install/) (o plugin `docker compose`) | 2.0+ | Orquestación de servicios |
| [JDK](https://jdk.java.net/21/) | **Java 21** | Compilación y ejecución de la aplicación |
| [Maven](https://maven.apache.org/install.html) | 3.8+ | Gestión de dependencias y build |
| Git | 2.0+ | Control de versiones |

> 💡 El proyecto está configurado con **Java 21** estricto en `pom.xml` (`<release>21</release>` y `maven.compiler.source/target = 21`).

### Nota sobre el puerto
El contenedor de PostgreSQL expone el puerto **5433** en el host, mapeado al **5432** interno. La aplicación se conecta a `jdbc:postgresql://localhost:5433/proyectos_db`.

---

## Puesta en marcha rápida

### 1. Clona el repositorio

```bash
git clone <url-del-repositorio>
cd docker-hibernate-lab
```

### 2. Configura las variables de entorno

Copia el archivo de ejemplo y ajusta los valores (especialmente la contraseña):

```bash
cp .env.example .env
# Edita .env y define POSTGRES_PASSWORD con un valor seguro
```

El contenido de referencia de `.env.example`:

```ini
POSTGRES_DB=proyectos_db
POSTGRES_USER=hibernate_user
POSTGRES_PASSWORD=tu_contraseña_segura_aquí
PGDATA=/var/lib/postgresql/data
```

> ⚠️ El archivo `.env` está en `.gitignore` y **no debe subirse a Git** con credenciales reales.

### 3. Levanta los servicios y ejecuta las pruebas

Usa el script incluido `up.sh` (levanta Docker Compose, espera a que PostgreSQL esté `healthy` y ejecuta `mvn test`):

```bash
chmod +x up.sh
./up.sh
```

Equivalente manual paso a paso:

```bash
# Levantar contenedores en segundo plano
docker compose up -d

# Verificar que PostgreSQL esté listo
docker compose ps

# Ejecutar pruebas de integración (requiere los contenedores arriba)
mvn test
```

### 4. Ejecutar la aplicación (opcional)

Una vez los contenedores levantados, puedes ejecutar la clase principal:

```bash
mvn compile exec:java -Dexec.mainClass="com.example.Main"
```

O ejecutar directamente el JAR generado tras `mvn package`.

---

## Datos de conexión

### PostgreSQL (contenedor `db`)

| Parámetro | Valor | Origen |
|-----------|-------|--------|
| Host | `localhost` | Puerto mapeado por Docker Compose |
| Puerto host | `5433` | `docker-compose.yml` (`5433:5432`) |
| Puerto contenedor | `5432` | Interno de PostgreSQL |
| Base de datos | `proyectos_db` | `.env` → `POSTGRES_DB` |
| Usuario | `hibernate_user` | `.env` → `POSTGRES_USER` |
| Contraseña | definida en `.env` | `.env` → `POSTGRES_PASSWORD` |
| URL JDBC | `jdbc:postgresql://localhost:5433/proyectos_db` | `hibernate.cfg.xml` |
| Dialecto | `PostgreSQLDialect` | `hibernate.cfg.xml` |
| DDL | `validate` | No crea/modifica tablas; valida contra `init.sql` |

### Adminer (gestor web de BD)

| Parámetro | Valor |
|-----------|-------|
| URL | `http://localhost:8082` |
| Servidor | `db` (o `postgres`) |
| Puerto | `5432` |
| Base de datos | `proyectos_db` |
| Usuario | `hibernate_user` |
| Contraseña | la definida en `.env` (`POSTGRES_PASSWORD`) |

Adminer se levanta automáticamente con `docker compose up -d` y depende de que `db` esté `healthy`.

---

## Estructura de datos (semilla)

`docker/init.sql` crea las tablas `proyectos`, `tareas`, `categorias` y `proyecto_categoria`, e inserta datos de ejemplo:

- **3 proyectos** semilla (Sistema de Gestión de Inventario, App Móvil de Delivery, Sitio Web Corporativo).
- **6 categorías** (Backend, Frontend, Base de Datos, DevOps, Móvil, Diseño).
- **6 tareas** con estados `PENDIENTE`, `EN_PROGRESO` y `COMPLETADA`.

---

## Comandos útiles

```bash
# Ver logs de PostgreSQL
docker compose logs -f db

# Detener y eliminar contenedores (mantiene el volumen postgres_data)
docker compose down

# Detener y eliminar también el volumen de datos (borra la BD)
docker compose down -v

# Reconstruir y ejecutar solo los tests
mvn test

# Compilar y empaquetar
mvn package

# Ver estado de los servicios
docker compose ps
```

---

## Autoría

Desarrollado por **Iván Crespo Martín** — [WolffeX-ESP](https://github.com/WolffeX-ESP).

---

## Licencia

Este proyecto está bajo la licencia **MIT**. Consulta el archivo [LICENSE](LICENSE) para más detalles.