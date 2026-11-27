# Decisiones fase 01
- No migrar usuarios previos. REST nativo de Supabase desde Node para minimizar dependencias; clave anon JWT y RLS.
- OTP de seis dígitos por correo; requiere plantilla de recuperación y destinatario autorizado por SMTP de Supabase. Confirmación de correo se mantiene activa si es viable.
- Gradle 8.9, AGP 8.7.3, Kotlin 2.0.21, SDK 35, min 26, JDK 17/21. Versiones iniciales fijas, compilación pendiente.
- No incluir lockfile ficticio: generar con npm install y registrar antes de Render. Wrapper generado con distribución oficial y SHA256 en el equipo.
- IA no incluida hasta fase 03; no se incluye selector manual ni datos ficticios.

Referencias oficiales: https://supabase.com/docs/guides/auth/auth-email-templates ; https://supabase.com/docs/guides/auth/auth-smtp ; https://render.com/docs/deploy-node-express-app ; https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler .
