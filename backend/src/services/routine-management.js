import {ApiError} from '../config/supabase.js';
import {uuid} from './creation.js';
import {preview} from './routines.js';
export function scheduleInput(body){
 if(!body||typeof body!=='object'||Array.isArray(body)||Object.keys(body).some(k=>!['weekdays','start_time','duration_minutes'].includes(k)))throw new ApiError(400,'Solo puedes modificar días, hora y duración.');
 const {weekdays,start_time,duration_minutes}=body;
 const v=preview({name:'Horario',description:'Horario',weekdays,start_time,duration_minutes});
 return {weekdays:v.weekdays,start_time:v.start_time,duration_minutes:v.duration_minutes};
}
export function routineManagement(admin){
 async function change(user,id,schedule){
  if(!uuid(id))throw new ApiError(400,'Rutina inválida.');
  id=id.toLowerCase();
  const result=await admin('/rest/v1/rpc/picrout_manage_routine',{method:'POST',body:{p_user:user.id,p_routine:id,p_schedule:schedule}});
  if(result?.error==='not_found')throw new ApiError(404,'Rutina no encontrada.');
  if(result?.error==='busy')throw new ApiError(409,'Hay una actividad en curso o una evidencia pendiente. Finalízala antes de eliminar la rutina.');
  if(result?.error==='invalid')throw new ApiError(400,'Horario inválido.');
  if(result?.id!==id)throw new ApiError(503,'No se pudo confirmar el cambio.');
  return result;
 }
 return {edit:(user,id,body)=>change(user,id,scheduleInput(body)),remove:(user,id)=>change(user,id,null)};
}
