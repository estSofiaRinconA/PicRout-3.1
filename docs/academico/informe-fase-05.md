# 1. Portada
PicRout 3.1 — Ingeniería de Software. Universidad Militar Nueva Granada, Ingeniería en Multimedia. Equipo y docente según documento original: Sofia Rincon Alvarez; Juan Pablo Zárate Fernandez; Sofia Bautista Diaz; profesor Freddy Leon Reyes. Revisión 29/11/2026.

## 2. Título
PicRout 3.1: aplicación móvil para organización de rutinas, verificación asistida y progreso personal.

## 3. Descripción del cliente
Proyecto académico de Ingeniería de Software de la Universidad Militar Nueva Granada. El cliente se modela como usuario de una aplicación de organización personal; no se ha identificado una entidad contratante externa en las referencias.

## 4. Idea del proyecto
Integrar planificación recurrente, evidencia de objetos o evaluación de comprensión y progreso personal en Android. La aplicación muestra resultados comprensibles y recompensas virtuales.

## 5. Objetivo
Desarrollar un sistema móvil que permita organizar rutinas y consultar resultados de verificaciones asistidas, con control de horarios, privacidad e integridad de puntos. Objetivos específicos: gestionar cuentas; programar rutinas; validar evidencia; registrar progreso y canjes.

## 6. Problema
Las listas de actividades permiten registrar cumplimiento sin ofrecer contexto sobre el resultado. Se busca una alternativa que ayude a organizar y observar avances sin convertir las verificaciones en una prueba infalible ni imponer presión.

## 7. Justificación
La integración de programación, retroalimentación y seguimiento puede facilitar la reflexión sobre hábitos. La gamificación es opcional en el sentido de que el usuario puede consultar rachas cuando lo desee; no se descuentan puntos por descanso. No se ha demostrado eficacia clínica ni mejora causal de hábitos.

## 8. Descripción conceptual
Android presenta datos y captura evidencia de objetos; Express valida identidad y reglas; Supabase conserva datos y transacciones; Groq aporta análisis y evaluación estructurada. Los puntos los controla PostgreSQL. Véase figura de arquitectura.

## 9. Antecedentes o referentes
La información técnica original identifica Habitica, Finch, Streaks, Todoist y BeReal como referentes de gamificación, seguimiento, organización y fotografía. Se utilizan como inspiración conceptual, no como comparación de funciones actuales verificada. El alcance actual descarta premios físicos y notificaciones automáticas del diseño original.

## 10. Descripción del usuario
Personas que desean organizar actividades académicas, creativas o domésticas y usan Android con conexión a internet. Se priorizan instrucciones claras, privacidad de imágenes y actividades seguras. No se presupone que todos los usuarios quieran mantener rachas.

## 11. Metodología
Desarrollo incremental e iterativo inspirado en Scrum, con ramas por fase, validación y aprobación antes del merge. Las cuatro fases previas cubren autenticación, rutinas, verificaciones y gamificación. Fase 05 consolida documentación y pruebas; fase 06 se reserva a firma y entrega. No se afirman ceremonias o fechas de sprint no registradas.

## 12. Manual de instalación
1. Abrir CMD en C:\Desarrollo\PicRout-3.1; comprobar `git status`, `git --version`, `node -v`, `npm -v`, `java -version`, `where java`. Node 22.x; JDK 17 compatible; Gradle 8.9, AGP 8.7.3, Kotlin 2.0.21, SDK 35, mínimo 26.
2. Abrir frontend en Android Studio; comprobar SDK Manager y `frontend/local.properties` local ignorado. Debe contener sdk.dir válido y PICROUT_API_URL=https://picrout-31-api.onrender.com/api/v1/. No agregar credenciales.
3. En backend, `npm ci`, `npm test`, `npm run check`, `npm audit`. Para desarrollo local usar configuración privada con variables de `.env.example`, no subir valores reales. El servidor lee variables de proceso.
4. En una base nueva de pruebas aplicar 001–009 en orden (no repetir en base activa). Revisar Auth, correo de confirmación y plantilla OTP; comprobar bucket privado. Mantener claves administrativas exclusivamente en servidor y usar proveedor simulado durante pruebas.
5. Render: root backend, npm ci, npm start, health /api/v1/health, Node 22.16.0 según render.yaml. Configurar variables privadas mediante el entorno autorizado. Comprobar health y health/db sin enviar datos sensibles.
6. En frontend: `gradlew.bat --version` y `gradlew.bat :app:assembleDebug`. APK de prueba en app/build/outputs/apk/debug/app-debug.apk. Instalar mediante Android Studio en dispositivo de pruebas. Firma definitiva reservada a fase 06.
7. Validar pruebas integrales antes de aprobar. Esta fase documental no necesita nuevo despliegue ni migración.


## 13. Manual de usuario
1. Abrir PicRout y registrar nombre, correo y contraseña (mínimo 8 caracteres). Confirmar correo si se solicita. Iniciar sesión; recuperar contraseña con código de seis dígitos si es necesario.
2. Inicio muestra actividades de hoy y progreso; Rutinas lista las activas; el botón central permite crear; Tienda e Perfil completan la navegación.
3. Crear rutina: escribir nombre y descripción de una actividad segura, escoger días, hora AM/PM y duración. Solicitar análisis, revisar método y confirmar. Si la hora ya pasó, revisar la siguiente ocurrencia.
4. En Mis rutinas editar días, hora y duración únicamente, o eliminar con confirmación. El historial completado se conserva.
5. Verificar dentro del horario. Foto única después del final; antes/después requiere una referencia inicial y otra final. Capturar solo objetos sin personas ni datos personales, revisar vista previa y aceptar el envío. Si se rechaza, leer razón y corregir; si hay error técnico, reintentar sin asumir incumplimiento.
6. Cuestionario: al acabar el tiempo aparecen cinco preguntas; seleccionar una opción por pregunta, navegar y enviar. Cuatro o cinco correctas aceptan; si no, Reintentar genera nueva ronda hasta cinco. La ventana final es de 15 minutos.
7. Inicio y Perfil muestran saldo, experiencia, nivel y estadísticas; rachas e historial son consultables. Descansar no resta saldo. Las actividades no elegibles no generan puntos canjeables.
8. Tienda: consultar catálogo, confirmar canje, equipar o desequipar distintivo. La experiencia no disminuye al gastar. No hay dinero real ni premios físicos.
9. Perfil: cambiar nombre o cerrar sesión. No compartir códigos ni credenciales. No usar evidencia sensible; la evaluación automática puede equivocarse.


## 14. Requerimientos funcionales y no funcionales
La matriz siguiente vincula requisitos con código y pruebas integrales. Rendimiento y accesibilidad quedan pendientes de medición. Los criterios de 3 segundos y 99,5 % del documento original son metas históricas, no resultados demostrados.

## 15. Diagramas y descripción de casos de uso
El actor principal es el usuario autenticado; Supabase Auth y el proveedor de IA apoyan los procesos. La administración técnica no es una pantalla implementada.

## 16. Plantillas de casos de uso
Cada plantilla identifica precondición, flujo normal, alternativa y resultado.

## 17. Diagramas y descripción de actividades
El flujo de rutina incluye validación, programación, verificación y resultados alternativos. El plazo y las transiciones se controlan en el servidor.

## 18. Diagramas y descripción de clases
Modelo de clases/contratos del cliente Kotlin: AuthViewModel coordina Api y SessionStore y publica modelos de rutina, verificación y progreso. El backend utiliza funciones y servicios JavaScript, no clases equivalentes de dominio.

## 19. Diagramas y descripción de secuencia
La secuencia numerada representa el intercambio de verificación: iniciar, reclamar, evaluar, finalizar y presentar resultado. El almacenamiento se usa en el flujo de fotografía; un cuestionario usa preguntas y evaluación SQL.

## 20. Código fuente
Repositorio PicRout-3.1, rama main, etiqueta fase-04-aprobada, commit 4d2a26b63bb99ccaa412634ab5de79491aed25e7. frontend/app/src/main/java/com/picrout/app contiene Kotlin; backend/src contiene API y servicios; backend/supabase/migrations contiene SQL; backend/tests contiene pruebas. El código completo se conserva en el repositorio; este documento no reproduce secretos ni copia íntegra de archivos.

## 21. Bibliografía
Fuentes del proyecto y referencias heredadas: Habitica (s. f.), Features, https://habitica.com/static/features. Lieder et al. (2024), Gamification of behavior change: Mathematical principle and proof-of-concept study, JMIR Serious Games, https://pubmed.ncbi.nlm.nih.gov/38517466/. PicRout (2026), Información técnica, documento interno, 1 de agosto. PicRout, Plan maestro 3.0, documento interno. Streaks (s. f.), https://streaksapp.com/. Universidad Militar Nueva Granada (2026), Entrega final 24 de noviembre, guía académica. Yergeau, F. (2003), UTF-8, RFC 3629, https://www.rfc-editor.org/info/rfc3629. Las referencias externas se conservan de la fuente original; no se han consultado en vivo durante esta elaboración.

## Anexos
Consultar documentos consolidados de requisitos, arquitectura, API, manuales, pruebas y diagramas. Evidencias reales y video pendientes.
