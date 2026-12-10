# Tarea 3 - Avistamiento de Aves

## ¿De qué se trata esta entrega?

Para la Tarea 3 complementé lo que ya venía armando en la Tarea 2. La idea principal de esta entrega fue sumar la pantalla de **Estadísticas con gráficos interactivos** y la opción de **dejar y ver comentarios en los avistamientos** usando llamadas asíncronas (`fetch`) para que todo cargue fluido sin recargar la página.

---

## Lo que se implementó

### 1. Pantalla de Estadísticas (`/estadisticas`)
Armé una nueva vista en Flask que consulta los datos en el servidor y los envía a la página vía JSON para dibujar 3 gráficos:
* **Gráfico de líneas:** Muestra cuántos avistamientos se han hecho por cada día.
* **Gráfico de torta:** Muestra el total de avistamientos divididos por tipo de ave.
* **Gráfico de barras:** Muestra la cantidad de voluntarios registrados por cada comuna.
* **Navegación:** Al final agregué un botón/enlace para volver directo a la portada (`index.html`).

### 2. Sistema de Comentarios en Avistamientos
Dentro de la vista de detalle de un avistamiento (`/avistamiento/<id>`):
* **Lista de comentarios:** Al entrar a la página se cargan dinámicamente con un `fetch` a la API (`/api/avistamiento/<id>/comentarios`). Muestra la fecha, el nombre del comentarista y lo que escribió.
* **Formulario de comentario:** Se pueden enviar nuevos comentarios por `POST` usando `fetch`.
    * **Validación en el cliente:** Se revisa en JS que el nombre tenga entre 3 y 50 caracteres y el texto al menos 5 caracteres.
    * **Validación en el servidor:** En `app.py` se vuelve a validar por seguridad antes de guardar en la base de datos. Si algo falla, la página le avisa al usuario sin borrarle el formulario ni refrescar la pantalla.

---

## Decisiones que tomé en el código

* **Uso de Flask-SQLAlchemy:**  
  Como en la Tarea 2 venía trabajando con SQLAlchemy, mantuve esa misma línea para la tabla `comentario` y para hacer las consultas de agregación (`group_by` y `count`) de los gráficos. Hace que el código en Python quede súper ordenado y seguro.

* **Respuestas de la API (`make_response`):**  
  Para responder las peticiones AJAX/fetch usé `make_response` configurando los encabezados `Content-Type: application/json` y `Cache-Control: no-cache`. Traté de basarme en la estructura y los ejemplos vistos en el material del ramo.

* **Uso de `fetch` nativo de JavaScript:**  
  Utilice `fetch` directamente en vez de librerías extra, porque me comentaron que es la forma estándar de trabajar AJAX ahora, no recarga la página y me permite actualizar partes específicas del sitio manipulando el DOM con `document.getElementById` e `innerHTML`.

* **Elección de Highcharts para los gráficos:**  
  Elegí **Highcharts** integrada por CDN porque es una de las bibliotecas vistas en el ramo, es fácil de configurar y responde perfecto a los datos JSON que le mando desde Flask.

---

## ¿Cómo probar el proyecto?

1. **Crear la tabla en MySQL:**  
   Asegurar de entrar a la base de datos `tarea2` e insertar la tabla `comentario`:
   ```sql
   USE tarea2;

   CREATE TABLE IF NOT EXISTS comentario (
       id INT AUTO_INCREMENT PRIMARY KEY,
       avistamiento_id INT NOT NULL,
       nombre VARCHAR(50) NOT NULL,
       texto TEXT NOT NULL,
       fecha DATETIME DEFAULT CURRENT_TIMESTAMP,
       FOREIGN KEY (avistamiento_id) REFERENCES avistamiento(id) ON DELETE CASCADE
   );
   ```
    Para mostrar que va por buen camino colocar: 
    ```sql
   SHOW TABLES;
   ```

2. **Ejecutar en la terminal:**
   ```python
    python app.py
    ```
   
3. **Ingresar al link que se encuentra en la terminal**


# Tarea 4 - Buscador y Evaluación de Avistamientos

Para esta tarea migré la funcionalidad de búsqueda y evaluación de avistamientos a **Java 17 con Spring Boot (v3.3.5)** y **Spring Data JPA**, manteniendo la base de datos `tarea2` en MySQL que venía trabajando de entregas anteriores.

## Decisiones de implementación y arquitectura

1. **Separación entre vista y API REST:**
    - Creé `VistaController` para servir la interfaz principal en las rutas `/` y `/buscador` usando la plantilla `templates/buscador.html` (renombrando el `index.html` anterior a `index_tarea3.html` para conservarlo sin que interfiera con la portada).
    - Implementé `AvistamientoApiController` (`@RestController`) con dos endpoints JSON bajo `/api/avistamientos`:
        - `GET /api/avistamientos/buscar?q=...`: busca coincidencias parciales (sin importar mayúsculas o minúsculas) por nombre de ave, nombre de voluntario o nombre de comuna, ordenado desde el avistamiento más reciente.
        - `POST /api/avistamientos/{id}/evaluar`: recibe una nota entera entre 1 y 7, la guarda en la tabla `nota` y devuelve el promedio actualizado redondeado a un decimal.

2. **Alineación con el esquema real de MySQL (`tarea2`):**
    - Al mapear las entidades JPA (`Avistamiento`, `Ave`, `Comuna`, `Voluntario`, `Nota`), ajusté las relaciones según las columnas reales de la base de datos: la fecha en `avistamiento` corresponde a `fecha_hora` y la llave foránea `comuna_id` está asociada directamente a `voluntario`. Por eso las consultas JPQL hacen `JOIN` desde `avistamiento` hacia `voluntario` y luego hacia `comuna`.
    

3. **Interfaz asíncrona sin recargar la página:**
    - La vista `buscador.html` tiene un único campo de texto (`<input type="text">`) que escucha el evento `input` en `static/js/buscador.js`.
    - Cuando llegan resultados desde `fetch`, se construye la tabla dinámicamente y se resaltan con `<mark>` las letras que coinciden con lo escrito, escapando caracteres especiales para evitar inyección de HTML. Si no hay coincidencias, se oculta la tabla y se muestra un aviso.
    - Al hacer clic en **Evaluar**, se abre un modal con opciones enteras del `1` al `7`. Se valida tanto en el navegador como en el servidor que la nota sea un entero válido en ese rango, y al guardar se actualiza solo el cuadro del promedio de esa fila en tiempo real.

## Cómo ejecutar el proyecto

1. Tener MySQL corriendo con la base de datos `tarea2` y haber ejecutado el script `sql/tabla-nota.sql`.
2. Configurar usuario y contraseña de MySQL en `src/main/resources/application.properties`.
3. Ejecutar la clase principal `Tarea4Application.java` y abrir `http://localhost:8080/buscador` en el navegador.

# Tarea 5 – Administración de Registros, Log y Estadísticas

**Tecnologías:** Java 17, Spring Boot 3.3.5, Spring Data JPA (Hibernate), Thymeleaf, Spring Security, MySQL 8, Highcharts

La tarea extiende el proyecto Spring Boot de la Tarea 4 (buscador y evaluación de avistamientos de aves). Agrega tres funcionalidades nuevas sobre la misma base de datos `tarea2`:

1. **`/admin-registros`**: galería de fotos y videos de los avistamientos. El administrador puede eliminar un registro indicando un motivo. Requiere usuario administrador.
2. **`/mensajes-log`**: tabla con el historial de eliminaciones (tabla `log`). Requiere usuario administrador o auditor.
3. **`/estadisticas-registros`**: gráfico con la cantidad de registros vigentes y eliminados. Es público.

---

## Requisitos para ejecutar

| Requisito | Versión usada |
|---|---|
| Java (JDK) | 17 o superior (probado también con Java 25) |
| Maven | el que trae IntelliJ IDEA |
| MySQL Server | 8.0 |
| IDE recomendado | IntelliJ IDEA |
| Navegador | cualquiera moderno (Chrome, Firefox, Edge) |

Se necesita conexión a internet la primera vez, para que Maven descargue las dependencias. La página de estadísticas también carga Highcharts desde su CDN.

---

## Base de datos

### Base de datos de las tareas anteriores

El proyecto usa la base de datos **`tarea2`**, con el usuario **`cc5002`**. Si se parte desde cero, hay que crearla ejecutando los scripts de la carpeta `sql/` en este orden:

1. `tarea2.sql`: crea la base de datos y sus tablas.
2. `region-comuna.sql`: inserta las regiones y comunas.
3. `aves.sql`: inserta las aves.
4. `tabla-comentario.sql` y `tabla-nota.sql`: tablas de las Tareas 3 y 4.

Los datos de conexión están en `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tarea2?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true
spring.datasource.username=cc5002
spring.datasource.password=programacionweb
```

### Modificaciones de la Tarea 5

El enunciado entrega el script **`sql/modificaciones-base-datos.sql`**. Este script:

- agrega la columna **`eliminado`** (TINYINT, valor por defecto `0`) a la tabla **`registro`**. `0` significa vigente y `1` significa eliminado;
- crea la tabla nueva **`log`**, con las columnas `id`, `fecha` y `mensaje`.

Se le agregó la línea `USE tarea2;` al inicio para que se aplique sobre la base de datos correcta.

**Cómo se ejecutó** (desde la terminal de IntelliJ, ubicada en la raíz del proyecto, en Windows):

```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u cc5002 -p
```

Dentro de MySQL:

```sql
source sql/modificaciones-base-datos.sql;
```

Si MySQL no encuentra el archivo, use la ruta absoluta con barras `/`. Por ejemplo: `source C:/Users/usuario/desarrollo_web_tarea2/sql/modificaciones-base-datos.sql;`

**Cómo verificar que quedó aplicado:**

```sql
USE tarea2;
SHOW TABLES;          -- debe aparecer la tabla "log"
DESCRIBE registro;    -- debe aparecer la columna "eliminado" con valor por defecto 0
```

El script se ejecuta **una sola vez**. Si se ejecuta de nuevo, MySQL avisa que la columna o la tabla ya existen, lo cual es esperable. Si el usuario `cc5002` no tiene permiso para usar `ALTER` o `CREATE`, ejecútelo conectado como `root`.

---

## Cómo ejecutar el proyecto

1. Clonar el repositorio y cambiarse a la rama de esta tarea.
2. Abrir la carpeta del proyecto en IntelliJ IDEA.
3. Aplicar el script de la sección 2.2 en MySQL.
4. En el panel **Maven**, presionar **Reload All Maven Projects** (las dos flechas en círculo) para descargar las dependencias, incluida Spring Security.
5. Ejecutar la clase `src/main/java/cl/uchile/cc5002/tarea4/Tarea4Application.java` con el botón ▶.
    - Hay que ejecutarla **desde la carpeta raíz del proyecto**, porque `application.properties` lee las plantillas desde `templates/` y los archivos estáticos desde `static/` con rutas relativas. IntelliJ lo hace así por defecto.
6. Cuando la consola muestre `Started Tarea4Application`, abrir **http://localhost:8080/buscador**. En el menú superior están los enlaces a las páginas nuevas.

---

## Usuarios y permisos

| Usuario | Contraseña | Roles | Puede entrar a |
|---|---|---|---|
| `cc5002` | `examen2026-2` | ADMIN, AUDITOR | `/admin-registros` y `/mensajes-log` |
| `auditor` | `log-auditor` | AUDITOR | solo `/mensajes-log` |

- `/estadisticas-registros`, el buscador y las demás páginas son **públicas**.
- Al entrar a una página protegida sin haber iniciado sesión, Spring Security muestra su formulario de login (`/login`). Después de iniciar sesión, devuelve al usuario a la página que pidió.
- Si `auditor` intenta entrar a `/admin-registros`, ve una página de **acceso denegado (403)**.
- El botón **"Cerrar sesión"** permite cambiar de usuario.

---

## Cómo probar el flujo completo

1. Abrir `http://localhost:8080/estadisticas-registros`. Se ve el gráfico sin pedir login.
2. Abrir `http://localhost:8080/admin-registros` e iniciar sesión como `cc5002` / `examen2026-2`.
3. Presionar **Eliminar** en una foto:
    - Con un motivo de menos de 5 caracteres, se muestra un error.
    - Con un motivo válido (5 a 200 caracteres), al presionar **Continuar eliminación** el registro desaparece de la galería y aparece un mensaje de éxito.
4. Abrir `/mensajes-log`. Aparece el mensaje `eliminado registro {id} por usuario admin, motivo: {motivo}`.
5. Volver a `/estadisticas-registros`. El contador de eliminados aumentó.
6. Cerrar sesión, entrar como `auditor` / `log-auditor` y comprobar que puede ver `/mensajes-log`, pero no `/admin-registros`.

---

## Qué se modificó y qué se agregó

### Archivos modificados

| Archivo | Cambio |
|---|---|
| `pom.xml` | Se agregaron las dependencias `spring-boot-starter-security` (login y roles) y `thymeleaf-extras-springsecurity6` (para mostrar el usuario conectado en las páginas). |
| `src/main/java/.../model/Voluntario.java` | Se agregó el campo `email` con su getter y setter, porque la galería muestra el email del voluntario. |
| `templates/buscador.html` | Se agregó un menú con enlaces a las páginas nuevas y la hoja de estilos `tarea5.css`. |
| `.gitignore` | Se agregó `target/` para no subir archivos compilados. |

### Archivos nuevos

| Archivo | Qué hace |
|---|---|
| `sql/modificaciones-base-datos.sql` | Script del enunciado: agrega la columna `eliminado` y crea la tabla `log`. |
| `src/main/java/.../config/SecurityConfig.java` | Configuración de Spring Security: usuarios en memoria con contraseñas cifradas con BCrypt, roles y reglas de acceso por URL. |
| `src/main/java/.../model/Registro.java` | Entidad JPA de la tabla `registro` (incluye `eliminado`). Su método `isVideo()` indica si el archivo es un video según su extensión. |
| `src/main/java/.../model/Log.java` | Entidad JPA de la tabla nueva `log`. |
| `src/main/java/.../repository/RegistroRepository.java` | Consultas: `listarVigentes()` (registros con `eliminado = 0`, del avistamiento más reciente al más antiguo) y `countByEliminado()` (totales para el gráfico). |
| `src/main/java/.../repository/LogRepository.java` | Consulta `findAllByOrderByFechaDescIdDesc()`: todos los mensajes, del más reciente al más antiguo. |
| `src/main/java/.../controller/Tarea5Controller.java` | Controlador con las tres URL y la acción `POST /admin-registros/eliminar`. |
| `templates/admin_registros.html` | Galería de fotos y videos con el botón Eliminar y el formulario del motivo. |
| `templates/mensajes_log.html` | Tabla con id, fecha y mensaje del log. |
| `templates/estadisticas_registros.html` | Gráfico de columnas en Highcharts (vigentes y eliminados). |
| `templates/error/403.html` | Página de acceso denegado. |
| `static/css/tarea5.css` | Estilos del menú, la galería, los botones y el gráfico. |
| `static/js/admin_registros.js` | Muestra el formulario del motivo al presionar Eliminar y valida su largo antes de enviarlo. |

---

## Decisiones

1. **Borrado lógico.** Al eliminar no se borra la fila ni el archivo. Se ejecuta `eliminado = 1` sobre el registro y se inserta una fila en `log` con el mensaje pedido por el enunciado. Ambas operaciones están en un método `@Transactional`: si una falla, no se guarda ninguna.
2. **La galería muestra solo los registros vigentes** (`eliminado = 0`), ordenados por la `fecha_hora` del avistamiento, del más reciente al más antiguo. Si hay empate, se ordena por id del registro. Un registro eliminado desaparece de la galería y pasa a contarse como "eliminado" en el gráfico.
3. **Validación del motivo en dos lugares.** El motivo debe tener entre 5 y 200 caracteres, sin contar los espacios al inicio y al final:
    - en el navegador, con `minlength`, `maxlength`, `required` y JavaScript;
    - en el servidor, en el controlador, por si alguien omite la validación del navegador.
4. **Fotos y videos.** Si el archivo termina en `.mp4`, `.webm`, `.ogg` o `.mov`, se muestra con `<video controls>`. En cualquier otro caso, con `<img>`.
5. **Usuarios en memoria.** Los dos usuarios que pide el enunciado se definen en `SecurityConfig` con `InMemoryUserDetailsManager`. No se guardan en la base de datos. Las contraseñas se cifran con BCrypt.
6. **Roles.** `cc5002` tiene los roles ADMIN y AUDITOR, y `auditor` tiene solo AUDITOR. Así, `/mensajes-log` exige el rol AUDITOR, que tienen ambos usuarios, y `/admin-registros` exige ADMIN.
7. **Login por defecto de Spring Security.** Se usa el formulario que genera Spring, que es la opción más simple, y no una página de login propia.
8. **Protección CSRF activada.** Spring Security la activa por defecto. Los formularios usan `th:action`, que agrega automáticamente el token oculto.
9. **Gráfico.** Los totales los calcula el servidor con `countByEliminado(0)` y `countByEliminado(1)`. Thymeleaf los inserta en el script de Highcharts con `th:inline="javascript"`.


---

## Estructura del Proyecto

```
desarrollo_web_tarea2/
├── pom.xml
├── README.md
├── sql/
│   └── modificaciones-base-datos.sql
├── src/main/
│   ├── java/cl/uchile/cc5002/tarea4/
│   │   ├── Tarea4Application.java
│   │   ├── config/SecurityConfig.java
│   │   ├── controller/Tarea5Controller.java
│   │   ├── model/   (Registro.java, Log.java, Voluntario.java, ...)
│   │   └── repository/   (RegistroRepository.java, LogRepository.java, ...)
│   └── resources/application.properties
├── templates/
│   ├── admin_registros.html
│   ├── mensajes_log.html
│   ├── estadisticas_registros.html
│   └── error/403.html
└── static/
    ├── css/tarea5.css
    ├── js/admin_registros.js
    └── uploads/   (fotos y videos de los avistamientos)
```