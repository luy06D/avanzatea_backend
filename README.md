# AvanzaTEA

AvanzaTEA es una aplicación web para organizar el acompañamiento de personas con trastorno del espectro autista (TEA). Permite gestionar cuentas y perfiles de pacientes, familiares y especialistas, preparar rutinas con actividades y pictogramas, y hacer seguimiento de metas.

- `backend/` contiene la API REST en Java 21 con Spring Boot, Spring Data JPA y MySQL.
- `frontend/` contiene la interfaz en HTML, CSS y JavaScript con Bootstrap y Vite.

## Requisitos

- JDK 21.
- Node.js 20.19 o posterior dentro de la serie 20, o Node.js 22.12 o posterior, con npm.
- MySQL en ejecución y una cuenta con permisos para crear o utilizar la base de datos `avanza_tea`.
- Conexión a internet para descargar Maven y las dependencias en la primera ejecución.

## Arrancar en local

Abre dos terminales en la raíz del repositorio, la carpeta que contiene `backend/` y `frontend/`. Los comandos de los ejemplos usan PowerShell.

### 1. Iniciar el backend

La configuración del proyecto apunta a MySQL en `localhost:3306`. Si la cuenta tiene permiso para crear bases de datos, la conexión crea `avanza_tea` al primer arranque. Si la base ya existe, basta con que la cuenta tenga permisos para operar sobre ella y actualizar el esquema.

En la primera terminal, configura las credenciales de tu MySQL y arranca la API.

```powershell
cd backend
$env:SPRING_DATASOURCE_USERNAME = 'tu_usuario_mysql'
$env:SPRING_DATASOURCE_PASSWORD = 'tu_contrasena_mysql'
.\mvnw.cmd spring-boot:run
```

Reemplaza los valores de ejemplo por tus credenciales. Si tu servidor usa otro host o puerto, configura también `SPRING_DATASOURCE_URL` con la URL JDBC correspondiente. En Linux o macOS, define las mismas variables con `export` y ejecuta `sh ./mvnw spring-boot:run` desde `backend/`.

La API queda disponible en `http://localhost:8080`.

### 2. Iniciar el frontend

En la segunda terminal, instala las dependencias del archivo de bloqueo y arranca Vite.

```powershell
cd frontend
npm.cmd ci
npm.cmd run dev
```

En Linux o macOS, usa `npm ci` y `npm run dev`.

Abre la dirección que Vite muestra en la terminal, normalmente [http://localhost:5173](http://localhost:5173). Desde la interfaz puedes crear una cuenta e iniciar sesión. Vite reenvía las peticiones de `/api` al backend en el puerto 8080. Si cambias la dirección de la API, define `AVANZA_API_TARGET` en `frontend/.env.local` y reinicia Vite.
