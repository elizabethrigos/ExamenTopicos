# SENTIR — App Android

App de centros de acopio hecha con Kotlin y Jetpack Compose (Material 3). Consume las APIs de SENTIR con Retrofit a través del API Gateway.

- **minSdk 28** (Android 9 Pie), compileSdk y targetSdk 35.
- Interfaz armada con `Row`, `Column`, `Box`, `Text`, `Button` y `OutlinedTextField`. No usa `Scaffold`, `NavigationBar` ni `Card`: el encabezado, la barra inferior y las tarjetas están hechos a mano para seguir el diseño.
- URL base: `https://sentir-gateway.onrender.com/` (en `app/build.gradle.kts`, campo `API_BASE_URL`).

## Abrir y ejecutar

1. Android Studio → **Open** → carpeta `SENTIR`.
2. Esperar la sincronización de Gradle (descarga las dependencias).
3. Ejecutar en un emulador o teléfono con Android 9 o superior.

Los servicios están en Render con el plan gratuito. Si llevan un rato sin uso, la primera petición puede tardar cerca de un minuto. Por eso los tiempos de espera de OkHttp están en 60–90 s y las pantallas de carga lo avisan.

## Pantallas

**Acceso:** inicio de sesión (correo y contraseña) y registro de donantes. Según el rol del token entra al flujo del administrador o al del donante. El superadministrador no tiene flujo en esta app.

**Administrador del centro (las 12 pantallas del diseño):** Inicio, Perfil del centro, Editar perfil, Recursos recibidos, Detalle de recepción, Inventario, Ajustar inventario, Recursos faltantes, Registrar entrega (pasos 1 y 2), Entrega registrada y Actividad del centro.

**Donante:** centros por departamento, detalle del centro con lo que le falta, formulario de donación con comprobante, mis donaciones con su detalle y perfil.

## Estructura

```
app/src/main/java/co/sentir/app/
├── MainActivity.kt          Elige el flujo según la sesión
├── SentirApp.kt             Crea la sesión y el repositorio
├── data/
│   ├── model/Modelos.kt     DTOs según los esquemas OpenAPI
│   ├── remote/SentirApi.kt  Endpoints Retrofit
│   ├── remote/Red.kt        OkHttp, token JWT y manejo del 401
│   ├── SesionManager.kt     Token y usuario en SharedPreferences
│   └── SentirRepositorio.kt Llamadas y mensajes de error
└── ui/
    ├── theme/Tema.kt        Colores tomados del diseño
    ├── components/          Encabezado, barra inferior, tarjetas, campos…
    ├── auth/                Login y registro
    ├── admin/               Flujo del administrador
    ├── donante/             Flujo del donante
    ├── Navegacion.kt        Rutas de cada flujo
    └── Formato.kt           Fechas, unidades y textos en español
```

## Endpoints usados

| Pantalla | Endpoint |
|---|---|
| Login / registro | `POST /auth/login`, `POST /auth/registro` |
| Centro del admin | `GET /centros?id_admin=` |
| Inicio, Actividad | `GET /centros/{id}/resumen?mes=`, `GET /centros/{id}/actividad` |
| Perfil / Editar | `GET /centros/{id}`, `PUT /centros/{id}` |
| Recursos recibidos | `GET /donaciones?centro=&mes=&page=&size=3`, `GET /donaciones/{id}` |
| Inventario / Ajustar | `GET /centros/{id}/inventario`, `POST /centros/{id}/ajustes`, `GET /recursos` |
| Faltantes | `GET /centros/{id}/faltantes` |
| Registrar entrega | `POST /entregas` |
| Donante | `GET /centros?departamento=`, `POST /donaciones`, `GET /donaciones?donante=`, `GET /usuarios/me` |
