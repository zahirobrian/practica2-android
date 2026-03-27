# Práctica 2 — Aplicación CRUD con Autenticación REST

---

## Portada

| Campo | Datos |
|---|---|
| **Nombres** | Bernal Ramírez Brian Ricardo / Saavedra Mata Karla Sofía |
| **Boletas** | 2023630387 / 2019300048 |
| **Asignatura** | Desarrollo de Aplicaciones Móviles Nativas |
| **Profesor** | Gabriel Hurtado Avilés |
| **Fecha de entrega** | 27 de marzo de 2026 |

---

## Introducción

El presente proyecto corresponde a la segunda práctica del curso de Desarrollo de Aplicaciones Móviles Nativas. El objetivo principal fue construir una aplicación Android funcional que se comunique con un servicio REST dockerizado, implementando operaciones CRUD completas sobre un recurso de tareas (To-Do), así como un sistema de autenticación seguro basado en JWT y cifrado de contraseñas con bcrypt.

### Lógica general del sistema

El sistema se compone de dos partes:

**Backend (Node.js + Express + Docker):**  
El servidor expone una API REST que gestiona dos recursos: autenticación de usuarios y tareas. Las contraseñas se almacenan encriptadas con `bcryptjs` mediante un salt de 10 rondas. Al iniciar sesión, el servidor genera un JSON Web Token (JWT) firmado con una clave secreta, con expiración de 2 horas. Todos los endpoints de tareas están protegidos por un middleware que valida el token antes de permitir el acceso. El backend se empaqueta y ejecuta mediante Docker Compose, lo que facilita su despliegue sin necesidad de instalar dependencias manualmente.

**Aplicación Android (Kotlin + Retrofit):**  
La app móvil se conecta al backend mediante la biblioteca Retrofit, que traduce las peticiones HTTP en llamadas a funciones Kotlin. Al iniciar sesión exitosamente, el token JWT se persiste localmente en `SharedPreferences` mediante la clase `SessionManager`, de modo que el usuario no necesita autenticarse cada vez que abre la app. La navegación entre pantallas (Login, Registro, Tareas) se gestiona mediante `Intent`. Las operaciones de red se ejecutan en coroutines dentro del `lifecycleScope` de cada Activity para no bloquear el hilo principal de la interfaz.

---

## Desarrollo

### Arquitectura del proyecto

```
practica2-android/
├── backend/
│   ├── server.js          # Lógica del servidor REST
│   ├── package.json       # Dependencias Node.js
│   ├── Dockerfile         # Imagen Docker del backend
│   └── docker-compose.yml # Orquestación del contenedor
└── Practica22/            # Proyecto Android
    └── app/src/main/java/com/example/practica2/
        ├── ApiService.kt       # Modelos y cliente Retrofit
        ├── SessionManager.kt   # Manejo de sesión con JWT
        ├── MainActivity.kt     # Pantalla de bienvenida
        ├── LoginActivity.kt    # Pantalla de inicio de sesión
        ├── RegisterActivity.kt # Pantalla de registro
        ├── TasksActivity.kt    # Pantalla CRUD de tareas
        └── TaskAdapter.kt      # Adaptador del RecyclerView
```

### Endpoints del backend

| Método | Endpoint | Descripción | Auth |
|---|---|---|---|
| POST | `/auth/register` | Registro de usuario (contraseña encriptada) | No |
| POST | `/auth/login` | Login, devuelve JWT | No |
| GET | `/tasks` | Obtener todas las tareas del usuario | JWT |
| POST | `/tasks` | Crear nueva tarea | JWT |
| PUT | `/tasks/:id` | Actualizar tarea existente | JWT |
| DELETE | `/tasks/:id` | Eliminar tarea | JWT |

### Capturas de pantalla

#### Pantalla principal — Menú de navegación
![Pantalla principal con botones Iniciar Sesión y Registrarse](screenshots/main.png)

#### Docker corriendo correctamente
![Terminal mostrando Backend corriendo en puerto 3000](screenshots/docker.png)

#### Pantalla de registro
![Pantalla de registro con botón Crear Cuenta](screenshots/register.png)

#### Pantalla de inicio de sesión
![Pantalla de login con campos usuario y contraseña](screenshots/login.png)

#### Pantalla de tareas — Creando una tarea
![Pantalla Mis Tareas con formulario para agregar tarea](screenshots/task_create.png)

#### Pantalla de tareas — Tarea creada y listada
![Tarea "Dar de comer a los gatos" visible en la lista con botones Editar y Borrar](screenshots/task_list.png)

#### Diálogo de edición de tarea
![Diálogo modal para editar título y descripción de la tarea](screenshots/task_edit.png)

---

## Conclusiones

El desarrollo de esta práctica representó un ejercicio integral que abarcó desde la configuración de infraestructura hasta la implementación de una interfaz móvil funcional. Los principales retos y logros fueron:

**Retos:**
- La configuración de Docker fue uno de los puntos más desafiantes para el equipo, ya que ninguno contaba con experiencia previa en contenedores. Fue necesario comprender conceptos como `Dockerfile`, `docker-compose` y la forma en que el emulador de Android accede al host mediante la IP especial `10.0.2.2`.
- La sincronización entre los archivos `build.gradle.kts` de la nueva sintaxis de Android Studio y las dependencias de Retrofit requirió ajustes, particularmente el cambio de `enabled` a `enable` en la configuración de `viewBinding`.
- La gestión de conflictos en Git al trabajar en equipo con un repositorio compartido requirió el uso de `git pull --allow-unrelated-histories` para resolver divergencias en el historial.

**Logros:**
- Se implementó exitosamente un sistema de autenticación con contraseñas encriptadas mediante bcrypt y sesiones basadas en JWT, cumpliendo con los requisitos de seguridad de la práctica.
- La aplicación Android consume correctamente todos los endpoints REST, incluyendo las cuatro operaciones CRUD sobre tareas.
- El backend fue dockerizado y puede levantarse con un único comando (`docker-compose up --build`), facilitando el despliegue en cualquier equipo del equipo de desarrollo.
- La arquitectura elegida (Node.js + Kotlin + Retrofit) resultó ligera, rápida de implementar y perfectamente funcional para los objetivos de la práctica.

---

## Bibliografía

Fielding, R. T. (2000). *Architectural styles and the design of network-based software architectures* (Doctoral dissertation). University of California, Irvine. https://ics.uci.edu/~fielding/pubs/dissertation/rest_arch_style.htm

Jones, M., Bradley, J., & Sakimura, N. (2015). *JSON Web Token (JWT)* (RFC 7519). Internet Engineering Task Force. https://datatracker.ietf.org/doc/html/rfc7519

bcrypt.js contributors. (2023). *bcryptjs — Optimized bcrypt in JavaScript*. npm. https://www.npmjs.com/package/bcryptjs

Docker Inc. (2024). *Docker documentation: Get started*. https://docs.docker.com/get-started/

Square, Inc. (2023). *Retrofit — A type-safe HTTP client for Android and Java*. https://square.github.io/retrofit/

Google Developers. (2024). *Android Kotlin fundamentals*. Android Developers. https://developer.android.com/courses/kotlin-fundamentals/overview

Express.js contributors. (2024). *Express — Fast, unopinionated, minimalist web framework for Node.js*. https://expressjs.com/
