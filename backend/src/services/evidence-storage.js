import {ApiError} from '../config/supabase.js';
export const MAX_PHOTO_BYTES=1048576;
const pathPattern=/^[0-9a-f-]{36}\/[0-9a-f-]{36}\/[0-9a-f-]{36}\.jpg$/i;
export function evidenceStorage({url,key},transport=fetch){
 const base=new URL(url).origin+'/storage/v1/object/';
 const headers={apikey:key,Authorization:'Bearer '+key};
 async function request(path,method,bytes){
  if(!pathPattern.test(path))throw new ApiError(500,'Ruta de evidencia inválida.');
  try{
   const res=await transport(base+(method==='GET'?'authenticated/':'')+'picrout-evidence/'+path,{method,headers:{...headers,...(method==='POST'?{'Content-Type':'image/jpeg','x-upsert':'false'}:{})},...(bytes?{body:bytes}:{}),signal:AbortSignal.timeout(20000)});
   if(!res.ok)throw Error('storage');
   if(method==='POST')return;
   const declared=Number(res.headers.get('content-length')||0);if(declared>MAX_PHOTO_BYTES)throw Error('size');
   const out=Buffer.from(await res.arrayBuffer());if(out.length>MAX_PHOTO_BYTES)throw Error('size');return out;
  }catch{throw new ApiError(503,'No fue posible acceder a la evidencia privada.');}
 }
 return {put:(path,bytes)=>request(path,'POST',bytes),get:path=>request(path,'GET')};
}
