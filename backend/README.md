# Microservicio inventario-api (Spring Boot)

Endpoints propios: `GET /api/health`, `GET/POST /api/productos`, `PATCH/DELETE /api/productos/{id}`, `GET/POST /api/movimientos`.

El microservicio tiene **Controller → Gateway (Service)** y se comunica por HTTPS con PostgREST de Supabase. No utiliza la clave `service_role`: reenvía el JWT del usuario a Supabase, que aplica RLS. Persiste remotamente en PostgreSQL de Supabase.

## Preparación
1. Ejecutar `supabase/02_movimientos_y_seguridad.sql` en Supabase SQL Editor.
2. Definir variables de entorno `SUPABASE_URL` (https://...supabase.co) y `SUPABASE_PUBLISHABLE_KEY` (publishable/anon pública, **no secret**).
3. Abrir carpeta `backend` en IntelliJ o VS Code. Con Java 17+ y Maven: `mvn spring-boot:run`.
4. Verificar `http://localhost:8080/api/health`.
5. Emulador Android usa `http://10.0.2.2:8080/`; dispositivo físico usa IP LAN del PC.

**Seguridad:** no expongas esta API a internet sin TLS, controles de abuso y validación adicional de credenciales. La autorización y persistencia de productos dependen de JWT y RLS. Las claves públicas no sustituyen a los tokens de usuario.

## Tests
`mvn test` ejecuta pruebas sin necesitar Supabase.
