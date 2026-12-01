# Arquitectura consolidada
Android Compose → AuthViewModel → Retrofit/OkHttp → Express en Render → Supabase Auth/PostgREST/Storage. El proveedor Groq es invocado desde Node; no existe servicio Python separado. SessionStore cifra tokens con AES/GCM y Android Keystore. El servidor verifica identidad, valida datos y usa RPC con service_role para operaciones privilegiadas. El JWT individual se usa en consultas con RLS. La IA no modifica directamente saldos.

El saldo se deriva de movimientos; XP es la suma de créditos; nivel = 1 + parte entera(XP/100). El abono y canje comparten bloqueo transaccional por usuario. La referencia occurrence_id de point_movements es única pero no tiene FK declarada; preserva el movimiento histórico.

Ver diccionario-datos.md y diagramas/fase-05/mer.dot.
