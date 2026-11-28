# API fase 03
Todas las rutas nuevas bajo `/api/v1`, requieren `Authorization: Bearer <sesión>` y JSON; sin datos privados de análisis en las respuestas. Las rutas de fase 01 y 02 permanecen.

| Método y ruta | Entrada | Salida |
|---|---|---|
| POST /ai/analyze | name, description, weekdays (ISO 1–7), start_time HH:mm, duration_minutes 1–720 | analysis_id, category, points, method |
| POST /routines | analysis_id únicamente | 201 {id} (idempotente) |
| GET /routines/today | sin cuerpo | ocurrencias generadas y hora de servidor |
| POST /verification/start | occurrence_id | estado de verificación |
| GET /verification/:id | sin cuerpo | estado, preguntas sin respuestas correctas, capacidades de acción, motivo, corrección, puntos previstos si completada |
| GET /verification/:id/initial | sin cuerpo | image (JPEG base64 de referencia aceptada) |
| POST /verification/:id/photos | stage initial/final, image base64, acknowledged true | estado actualizado |
| POST /verification/:id/quiz | action generate o submit con round y answers (cinco índices 0–3) | estado actualizado |
| POST /verification/:id/retry | {} | estado actualizado |

400 datos inválidos, 401 sesión inválida, 404 recurso ajeno/inexistente, 409 estado/horario incompatible, 413 cuerpo demasiado grande, 422 actividad insegura, 429 límite, 503 error técnico/proveedor deshabilitado. La IA no recibe identificadores de usuario, ni claves del backend. No existe escritura directa por cliente sobre tablas internas. Health indica phase 3.
