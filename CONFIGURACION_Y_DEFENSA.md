# Inventario TI - Entrega integración

## Configuración obligatoria
- **Supabase**: proyecto con `public.productos`, `public.perfiles`, `public.movimientos`, políticas RLS de productos y perfiles ya creadas.
- Ejecuta `supabase/02_movimientos_y_seguridad.sql` UNA vez para habilitar RPC de movimientos y restricciones.
- En **Android** copia `local.properties.ejemplo` a `local.properties` y agrega `sdk.dir` (normalmente Android Studio lo crea), SUPABASE_URL, SUPABASE_PUBLISHABLE_KEY y BACKEND_URL. NO compartas claves secretas.
- En **backend** define las variables de entorno SUPABASE_URL y SUPABASE_PUBLISHABLE_KEY e inicia `mvn spring-boot:run` (Java 17+). Revisa GET `http://localhost:8080/api/health`.
- En Android Studio abre la raíz del proyecto, Gradle Sync y Run. Inicia sesión con un usuario creado en Supabase Authentication que tenga perfil y rol.
- Si usas emulador, BACKEND_URL=http://10.0.2.2:8080/. Si usas celular físico, cambia por la IP LAN del PC y configura conectividad.
- La pantalla inicial es **Inventario remoto**, con enlace a la versión Room original (respaldo).

## Defensa en 15 minutos
1. Ejecutar app, login (Auth de Supabase), GET productos.
2. Administrador crea un producto, edita, intenta borrar. Si tiene movimientos, la FK protege el historial e impide el borrado físico.
3. Operador: intenta CRUD solo con permisos de lectura; registra entrada o salida mediante POST /api/movimientos, que llama al RPC atómico.
4. En pestaña API externa, mostrar los posts de JSONPlaceholder con Retrofit.
5. Explicar flujo: **Compose → ViewModel → Repository → Retrofit → Spring Boot Controller → Gateway → Supabase REST → PostgreSQL/RLS**. Auth es Retrofit directo a Supabase Auth. JSONPlaceholder es servicio externo.
6. Ejecutar `mvn test` en backend y `./gradlew testDebugUnitTest` en app para pruebas locales.
7. **Generar APK firmado** en Android Studio: Build → Generate Signed Bundle / APK → APK → Create new keystore → elegir alias y contraseñas → release → Finish. Guardar keystore fuera de Git, documentar pasos y verificar el APK en el dispositivo.
8. Presentar commits GitHub y tablero Trello. Practicar cambio simple de texto/validación y reejecución.

## Limitaciones pendientes antes de defender
- No se puede garantizar compilación ni APK desde este entorno: falta Android SDK y servicios Supabase configurados por el usuario.
- No se ha ejecutado backend real ni HTTP end-to-end con credenciales.
- La sesión se mantiene en memoria (se pierde al cerrar la app); para producción usar almacenamiento cifrado y renovación de tokens.
- La política INSERT/UPDATE/DELETE de productos se basa en la función privada creada durante la configuración anterior.
- La eliminación física de productos con movimientos se bloquea por FK: si necesitas eliminarlos, implementar borrado lógico antes de la defensa.
- El acceso de la API con `usesCleartextTraffic=true` es solo desarrollo HTTP local, no publicación segura. Para producción, usar HTTPS y configuración específica de seguridad de red.
