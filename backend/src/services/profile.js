import {nameOf} from '../validators/auth.js';
import {ApiError} from '../config/supabase.js';
export function profileService(sb){return {
 async get(user,token){const rows=await sb('/rest/v1/profiles?id=eq.'+encodeURIComponent(user.id)+'&select=id,name,created_at',{token});if(!rows[0])throw new ApiError(503,'Perfil no disponible. Revisa la migración.');return {...rows[0],email:user.email};},
 async update(user,token,b){const rows=await sb('/rest/v1/profiles?id=eq.'+encodeURIComponent(user.id),{method:'PATCH',token,body:{name:nameOf(b.name)}});if(!rows[0])throw new ApiError(503,'No fue posible actualizar el perfil.');return {id:rows[0].id,name:rows[0].name,created_at:rows[0].created_at,email:user.email};}
};}
