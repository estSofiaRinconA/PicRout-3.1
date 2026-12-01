# Validación integral
## Resultados históricos reportados
Fase 01: 22/22 funcionales y 11/11 automatizadas; fase 02: 43/43 y 27/27; fase 03: 75/75, 19/19, 10/10, 8/8, 32/32; fase 04: 83/83, 9/9, 5/5, 47/47. Migraciones 001–009 y auditoría sin vulnerabilidades reportadas. No equivalen a ejecución independiente en fase 05.

## Ejecución directa
Node v22.16.0: 79 pruebas superadas, cuatro archivos HTTP fallaron al importar express debido a instalación offline incompleta (ENOTCACHED). No se ejecutó PostgreSQL real, auditoría npm actual, Android ni mediciones.

## Suite agrupada pendiente
| ID | Grupo | Procedimiento | Esperado |
| --- | --- | --- | --- |
| I01 | Cuenta y sesión | Con cuenta ficticia: registrar, confirmar correo, recuperar con OTP, iniciar, cambiar nombre, reabrir, cerrar. | Sesión válida persiste; credencial antigua falla; sesión cerrada no accede. |
| I02 | Rutinas | Crear rutina de objetos con horario futuro; editar días y hora AM/PM; eliminar otra rutina; comprobar hoy. | Solo horario editable; ocurrencias coherentes; historial completado permanece. |
| I03 | Fotografías y análisis | Con proveedor simulado: crear rutina segura y probar foto única y antes/después con objetos ficticios, un rechazo y un fallo técnico. | No abonar en inicial/rechazo/error; aceptación final muestra razón y puntos si elegible. |
| I04 | Cuestionarios | Proveedor simulado: abrir al final, responder 3/5, reintentar y responder 4/5. | Cinco preguntas automáticas; ronda nueva; límite cinco; sin respuestas correctas en payload. |
| I05 | Economía | En base de pruebas ejecutar 009_gamification_test.sql; validar reintento, canje repetido, insuficiente y equipamiento. | Saldo e XP consistentes; no débito doble; inventario persiste. |
| I06 | Seguridad | Dos cuentas ficticias: intentar consultar ID ajeno mediante API y verificar permisos/RLS y bucket privado. | 404/401 según ruta; sin acceso a datos ajenos ni escritura directa. |
| I07 | Accesibilidad | Revisar pantallas con TalkBack, texto ampliado, orientación disponible y contraste. | Controles legibles, navegación operable, estados no dependen solo del color. |
| I08 | Rendimiento | En pruebas medir 10 consultas health y progreso y 5 verificaciones simuladas, registrar entorno, mediana, máximo y errores. | Resultados reproducibles; sin asumir que el límite histórico de 3 s se cumple. |
| I09 | Entrega | npm test, npm run check, npm audit; revisar documentos, versiones y archivos privados ignorados. | 83 pruebas heredadas; ninguna clave en archivos; documentos abren y coinciden con código. |

Registrar fecha, equipo, commit, resultado, evidencia no sensible y observaciones por grupo. No marcar éxito sin ejecutar. Vídeo y capturas reales: pendientes de producir en dispositivo.
