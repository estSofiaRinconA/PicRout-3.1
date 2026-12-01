# Contrato REST consolidado
Base HTTPS /api/v1. Authorization: Bearer <token> en rutas protegidas. JSON UTF-8. No registrar secretos.

| Método | Ruta | Bearer | Cuerpo | Respuesta |
| --- | --- | --- | --- | --- |
| GET | /health | No | — | status, service, version, phase |
| GET | /health/db | No | — | database |
| POST | /auth/register | No | name,email,password | message,session |
| POST | /auth/login | No | email,password | tokens |
| POST | /auth/refresh | No | refresh_token | tokens |
| POST | /auth/forgot-password | No | email | message |
| POST | /auth/reset-password | No | email,code,new_password | message |
| POST | /auth/logout | Sí | — | message |
| GET | /profile | Sí | — | id,name,email |
| PATCH | /profile | Sí | name | perfil |
| GET | /routines | Sí | — | rutinas, server_now |
| GET | /routines/today | Sí | — | ocurrencias, server_now, timezone |
| POST | /routines/preview | Sí | name,description,weekdays,start_time,duration_minutes | vista previa sin guardar |
| POST | /ai/analyze | Sí | mismos campos de preview | analysis_id,category,points,method |
| POST | /routines | Sí | analysis_id | id (201) |
| PATCH | /routines/:id | Sí | weekdays,start_time,duration_minutes | resultado de edición |
| DELETE | /routines/:id | Sí | — | resultado de baja lógica |
| POST | /verification/start | Sí | occurrence_id | verificación |
| GET | /verification/:id | Sí | — | estado y acciones |
| GET | /verification/:id/initial | Sí | — | image base64 |
| POST | /verification/:id/photos | Sí | stage,image,acknowledged | verificación |
| POST | /verification/:id/retry | Sí | — | verificación |
| POST | /verification/:id/quiz | Sí | action; round,answers si submit | verificación |
| GET | /progress | Sí | — | saldo, XP, nivel, rachas, movimientos, recompensas |
| POST | /rewards/redeem | Sí | reward_id | progreso |
| POST | /rewards/equip | Sí | reward_id (none para quitar) | progreso |

Errores: 400 datos inválidos, 401 sesión, 404 recurso no encontrado, 409 conflicto/plazo/saldo, 413 tamaño, 422 actividad insegura, 429 límite, 503 fallo técnico, 500 inesperado. Cuerpo {"message":"..."}. Límites: 20 solicitudes/min en auth y 12/min en mutaciones protegidas seleccionadas; JSON 16 kb, fotos 1500 kb. La foto decodificada admite 1 MiB. La API de salud sigue indicando phase 4 porque esta fase no modifica el código de ejecución.
