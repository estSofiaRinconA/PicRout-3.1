# Flujo
```mermaid
flowchart TD
 A[Verificación aceptada] --> B[Actualización de ocurrencia]
 B --> C[Trigger de puntos]
 C --> D[Movimiento único]
 D --> E[Progreso autenticado]
 F[Canje confirmado] --> G[Bloqueo por usuario]
 G --> H[Saldo suficiente]
 H --> I[Inventario y débito atómicos]
 I --> E
```
