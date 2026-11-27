export class ApiError extends Error {
  constructor(status, message) { super(message); this.status=status; }
}
export function createSupabase({url,key}, transport=fetch) {
  return async function request(path, {method='GET', body, token}={}) {
    let response;
    try {
      response=await transport(url+path,{method,headers:{apikey:key,Authorization:`Bearer ${token || key}`,'Content-Type':'application/json',Prefer:'return=representation'},...(body===undefined?{}:{body:JSON.stringify(body)}),signal:AbortSignal.timeout(20000)});
    } catch { throw new ApiError(503,'No fue posible conectar con Supabase. Intenta nuevamente.'); }
    if (!response.ok) {
      const status=response.status;
      if (status===429) throw new ApiError(429,'Demasiados intentos. Espera antes de reintentar.');
      if (status>=500) throw new ApiError(503,'Servicio temporalmente no disponible.');
      throw new ApiError(status===401||status===403?401:400,'No se pudo completar la solicitud. Verifica los datos.');
    }
    if (response.status===204) return {};
    const text=await response.text(); return text ? JSON.parse(text) : {};
  };
}
