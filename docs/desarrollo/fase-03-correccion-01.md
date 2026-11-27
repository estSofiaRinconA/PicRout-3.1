# Corrección 01 — gestión de rutinas

## Contrato
- `PATCH /api/v1/routines/:id` con Bearer y JSON `{ "weekdays": [1,5], "start_time": "14:00", "duration_minutes": 30 }`. Únicos campos permitidos. Respuesta 200 `{ "id": "..." }`.
- `DELETE /api/v1/routines/:id` con Bearer, sin cuerpo. Respuesta 200 con id; repetición idempotente. 404 si no pertenece al usuario; 409 si hay actividad en curso o verificación pendiente de resolución.
- Ninguna ruta nueva consulta IA. El propietario se toma de la sesión, no del cliente. RPC exclusivamente para service_role, sin ampliar permisos de cliente.
- Migración 007: fecha efectiva del horario, transacción y bloqueo por usuario compartido con generación y apertura de verificación. Solo se quitan ocurrencias futuras programadas sin evidencia. La rutina queda inactiva al eliminar; conserva horarios históricos, ocurrencias iniciadas y resultados. La generación no recrea horarios viejos.
- Una edición usa el mismo horario y duración para todos los días seleccionados, tal como el formulario original. Si ya se inició una ocurrencia, se conserva y el nuevo horario puede generar otra más tarde ese día. La eliminación se bloquea mientras haya actividad en curso o verificación técnica pendiente, para no invalidarla.
- Android presenta AM/PM y envía HH:mm. La próxima fecha es una estimación de calendario: la creación/edición usa el reloj del dispositivo y el listado el reloj del servidor. El backend decide la ocurrencia efectiva. El formato 12 horas no cambia la zona America/Bogota.

## Pruebas pendientes en entorno real
1. Crear con hora futura para hoy y comprobar Inicio y Mis rutinas.
2. Crear con hora ya pasada y verificar aviso, próxima fecha y ausencia de ocurrencias retroactivas.
3. Editar días, 2:00 PM y duración: comprobar 14:00 en SQL y ocurrencias futuras actualizadas.
4. Comprobar 12 AM/PM, horarios que cruzan medianoche y mensajes de error.
5. Confirmar metadatos y puntos sin cambios; intentar PATCH con nombre/otro usuario y comprobar 400/404.
6. Cancelar diálogo de eliminación; confirmar baja de rutina sin actividad iniciada; verificar que no reaparece al actualizar.
7. Confirmar conservación de historial completado y bloqueo de baja durante actividad en curso o verificación no resuelta.
8. Repetir edición idéntica y DELETE; no duplicar actividades. Comprobar RLS y permisos RPC.
9. Ejecutar SQL de prueba en base aislada con 001–007; usa usuarios ficticios y rollback.
10. Repetir regresión de las 57 pruebas anteriores y los flujos de verificación pendientes.
