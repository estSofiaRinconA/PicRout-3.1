# Contrato REST /api/v1
JSON UTF-8, HTTPS. Errores: `{ "message": "..." }`, HTTP 400/401/404/413/429/500/503. Authorization: Bearer ACCESS_TOKEN para perfil y logout.
| Método | Ruta | Body | Respuesta |
|---|---|---|---|
| GET | /health | — | status, service, version, phase |
| GET | /health/db | — | database |
| POST | /auth/register | name,email,password | message, session (nullable) |
| POST | /auth/login | email,password | access_token,refresh_token,expires_in |
| POST | /auth/refresh | refresh_token | access_token,refresh_token,expires_in |
| POST | /auth/forgot-password | email | message genérico |
| POST | /auth/reset-password | email,code,new_password | message |
| POST | /auth/logout | — | message |
| GET | /profile | — | id,name,email,created_at |
| PATCH | /profile | name | id,name,email,created_at |
