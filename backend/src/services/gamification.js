import {ApiError} from '../config/supabase.js';
export function gamificationService(admin){
 const rpc=(name,body)=>admin('/rest/v1/rpc/'+name,{method:'POST',body});
 async function progress(user){const r=await rpc('picrout_progress',{p_user:user.id});if(!r||!Number.isSafeInteger(r.balance)||r.balance<0||!Array.isArray(r.rewards)||!Array.isArray(r.movements))throw new ApiError(503,'No fue posible consultar el progreso.');return r;}
 async function change(user,body,equip){
  if(!body||Object.keys(body).length!==1||!Object.hasOwn(body,'reward_id')||!(equip&&body.reward_id===null)&&!(typeof body.reward_id==='string'&&/^[a-z0-9_-]{1,40}$/.test(body.reward_id)))throw new ApiError(400,'Recompensa inválida.');
  const r=await rpc(equip?'picrout_equip_reward':'picrout_redeem',{p_user:user.id,p_reward:equip&&body.reward_id==='none'?null:body.reward_id});
  if(r?.error==='not_found')throw new ApiError(404,'Recompensa no disponible.');
  if(r?.error==='insufficient')throw new ApiError(409,'No tienes puntos suficientes.');
  if(r?.ok!==true)throw new ApiError(503,'No fue posible completar la operación.');return progress(user);
 }
 return {progress,redeem:(u,b)=>change(u,b,false),equip:(u,b)=>change(u,b,true)};
}
