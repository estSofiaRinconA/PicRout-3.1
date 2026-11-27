# UML fase 01
## Casos de uso
```mermaid
flowchart LR
 U((Usuario)) --> R[Registrar]
 U --> L[Iniciar sesión]
 U --> P[Consultar / editar perfil]
 U --> O[Cerrar sesión]
 U --> X[Recuperar contraseña]
```
## Secuencia de acceso
```mermaid
sequenceDiagram
 actor U as Usuario
 participant A as Android
 participant B as API
 participant S as Supabase
 U->>A: Correo y contraseña
 A->>B: POST auth/login
 B->>S: token grant password
 S-->>B: Sesión
 B-->>A: Tokens
 A->>B: GET profile con JWT
 B->>S: Validar usuario y consultar perfil RLS
 S-->>B: Perfil
 B-->>A: Nombre y correo
```
## Actividades de recuperación
```mermaid
flowchart TD
 A[Solicitar código] --> B[Supabase envía correo]
 B --> C[Ingresar OTP y contraseña nueva]
 C --> D{OTP válido}
 D -->|Sí| E[Actualizar contraseña]
 D -->|No| F[Mostrar error]
 F --> C
 E --> G[Volver al login]
```
## Clases conceptuales
```mermaid
classDiagram
 AuthViewModel --> Api
 AuthViewModel --> SessionStore
 Api --> AuthService
 Api --> ProfileService
 ProfileService --> Profile
 class Profile { +String id; +String name; +String email }
```
