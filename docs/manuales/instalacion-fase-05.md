# Instalación y configuración (Windows CMD)
1. Abrir CMD en C:\Desarrollo\PicRout-3.1; comprobar `git status`, `git --version`, `node -v`, `npm -v`, `java -version`, `where java`. Node 22.x; JDK 17 compatible; Gradle 8.9, AGP 8.7.3, Kotlin 2.0.21, SDK 35, mínimo 26.
2. Abrir frontend en Android Studio; comprobar SDK Manager y `frontend/local.properties` local ignorado. Debe contener sdk.dir válido y PICROUT_API_URL=https://picrout-31-api.onrender.com/api/v1/. No agregar credenciales.
3. En backend, `npm ci`, `npm test`, `npm run check`, `npm audit`. Para desarrollo local usar configuración privada con variables de `.env.example`, no subir valores reales. El servidor lee variables de proceso.
4. En una base nueva de pruebas aplicar 001–009 en orden (no repetir en base activa). Revisar Auth, correo de confirmación y plantilla OTP; comprobar bucket privado. Mantener claves administrativas exclusivamente en servidor y usar proveedor simulado durante pruebas.
5. Render: root backend, npm ci, npm start, health /api/v1/health, Node 22.16.0 según render.yaml. Configurar variables privadas mediante el entorno autorizado. Comprobar health y health/db sin enviar datos sensibles.
6. En frontend: `gradlew.bat --version` y `gradlew.bat :app:assembleDebug`. APK de prueba en app/build/outputs/apk/debug/app-debug.apk. Instalar mediante Android Studio en dispositivo de pruebas. Firma definitiva reservada a fase 06.
7. Validar pruebas integrales antes de aprobar. Esta fase documental no necesita nuevo despliegue ni migración.
