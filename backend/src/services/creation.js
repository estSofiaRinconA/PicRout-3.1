import {ApiError} from '../config/supabase.js';
export const uuid = value => typeof value==='string'&&/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(value);
export function creationService(admin){return {
 async create(user,body){if(!uuid(body?.analysis_id)||Object.keys(body).some(k=>k!=='analysis_id'))throw new ApiError(400,'Confirma un análisis válido sin modificar sus datos.');
 const result=await admin('/rest/v1/rpc/picrout_create_routine',{method:'POST',body:{p_user:user.id,p_analysis:body.analysis_id}});
 if(result?.error==='not_found')throw new ApiError(404,'Análisis no encontrado.');if(result?.error==='expired')throw new ApiError(409,'Análisis vencido. Analiza nuevamente.');if(!uuid(result?.id))throw new ApiError(503,'No se pudo confirmar la creación. Reintenta.');return {id:result.id};},
 async generate(user){await admin('/rest/v1/rpc/picrout_generate_occurrences',{method:'POST',body:{p_user:user.id}});}
};}
