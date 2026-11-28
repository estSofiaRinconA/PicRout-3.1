# Diagramas fase 03
```mermaid
erDiagram
 USERS ||--o{ ROUTINE_ANALYSES : owns
 ROUTINE_ANALYSES ||--o| ROUTINES : creates
 ROUTINES ||--o{ ROUTINE_SCHEDULES : schedules
 ROUTINES ||--o{ ROUTINE_OCCURRENCES : instances
 ROUTINE_OCCURRENCES ||--o| VERIFICATION_REQUESTS : verifies
 VERIFICATION_REQUESTS ||--o{ VERIFICATION_PHOTOS : evidence
 VERIFICATION_REQUESTS ||--o{ QUIZ_QUESTIONS : contains
 VERIFICATION_REQUESTS ||--o{ QUIZ_ATTEMPTS : attempts
```
```mermaid
sequenceDiagram
 participant A as Android
 participant E as Express
 participant G as Groq
 participant S as Supabase
 A->>E: POST ai/analyze
 E->>G: datos no identificables
 G-->>E: JSON
 E->>S: guardar análisis privado
 E-->>A: categoría, método, puntos, ID
 A->>E: POST routines con ID
 E->>S: RPC transaccional
 S-->>E: rutina y ocurrencias
 E-->>A: ID
 A->>E: iniciar verificación
 E->>S: validar propietario y horario
 A->>E: foto o quiz
 E->>G: evaluación o generación
 E->>S: resultado protegido
 E-->>A: estado y retroalimentación
```
Diccionario: routine_analyses guarda borrador, clasificación y fecha; routines.analysis_id es la clave de idempotencia; verification_requests contiene estado, operación, lease, método y resultado; verification_photos guarda ruta privada, SHA-256, etapa y hora de recepción; quiz_questions contiene posición, opciones y respuesta privada por ronda; quiz_attempts registra respuestas, puntuación y aceptación. Clases/servicios: AuthViewModel coordina Api; AnalysisService valida clasificación; CreationService invoca RPC; VerificationService coordina Storage, proveedor y RPC; Provider transforma mensajes al contrato REST de Groq.
