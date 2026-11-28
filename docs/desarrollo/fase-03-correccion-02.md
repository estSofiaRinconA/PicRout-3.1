# Fase 03 — Corrección 02 (candidata)

Base esperada: f6f75c2, rama fase/03-inteligencia-artificial. Conserva el diagnóstico SUPABASE_ERROR de ese commit; no sustituye supabase.js ni PROJECT_STATE.md.

## Cambios
- Acción visible en cada tarjeta diaria; bloqueada antes del inicio y tras vencimiento. El estado completado conserva acceso al resultado.
- Contador basado en hora del servidor y reloj monotónico; consulta del estado cada 15 segundos mientras la pantalla está abierta (sin peticiones de evaluación automáticas). Los permisos y plazos siguen siendo validados por servidor.
- La captura permanece en memoria durante un error de envío, hasta una respuesta exitosa o salida de pantalla. No se persiste una foto localmente.
- Recuperación del estado tras error de envío de foto o generación de cuestionario.
- Diagnóstico VERIFICATION_STAGE con fase y estado HTTP exclusivamente, sin datos de usuario, foto, prompt ni credenciales. No altera autorización, privacidad ni reglas SQL.
- Cinco pruebas nuevas con dependencias simuladas, sin solicitudes externas.

## Validación
68 pruebas sin HTTP ejecutadas correctamente (63 anteriores + 5 nuevas). Total previsto: 72 si pasan las cuatro HTTP existentes. No fue posible instalar dependencias offline (ENOTCACHED). Android no compilado en este entorno. ERR-007 y ERR-008 no se consideran resueltas: el fallo real no fue reproducido. ERR-006 pendiente de comprobar en dispositivo. No se necesita migración para este parche.

## Pruebas pendientes
Ejecutar npm ci, npm test, npm run check, npm audit, y :app:assembleDebug. Comprobar botón visible antes del inicio, contador y disponibilidad, conservación de foto en fallo simulado, recuperación del estado y resultados de las cinco pruebas nuevas. Mantener las 19 comprobaciones de corrección 01 y registrar las 25 verificaciones funcionales pendientes cuando exista un entorno autorizado de prueba. No cerrar fase 03 hasta completar validaciones.
