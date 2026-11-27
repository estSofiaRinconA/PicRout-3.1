-- Reemplazar UUID por la misma cuenta de prueba. Cascada elimina horarios y ocurrencias demo.
delete from public.routines where user_id='REEMPLAZAR_UUID'::uuid and name='[DEMO F02] Leer' and description='Fila de prueba sin análisis de IA' and verification_method is null;
