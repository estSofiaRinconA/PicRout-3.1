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
      let errorCode='unknown';
      try {
        const detail=await response.json();
        if(typeof detail.code==='string' && /^[A-Za-z0-9_]{1,20}$/.test(detail.code)){
          errorCode=detail.code;
        }
      } catch {}
      const rpcName=path.match(/^\/rest\/v1\/rpc\/([a-zA-Z0-9_]+)$/)?.[1];
      console.error('[SUPABASE_ERROR]', JSON.stringify({
        method,
        operation:rpcName || 'non_rpc',
        status,
        code:errorCode
      }));
      if (status===429) throw new ApiError(429,'Demasiados intentos. Espera antes de reintentar.');
      if (status>=500) throw new ApiError(503,'Servicio temporalmente no disponible.');
      throw new ApiError(status===401||status===403?401:400,'No se pudo completar la solicitud. Verifica los datos.');
    }
    if (response.status===204) return {};
    const text=await response.text(); return text ? JSON.parse(text) : {};
  };
}
