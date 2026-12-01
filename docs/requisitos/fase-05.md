# Requisitos y trazabilidad
RF: funcional; RNF: no funcional. Prioridad alta para seguridad, integridad y núcleo; media para presentación y medición. Estado: implementado según inspección salvo medición y accesibilidad integral pendientes. Los identificadores de esta matriz son consolidados y no sustituyen los históricos.

| ID | Requisito | Criterio | Fuente | Prueba |
| --- | --- | --- | --- | --- |
| RF01 | Cuenta y sesión | Registro, correo, login, OTP y cierre | auth.js | I01 |
| RF02 | Perfil | Consultar y editar nombre | profile.js | I01 |
| RF03 | Rutinas | Crear tras análisis; editar solo horario y eliminar lógicamente | creation.js / routine-management.js | I02 |
| RF04 | Ocurrencias | Días ISO 1–7, duración 1–720 min, Bogotá, plazo de 15 min | routines.js / 004–007 | I02 |
| RF05 | Análisis | Clasificación y método por IA; escala del servidor | ai.js | I03 |
| RF06 | Foto única | JPEG de objetos, resultado final y explicación | verification.js | I03 |
| RF07 | Antes/después | Referencia inicial, final tras duración | verification.js | I03 |
| RF08 | Cuestionario | Cinco preguntas, cuatro opciones, mínimo 4/5, cinco rondas | 006 / 008 | I04 |
| RF09 | Puntos | Abono elegible una vez por ocurrencia | 009 | I05 |
| RF10 | Progreso | Saldo, XP, niveles, rachas y ventanas 7/30/365 días | 009 / gamification.js | I05 |
| RF11 | Tienda | Canje virtual y equipamiento único | 009 / gamification.js | I05 |
| RNF01 | Seguridad | HTTPS, sesión, RLS, mínimo privilegio | app.js / 001–009 | I06 |
| RNF02 | Privacidad | Bucket privado, consentimiento, sin personas ni datos personales | 005 / verification.js | I06 |
| RNF03 | Integridad | Atomicidad, idempotencia y saldo no negativo | 009 | I05 |
| RNF04 | Usabilidad | Español, AM/PM, estados comprensibles | frontend | I07 |
| RNF05 | Rendimiento | Medir latencias y errores, sin prometer SLA | app.js / provider.js | I08 |
| RNF06 | Mantenibilidad | Migraciones versionadas, pruebas y Git | backend/tests / docs | I09 |
