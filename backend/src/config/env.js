export function readConfig(env=process.env) {
  const url = new URL(env.SUPABASE_URL || 'https://invalid.example');
  if (!env.SUPABASE_URL || url.protocol !== 'https:' || !env.SUPABASE_ANON_KEY) throw new Error('Configura SUPABASE_URL y SUPABASE_ANON_KEY');
  const port = Number(env.PORT || 3000);
  if (!Number.isInteger(port) || port < 1 || port > 65535) throw new Error('PORT inválido');
  return { url: url.origin, key: env.SUPABASE_ANON_KEY, port };
}
