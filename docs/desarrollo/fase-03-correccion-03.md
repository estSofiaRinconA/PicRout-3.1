# Fase 03 — Corrección 03

- ERR-007: migración 008 versiona el arreglo de la columna `uploaded` ambigua, ya validado manualmente. Conserva permisos y controles de horario.
- El primer cuestionario se solicita automáticamente una vez por apertura de pantalla cuando está habilitado por el servidor. Tras un rechazo, Reintentar solicita una nueva ronda, hasta cinco; un error técnico recuperable usa la misma ronda. Las respuestas se reinician al cambiar de ronda.
- No se altera la integración del proveedor ni los criterios de aprobación. No se elimina historial.
- Las comprobaciones nuevas son estáticas, no sustituyen pruebas Android ni pruebas integrales con servicios simulados. La causa histórica de ERR-008 no está confirmada.
