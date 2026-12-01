# Sistema Académico

**Institución Universitaria Antonio José Camacho — UNIAJC**

## Integrantes

- Daniel Toro
- Arnold Cabrera

## Descripción

Aplicación de escritorio desarrollada en Java Swing para administrar programas académicos, estudiantes, docentes, materias, matrículas, usuarios y calificaciones. Utiliza PostgreSQL alojado en Neon y una arquitectura por capas que separa la presentación, la lógica de negocio y el acceso a datos.

## Objetivos

- Centralizar la gestión de información académica.
- Organizar materias y estudiantes por programa y semestre.
- Facilitar la matrícula de materias y la asignación de docentes.
- Gestionar calificaciones y conservar un historial de sus modificaciones.
- Controlar el acceso mediante roles y credenciales protegidas.

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java 17 | Lenguaje de programación |
| Swing | Interfaz gráfica |
| Maven | Dependencias, compilación y ejecución |
| PostgreSQL / Neon | Base de datos remota |
| JDBC 42.7.3 | Acceso a PostgreSQL |
| JUnit 5.10.2 | Pruebas unitarias |
| Mockito 5.11.0 | Simulación de dependencias en pruebas |
| Git y GitHub | Control de versiones y colaboración |

## Funcionalidades por rol

| Funcionalidad | Administrador | Administrativo | Profesor | Estudiante |
|---|---|---|---|---|
| Gestionar programas, docentes, estudiantes y materias | Sí | Sí | No | No |
| Gestionar usuarios | Sí | No | No | No |
| Matricular materias | Sí | Sí | No | Propias |
| Consultar materias asignadas | Sí | Sí | Propias | Matriculadas |
| Registrar y modificar notas | Sí | No | Materias asignadas | No |
| Consultar historial de calificaciones | Sí | No | No | No |
| Consultar calificaciones propias | — | — | — | Sí |
| Cambiar contraseña y cerrar sesión | Sí | Sí | Sí | Sí |

Los códigos de estudiantes y materias se generan automáticamente. Las cuentas nuevas utilizan nombres de usuario basados en el nombre, apellido y rol, con contraseñas provisionales.

Las materias disponibles se filtran por programa y semestre. El docente se obtiene de la materia asignada. Las notas se muestran en rojo si son inferiores a 3.0, amarillo desde 3.0 hasta menos de 4.0 y verde desde 4.0 hasta 5.0. Las notas pendientes se muestran de forma neutra.

## Arquitectura MVC + DAO + Servicio

```mermaid
flowchart TD
    V[Vista - Swing] --> C[Controlador]
    C --> S[Servicio]
    S --> D[DAO]
    D --> B[(PostgreSQL - Neon)]
    M[Modelo] -.-> V
    M -.-> C
    M -.-> S
    M -.-> D
```

La arquitectura general sigue el patrón anterior. El historial de calificaciones es una excepción en esta versión: su panel utiliza directamente el DAO especializado.

## Diagrama de clases del dominio

```mermaid
classDiagram
    class Programa {
        +int id
        +String nombre
        +int semestres
    }
    class Estudiante {
        +int id
        +String codigo
        +String nombres
        +String apellidos
        +String email
        +int programaId
        +int semestre
    }
    class Docente {
        +int id
        +String documento
        +String nombres
        +String apellidos
        +String email
    }
    class Materia {
        +int id
        +String codigo
        +String nombre
        +int creditos
        +int programaId
        +Integer docenteId
        +int semestre
    }
    class Matricula {
        +int id
        +int estudianteId
        +int materiaId
        +String periodo
        +Double nota
    }
    class Usuario {
        +int id
        +String nombreUsuario
        +String hashContrasena
        +Rol rol
        +Integer docenteId
        +Integer estudianteId
    }
    class Rol {
        <<enumeration>>
        ADMIN
        ADMINISTRATIVO
        PROFESOR
        ESTUDIANTE
    }
    Programa "1" -- "0..*" Estudiante : pertenece
    Programa "1" -- "0..*" Materia : contiene
    Docente "0..1" -- "0..*" Materia : imparte
    Estudiante "1" -- "0..*" Matricula : realiza
    Materia "1" -- "0..*" Matricula : incluye
    Usuario --> Rol
    Usuario "0..*" --> "0..1" Estudiante : vincula
    Usuario "0..*" --> "0..1" Docente : vincula
```

Diagrama simplificado de las clases de dominio; se omiten los atributos auxiliares utilizados para presentar nombres en las tablas.

## Modelo de base de datos

```mermaid
erDiagram
    PROGRAMA ||--o{ ESTUDIANTE : agrupa
    PROGRAMA ||--o{ MATERIA : contiene
    DOCENTE o|--o{ MATERIA : imparte
    ESTUDIANTE ||--o{ MATRICULA : realiza
    MATERIA ||--o{ MATRICULA : corresponde
    ESTUDIANTE o|--o{ USUARIO : vincula
    DOCENTE o|--o{ USUARIO : vincula
    MATRICULA ||..o{ HISTORIAL_CALIFICACION : referencia_logica
    PROGRAMA {
        int id PK
        varchar nombre
        int semestres
    }
    ESTUDIANTE {
        int id PK
        varchar codigo
        int programa_id FK
        int semestre
    }
    DOCENTE {
        int id PK
        varchar documento
        varchar email
    }
    MATERIA {
        int id PK
        varchar codigo
        int programa_id FK
        int docente_id FK
        int semestre
        int creditos
    }
    MATRICULA {
        int id PK
        int estudiante_id FK
        int materia_id FK
        varchar periodo
        numeric nota
    }
    USUARIO {
        int id PK
        varchar username
        varchar password_hash
        varchar rol
        int docente_id FK
        int estudiante_id FK
    }
    HISTORIAL_CALIFICACION {
        bigint id PK
        int matricula_id
        numeric nota_anterior
        numeric nota_nueva
        timestamp fecha
        text actor
    }
```

El historial almacena una referencia lógica a la matrícula y una copia de los datos relevantes para la auditoría; no declara una clave foránea hacia matrícula.

## Estructura del proyecto

```text
src/
├── main/
│   ├── java/co/edu/uniajc/academico/
│   │   ├── configuracion/
│   │   ├── controlador/
│   │   ├── dao/
│   │   │   └── implementacion/
│   │   ├── excepcion/
│   │   ├── modelo/
│   │   ├── servicio/
│   │   ├── utilidades/
│   │   ├── vista/
│   │   └── Aplicacion.java
│   └── resources/
└── test/java/co/edu/uniajc/academico/
sql/
pom.xml
.gitignore
README.md
```

## Funciones almacenadas

| Función | Propósito |
|---|---|
| `fn_listar_programas()` | Consultar los programas académicos. |
| `fn_listar_materias_por_programa(...)` | Consultar materias por programa. |
| `fn_promedio_estudiante(...)` | Calcular el promedio ponderado por créditos. |
| `validar_semestre_academico()` | Validar el semestre mediante triggers. |
| `registrar_historial_calificacion()` | Auditar modificaciones de notas mediante un trigger. |

La pantalla de calificaciones del estudiante muestra un promedio aritmético de las notas registradas, distinto del promedio ponderado disponible en SQL.

## Seguridad

- Autenticación y permisos según el rol.
- Contraseñas protegidas mediante SHA-512, sal aleatoria y 10 000 iteraciones.
- Configuración de conexión separada del código fuente.
- Registro del actor, fecha y valores anterior y nuevo al modificar notas.

No publicar contraseñas reales, archivos de configuración privados ni credenciales de prueba. Cambiar cualquier contraseña inicial antes de utilizar el sistema fuera de una demostración.

## Instalación y ejecución

### Requisitos

- JDK 17 o superior.
- Apache Maven 3.8 o superior.
- Una base PostgreSQL en Neon y conexión a Internet.

### 1. Clonar el repositorio

```bash
git clone https://github.com/Arnoldo1512/Sistema_Academico.git
cd Sistema_Academico
```

### 2. Preparar la base de datos

En una base nueva, ejecutar desde el SQL Editor de Neon los scripts de la carpeta `sql/`, en este orden:

1. `schema.sql`
2. `codigos_automaticos.sql`
3. `semestres_academicos.sql`
4. `historial_calificaciones.sql`
5. `datos_prueba.sql` (opcional, únicamente para demostraciones).

Si la base ya está configurada, aplicar únicamente las migraciones pendientes. No repetir la carga de prueba indiscriminadamente.

### 3. Configurar la conexión

Crear localmente `src/main/resources/config.properties` con los datos de la conexión:

```properties
db.url=jdbc:postgresql://HOST/BASE_DE_DATOS?sslmode=require
db.user=USUARIO
db.password=CONTRASENA
```

También se admite la variable de entorno `DB_PASSWORD` para la contraseña. El archivo real debe permanecer fuera del repositorio.

### 4. Compilar y ejecutar

```bash
mvn clean compile exec:java
```

## Pruebas unitarias

El proyecto incluye pruebas de validación, contraseñas, roles, autenticación, estudiantes y matrículas, mediante JUnit y Mockito.

```bash
mvn clean test
```

El resultado de las pruebas debe verificarse localmente antes de la entrega.

## Trabajo colaborativo

El equipo utiliza ramas independientes, commits y Pull Requests para integrar los cambios en `main`. El historial de GitHub permite consultar las contribuciones de cada integrante.

## Evidencias

Agregar capturas reales de la aplicación: inicio de sesión, panel administrativo, matrículas, registro de notas, historial y consulta de calificaciones del estudiante.
