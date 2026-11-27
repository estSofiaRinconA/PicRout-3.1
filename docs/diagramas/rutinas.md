# Diagramas fase 02
## MER
```mermaid
erDiagram
 USERS ||--o{ ROUTINES : posee
 ROUTINES ||--o{ ROUTINE_SCHEDULES : programa
 ROUTINES ||--o{ ROUTINE_OCCURRENCES : instancia
```
## Secuencia
```mermaid
sequenceDiagram
 actor U as Usuario
 participant A as Android
 participant B as Express
 participant S as Supabase
 U->>A: Consultar rutinas
 A->>B: GET routines con JWT
 B->>S: Validar y consultar con RLS
 S-->>B: Filas propias
 B-->>A: Rutinas y hora servidor
 U->>A: Validar horario
 A->>B: POST routines/preview
 B-->>A: Vista previa sin guardar
```
## Actividad y caso de uso
Usuario autenticado selecciona Añadir, completa nombre, descripción, días y horario. Si datos inválidos, corrige; si válidos, servidor devuelve vista previa. Postcondición: ninguna escritura. Caso alterno: red no disponible, reintentar. Guardado pendiente fase 03.
## Clases
```mermaid
classDiagram
 MainShell --> AuthViewModel
 CreateRoutineScreen --> AuthViewModel
 AuthViewModel --> Api
 Api --> RoutineList
 Api --> RoutinePreview
 RoutineList --> Routine
 Routine --> Schedule
 TodayList --> Occurrence
```
