# ENTREGA: Inventario TI + API REST + microservicio Spring Boot

## Ejecutar en este orden (Windows)

1. Supabase: comprueba que las tablas `productos`, `perfiles`, `movimientos` estén **guardadas** y con las claves foráneas configuradas. Ejecuta en SQL Editor **supabase/02_movimientos_y_seguridad.sql** (no pegues el script dos veces innecesariamente). Revisa que los usuarios administrador y operador tengan su perfil asociado.
2. Supabase Dashboard > Project Settings / API Keys: copia exclusivamente la **publishable key** (o `anon` pública de un proyecto heredado). Nunca copies `service_role` ni `secret` a Android o Git.
3. Android Studio: abre la raíz de este proyecto, no la carpeta `backend`. Edita `local.properties` (Android Studio normalmente lo crea):
   ```properties
   SUPABASE_URL=https://TU_PROYECTO.supabase.co/
   SUPABASE_PUBLISHABLE_KEY=TU_CLAVE_PUBLICA
   BACKEND_URL=http://10.0.2.2:8080/
   ```
4. Ejecuta **Spring Boot** abriendo `backend` como proyecto Maven con Java 17+. Establece las variables de entorno `SUPABASE_URL`, `SUPABASE_PUBLISHABLE_KEY` y corre `mvn spring-boot:run`. Visita `http://localhost:8080/api/health` desde el navegador.
5. Android Studio: Gradle Sync y Run en emulador. **No esperes conexión sin hacer los pasos anteriores.** Inicia sesión y pulsa Actualizar; crea, edita y registra un movimiento.
6. Prueba como operador. La API debe denegar POST/PATCH/DELETE aun si se intentan fuera de la interfaz.
7. Prueba la pestaña `API externa`: usa JSONPlaceholder en lugar de Supabase para mostrar la diferencia entre un servicio externo y nuestro Spring Boot.
8. Ejecuta las pruebas `mvn test` en `backend` y `gradlew.bat testDebugUnitTest` en Android.
9. En Android Studio genera **APK firmado** (Build > Generate Signed Bundle / APK > APK). La firma no se incluye aquí: debes crearla y resguardarla tú.
10. Sube los cambios a GitHub y documenta contribuciones y tablero Trello.

## Importante para defensa
- Componente local original Room: sigue accesible como respaldo desde el enlace en login.
- Módulo remoto: pantallas Compose -> ViewModel -> Repository -> Retrofit -> Controller Spring Boot -> Supabase REST -> PostgreSQL con RLS.
- Auth: Retrofit llama directamente a Supabase Auth; PostgREST valida JWT reenviado por el microservicio.
- Registro de movimientos: RPC de PostgreSQL bloquea producto, actualiza stock y registra movimiento atómicamente.
- La tabla `movimientos` está diseñada para preservar historial. El borrado físico de producto con movimientos dará error por FK. Explica esta decisión o implementa un campo `activo`.
- En dispositivos físicos debes configurar el backend con una URL accesible (idealmente HTTPS). `10.0.2.2` funciona solo desde emulador Android.
- No se ha compilado aquí: sin SDK Android/Maven ni credenciales, hay que validar en el PC.
