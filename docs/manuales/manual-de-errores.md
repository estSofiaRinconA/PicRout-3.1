# PicRout 3.1 — Manual de errores e incidencias
Base: fase-05-aprobada · 1 de diciembre de 2026.
Registro histórico y guía de mantenimiento. Las verificaciones son resultados reportados por el equipo, no pruebas nuevas.

## 1. Infraestructura y autenticación
Fase 01 · 26 de noviembre de 2026. Las tres incidencias constan como resueltas en PROJECT_STATE.md. No se conservan sus mensajes originales ni una causa raíz detallada.

### ERR-001 | Entorno Java
- **Contexto:** Compilación y configuración de Android.
- **Causa / evidencia:** El registro confirma la solución con Java 21; no identifica la excepción original.
- **Solución y diagnóstico:** Se utilizó Temurin 21.0.13.1 LTS. Para diagnosticar una recurrencia, comprobar java -version y, desde frontend, gradlew.bat --version; revisar el Gradle JDK de Android Studio.
- **Validación / estado:** Compilación Android exitosa y 22/22 pruebas funcionales de fase 01.

### ERR-002 | Configuración de URL de Supabase
- **Contexto:** Configuración de autenticación.
- **Causa / evidencia:** El registro atribuye la resolución a URL Configuration, sin indicar la URL incorrecta ni el mensaje de error.
- **Solución y diagnóstico:** Se corrigió URL Configuration en Supabase Auth. Si reaparece, revisar Site URL y redirecciones autorizadas correspondientes al despliegue; no introducir URLs inventadas.
- **Validación / estado:** Registro, confirmación de correo e inicio de sesión aprobados en fase 01.

### ERR-003 | Código de recuperación
- **Contexto:** Recuperación de contraseña por correo.
- **Causa / evidencia:** Configuración OTP; no se conserva el síntoma literal.
- **Solución y diagnóstico:** Se configuró OTP de seis dígitos. El manual de instalación indica usar {{ .Token }} en la plantilla Reset password. Revisar también la entrega de correo mediante configuración autorizada.
- **Validación / estado:** 6/6 comprobaciones de recuperación: recepción, rechazo del código incorrecto, cambio de contraseña y acceso con la nueva credencial, entre otras.

## 2. Inteligencia artificial y rutinas
Fase 03 · 27–28 de noviembre de 2026. Las correcciones se validaron de forma incremental.

### ERR-004 | Conexión con la IA
- **Contexto:** Análisis y creación de rutinas.
- **Causa / evidencia:** La integración de IA no estaba operativa durante el desarrollo. No se conserva el diagnóstico exacto del fallo.
- **Solución y diagnóstico:** Se integró el adaptador REST de Groq en lugar de Gemini y se comprobó el análisis real. No consta que el cambio de proveedor fuera por sí solo la causa de resolución. Ante recurrencia, revisar disponibilidad, configuración autorizada y logs sin secretos; utilizar simulaciones para diagnóstico.
- **Validación / estado:** Cerrada según prueba funcional de análisis; persistencia de rutinas y horarios comprobada en SQL.

### ERR-005 | Ocurrencias y horarios
- **Contexto:** Rutinas que no aparecían en el día esperado.
- **Causa / evidencia:** Se creaban con una hora de inicio anterior al momento de creación, por lo que la siguiente ocurrencia podía quedar para otro día.
- **Solución y diagnóstico:** Corrección 01: aviso de próxima fecha, edición de días/hora/duración y formato AM/PM. Migración 007 gestiona cambios de horario y conserva historial; el servidor decide la ocurrencia efectiva.
- **Validación / estado:** 19/19 comprobaciones funcionales de corrección 01; generación y visualización reportadas operativas.

### ERR-006 | Botón de verificación
- **Contexto:** Visibilidad de la acción de verificación en tarjetas diarias.
- **Causa / evidencia:** El botón aparecía durante el horario; se necesitaba mostrar el estado antes del inicio.
- **Solución y diagnóstico:** Corrección 02: acción visible, bloqueada antes de inicio y tras vencimiento; contador con hora del servidor y actualización del estado cada 15 segundos mientras está abierta la pantalla.
- **Validación / estado:** 10/10 pruebas funcionales de corrección 02; cierre global de fase 03.

## 3. Verificación y gamificación
Fases 03 y 04 · Correcciones SQL y de interfaz. No se deben reaplicar migraciones ya ejecutadas en producción.

### ERR-007 | Verificación fotográfica
- **Contexto:** No se completaba la verificación; las solicitudes permanecían en ready y no se registraban fotos.
- **Causa / evidencia:** Se identificó ambigüedad de la columna uploaded en el flujo SQL de reclamación de verificación.
- **Solución y diagnóstico:** Migración 008_fix_verification_claim.sql versiona la corrección. Corrección 02 conserva la captura en memoria ante un fallo de envío y recupera el estado. Se añadieron diagnósticos SUPABASE_ERROR y VERIFICATION_STAGE sin datos sensibles.
- **Validación / estado:** Arreglo SQL validado manualmente; cierre fase 03 con 32/32 verificaciones funcionales y 75/75 automatizadas.

### ERR-008 | Cuestionarios no generados
- **Contexto:** No se registraban intentos de quiz ni preguntas; solicitudes permanecían en ready.
- **Causa / evidencia:** La causa histórica exacta no quedó confirmada, incluso tras la corrección 03.
- **Solución y diagnóstico:** Corrección 02 recupera el estado ante fallos. Corrección 03 solicita automáticamente el primer cuestionario una vez por apertura cuando el servidor lo permite; Reintentar genera otra ronda tras rechazo (máximo cinco), y un fallo técnico recuperable conserva la ronda.
- **Validación / estado:** 8/8 validaciones técnicas de corrección 03 y cierre funcional 32/32 de fase 03. No implica identificación de causa raíz.

### ERR-009 | Sintaxis SQL en gamificación
- **Contexto:** Error durante la migración 009_gamification.sql.
- **Causa / evidencia:** Alias day en la serie de fechas.
- **Solución y diagnóstico:** Se sustituyó por calendar_date y se corrigió la serie de fechas. Verificar el esquema en una base de pruebas antes de aplicar cualquier corrección nueva.
- **Validación / estado:** 5/5 validaciones de corrección, SQL superado, 9/9 técnicas, 83/83 automatizadas y 47/47 funcionales de fase 04.

## 4. Seguridad, advertencias y otros hallazgos
Registros adicionales: no se asignan códigos ERR nuevos retrospectivamente.

### SEG-001 | Dependencias Express
- **Contexto:** Incidencia de seguridad registrada en fase 01.
- **Causa / evidencia:** No consta CVE ni informe original de auditoría.
- **Solución y diagnóstico:** Se actualizó Express; el estado aprobado registra 4.22.3. Revisar npm audit en backend y probar antes de actualizar dependencias.
- **Validación / estado:** Cero vulnerabilidades reportadas en auditorías de cierre; no garantiza ausencia futura.

### ADV-001 | Versión Node en Render
- **Contexto:** Advertencia de infraestructura.
- **Causa / evidencia:** No se conserva el mensaje literal.
- **Solución y diagnóstico:** Node.js 22 validado en Render (22.16.0 registrado). Verificar versión y logs de compilación.
- **Validación / estado:** Validada en fase 01.

### ADV-002 | Claves legacy de Supabase
- **Contexto:** Advertencia de mantenimiento, no error funcional cerrado.
- **Causa / evidencia:** Migración futura de claves legacy pendiente.
- **Solución y diagnóstico:** Planificar con responsable autorizado la transición de claves y comprobar compatibilidad; no exponer secretos ni cambiar producción sin pruebas.
- **Validación / estado:** Pendiente según historial.

### Otros problemas registrados
- **Contexto:** Preparación de fases 03–05 y sincronización entre equipos.
- **Causa / evidencia:** ENOTCACHED impidió instalar dependencias offline y ejecutar cuatro pruebas HTTP en fase 05; CMD no reconoció Get-Location; Git avisó de LF/CRLF; el PDF candidato tenía problemas de distribución.
- **Solución y diagnóstico:** Suite completa ejecutada en el equipo del usuario; usar comandos de la terminal correcta (cd en CMD, Get-Location en PowerShell); avisos LF/CRLF no bloquearon commit; PDF reorganizado a 34 páginas.
- **Validación / estado:** 83/83 y 19/19 reportadas en fase 05; commit df52639 y cierre ccb59b2. No son incidencias ERR numeradas.

## 5. Procedimiento de diagnóstico y referencias
Guía de mantenimiento para futuras incidencias; no equivale a un historial de fallos reales adicionales.

### Diagnóstico inicial
- **Contexto:** Registrar fecha, commit, módulo, acción, resultado esperado y observado.
- **Causa / evidencia:** Comprobar conexión, estado de sesión y servicio.
- **Solución y diagnóstico:** Consultar /api/v1/health y /api/v1/health/db; revisar logs autorizados de Render y Supabase. No adjuntar fotos, tokens, correos ni credenciales.
- **Validación / estado:** Reproducir con datos ficticios en entorno de prueba.

### Interpretación de fallos
- **Contexto:** 401: sesión/autenticación; 404: recurso inexistente o no accesible; 409: conflicto de horario o estado; 503: servicio no disponible.
- **Causa / evidencia:** Son orientaciones de diagnóstico, no mensajes históricos confirmados.
- **Solución y diagnóstico:** Revisar contrato de API y estado antes de reintentar; no deshabilitar RLS ni saltar controles. Si hay error SQL, verificar transacción y usar migración nueva cuando corresponda.
- **Validación / estado:** Ejecutar npm test, npm run check y npm audit; probar el flujo afectado y regresión.

### Fuentes y alcance
- **Contexto:** ZIP base de fase 04, base de fases 01–03 y ZIP incremental fase 05.
- **Causa / evidencia:** PROJECT_STATE.md; docs/desarrollo/decisiones.md; docs/desarrollo/fase-03-correccion-01.md, -02.md y -03.md; docs/desarrollo/fase-05.md.
- **Solución y diagnóstico:** docs/pruebas/fase-01.md a fase-05.md; docs/manuales/instalacion-fase-01.md y mantenimiento-fase-05.md; registros de terminal y aprobación de fase 05.
- **Validación / estado:** Nueve ERR cerrados según historial aprobado. Fase 02: 43/43 funcionales, 27/27 automatizadas y sin errores reportados. No incluye incidencias no documentadas ni fase 06 aún no verificada.
