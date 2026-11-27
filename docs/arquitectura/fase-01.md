# Arquitectura fase 01
```mermaid
flowchart TD
 A[Android Compose] -->|HTTPS JSON| B[Express en Render]
 B -->|Auth REST| C[Supabase Auth]
 B -->|PostgREST JWT usuario| D[profiles con RLS]
 C -->|trigger alta| D
```
Un repositorio, dos proyectos. Kotlin, ViewModel, Retrofit, OkHttp; estado de sesión cifrado con AES-GCM y Android Keystore. Backend sin contraseña almacenada y sin service role. El cierre revoca el refresh token de la sesión; un JWT emitido puede seguir válido hasta expirar. Recuperación usa OTP de Supabase y actualización con sesión de recuperación; no devuelve ese token a Android.

Referencias revisadas: PicRout-2.0-main/backend/server.js (health y puerto; adaptado a Express y 0.0.0.0); PicRout-main/backend/App/routers/auth.py y schemas/auth.py (flujos), backend/functions/supabase_auth.py (validación remota), frontend/views/auth_view.py y profile_view.py (referencia de formularios, sin reutilizar métricas ficticias). No se trasladan credenciales, usuarios, Python ni dependencias antiguas. Logo vectorial conceptual basado en planeta y check; no es el arte original exacto.
