# Registro de pruebas
| Prueba | Resultado |
|---|---|
| Servicios y validadores Node con proveedor simulado | 10 pruebas ejecutadas localmente (ver _entrega/PRUEBAS.md) |
| HTTP Express | Pendiente de instalar dependencias |
| Android Gradle | Pendiente |
| Render / health y health/db | Pendiente |
| Registro, login, cierre y recuperación reales | Pendiente |
| Perfil y persistencia | Pendiente |
| RLS entre dos usuarios | Pendiente |
No se considera aprobada la fase hasta probarla con servicios reales.

## Resultados reales - 26 de noviembre de 2026

### Infraestructura: 5/5
- [x] Endpoint health.
- [x] Endpoint health/db.
- [x] APK conectado a Render.
- [x] Aplicacion ejecutada en dispositivo.
- [x] RLS confirmado.

### Registro y login: 5/5
- [x] Registro de cuenta.
- [x] Recepcion de correo.
- [x] Confirmacion de correo.
- [x] Inicio de sesion.
- [x] Rechazo de credenciales incorrectas.

### Perfil y sesion: 6/6
- [x] Visualizacion de perfil.
- [x] Edicion de nombre.
- [x] Persistencia de cambios.
- [x] Persistencia de sesion.
- [x] Cierre de sesion.
- [x] Aislamiento entre perfiles.

### Recuperacion: 6/6
- [x] Solicitud de codigo.
- [x] Recepcion de OTP de seis digitos.
- [x] Rechazo de codigo incorrecto.
- [x] Restablecimiento de password.
- [x] Rechazo de password anterior.
- [x] Login con password nuevo.

### Resultados adicionales
- Pruebas backend: 11/11.
- Compilacion Android: BUILD SUCCESSFUL.
- Render: servicio desplegado correctamente.
- Auditoria de dependencias en Render: 0 vulnerabilidades.

Resultados reportados por la responsable de las pruebas.
