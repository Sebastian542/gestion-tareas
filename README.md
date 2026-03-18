# Gestión de Tareas - Prueba Técnica

Aplicación web Full Stack para gestionar tareas, construida con Java 17 + JAX-RS (Jersey) en el backend y Angular 17 en el frontend.

---

## Estructura del proyecto

```
proyecto/
├── backend/    → API REST en Java con JAX-RS y Oracle PL/SQL
└── frontend/   → SPA en Angular 17
```

---

## Backend

### Tecnologías
- Java 17
- JAX-RS con Jersey 3.1.3
- JDBC + Oracle OJDBC 23
- Apache Tomcat 10+ (Jakarta EE 10)
- Maven

### Configuración de base de datos

Editar el archivo `src/main/resources/aplicacion.properties`:

```properties
db.url=jdbc:oracle:thin:@localhost:1521/XEPDB1
db.usuario=tu_usuario
db.contrasena=tu_contrasena
```

### Preparar la base de datos Oracle

Ejecutar los scripts SQL en orden:

```
sql/01_crear_tabla_y_secuencia.sql   → Crea la tabla TASKS, secuencia y triggers
sql/02_paquete_task_pkg.sql          → Crea el paquete PL/SQL TASK_PKG
```

### Compilar y desplegar

```bash
mvn clean package
```

Copiar el archivo `target/gestion-tareas.war` en la carpeta `webapps` de Tomcat 10.

### Endpoints disponibles

| Método | Ruta                      | Descripción                    |
|--------|---------------------------|--------------------------------|
| GET    | /api/tareas               | Obtener todas las tareas       |
| GET    | /api/tareas/{id}          | Obtener una tarea por ID       |
| POST   | /api/tareas               | Crear una nueva tarea          |
| PUT    | /api/tareas/{id}          | Actualizar una tarea existente |
| DELETE | /api/tareas/{id}          | Eliminar una tarea por ID      |

### Estructura de clases

**`modelo/Tarea.java`**
POJO que mapea los campos de la tabla TASKS: id, titulo, descripcion, completada, creadaEn, actualizadaEn.

**`dao/TareaDAO.java`**
Capa de acceso a datos. Invoca los procedimientos del paquete TASK_PKG a través de CallableStatement de JDBC y mapea los ResultSet (SYS_REFCURSOR) a objetos Tarea.

**`servlet/TareaRecurso.java`**
Recurso JAX-RS. Expone todos los endpoints REST, delega la lógica al TareaDAO y devuelve respuestas envueltas en RespuestaApi.

**`servlet/AplicacionJaxRs.java`**
Clase de configuración que registra la aplicación JAX-RS en la ruta `/api`.

**`util/ConexionBD.java`**
Utilidad que carga el driver OJDBC y provee conexiones a Oracle leyendo la configuración desde `aplicacion.properties`.

**`util/FiltroCors.java`**
Filtro de Servlet que añade las cabeceras CORS necesarias para permitir las peticiones desde el frontend Angular.

**`util/RespuestaApi.java`**
Wrapper genérico para estandarizar todas las respuestas JSON de la API con campos: exito, mensaje y datos.

### Modelo de datos Oracle

```sql
TASKS (
  TASK_ID     NUMBER PK  -- auto-generado con SEQ_TASK_ID + trigger
  TITLE       VARCHAR2(100) NOT NULL
  DESCRIPTION VARCHAR2(4000)
  COMPLETED   NUMBER(1,0) DEFAULT 0
  CREATED_AT  TIMESTAMP DEFAULT SYSTIMESTAMP
  UPDATED_AT  TIMESTAMP  -- auto-actualizado con trigger TRG_TASKS_UPDATED_AT
)
```

### Paquete PL/SQL TASK_PKG

| Elemento              | Tipo        | Descripción                                               |
|-----------------------|-------------|-----------------------------------------------------------|
| GET_ALL_TASKS()       | FUNCTION    | Retorna SYS_REFCURSOR con todas las tareas                |
| GET_TASK_BY_ID(id)    | FUNCTION    | Retorna SYS_REFCURSOR con la tarea solicitada             |
| CREATE_TASK(...)      | PROCEDURE   | Inserta una tarea y retorna el ID generado (OUT)          |
| UPDATE_TASK(...)      | PROCEDURE   | Actualiza titulo, descripcion y completada de una tarea   |
| DELETE_TASK(id)       | PROCEDURE   | Elimina la tarea con el ID indicado                       |

---

## Frontend

### Tecnologías
- Angular 17 (standalone components)
- TypeScript 5.4
- RxJS 7.8
- SCSS

### Instalación y ejecución

```bash
cd frontend
npm install
ng serve
```

La aplicación estará disponible en `http://localhost:4200`.

Para cambiar la URL del backend, editar `src/environments/environment.ts`:

```typescript
export const entorno = {
  produccion: false,
  urlApi: 'http://localhost:8080/gestion-tareas/api'
};
```

### Estructura de archivos

```
src/app/
├── modelos/
│   └── tarea.model.ts              → Interfaces Tarea y RespuestaApi
├── servicios/
│   └── tarea.servicio.ts           → Servicio HTTP con métodos CRUD
├── componentes/
│   ├── lista-tareas/               → Listado con opciones editar/eliminar/toggle
│   └── formulario-tarea/          → Formulario reactivo para crear y editar
├── app.routes.ts                   → Definición de rutas
├── app.config.ts                   → Configuración de la aplicación
└── app.component.ts                → Componente raíz con router-outlet
```

### Componentes

**`ListaTareasComponent`**
Muestra todas las tareas en tarjetas. Cada tarjeta tiene un checkbox para marcar como completada, y botones para editar y eliminar. Refresca la lista automáticamente tras cada operación.

**`FormularioTareaComponent`**
Formulario reactivo reutilizable para crear y editar tareas. Detecta automáticamente el modo según la presencia del parámetro `id` en la ruta. Incluye validación de campos requeridos y longitud máxima con mensajes de error en pantalla.

### Servicio TareaServicio

| Método                        | Descripción                       |
|-------------------------------|-----------------------------------|
| obtenerTodas()                | GET /tareas                       |
| obtenerPorId(id)              | GET /tareas/{id}                  |
| crear(tarea)                  | POST /tareas                      |
| actualizar(id, tarea)         | PUT /tareas/{id}                  |
| eliminar(id)                  | DELETE /tareas/{id}               |

Todos los métodos retornan `Observable<T>` y manejan errores con `catchError` de RxJS.

### Rutas de la aplicación

| Ruta                 | Componente               | Descripción           |
|----------------------|--------------------------|-----------------------|
| /                    | redirige a /tareas       |                       |
| /tareas              | ListaTareasComponent     | Listado de tareas     |
| /tareas/nueva        | FormularioTareaComponent | Crear nueva tarea     |
| /tareas/editar/:id   | FormularioTareaComponent | Editar tarea por ID   |

---
