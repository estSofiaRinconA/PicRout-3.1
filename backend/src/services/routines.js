import {ApiError} from '../config/supabase.js';
export const timezone='America/Bogota';
export function preview(body){
 const {name,description,weekdays,start_time,duration_minutes}=body||{};
 if(typeof name!=='string'||!name.trim()||name.trim().length>80||typeof description!=='string'||!description.trim()||description.trim().length>500) throw new ApiError(400,'Completa nombre (1–80) y descripción (1–500).');
 if(!Array.isArray(weekdays)||!weekdays.length||weekdays.some(d=>!Number.isInteger(d)||d<1||d>7)||new Set(weekdays).size!==weekdays.length)throw new ApiError(400,'Selecciona días válidos sin repetir.');
 if(typeof start_time!=='string'||!/^([01]\d|2[0-3]):[0-5]\d$/.test(start_time)||!Number.isInteger(duration_minutes)||duration_minutes<1||duration_minutes>720)throw new ApiError(400,'Hora HH:mm y duración de 1 a 720 minutos.');
 const [h,m]=start_time.split(':').map(Number), end=h*60+m+duration_minutes;
 return {name:name.trim(),description:description.trim(),weekdays:[...weekdays].sort((a,b)=>a-b),start_time,duration_minutes,end_time:`${String(Math.floor(end/60)%24).padStart(2,'0')}:${String(end%60).padStart(2,'0')}`,next_day:end>=1440,timezone,ready_for_ai:true,saved:false};
}
export function stateOf(row,now){
 if(['completed','verifying','technical_error','missed'].includes(row.status))return row.status;
 if(now>=Date.parse(row.evidence_deadline_at))return 'missed';
 if(row.status==='rejected')return 'rejected';
 if(now>=Date.parse(row.scheduled_end_at))return 'awaiting_evidence';
 if(now>=Date.parse(row.scheduled_start_at))return 'in_progress';
 return 'scheduled';
}
export function bogotaDay(now){const local=new Date(now-5*3600000);return Date.UTC(local.getUTCFullYear(),local.getUTCMonth(),local.getUTCDate(),5);}
export function routineService(sb,clock=Date.now){return {
 async list(user,token){const owner=encodeURIComponent(user.id);const [routines,schedules]=await Promise.all([
 sb(`/rest/v1/routines?user_id=eq.${owner}&active=eq.true&select=id,name,description,category,verification_method,points,created_at&order=created_at.desc&limit=100`,{token}),
 sb(`/rest/v1/routine_schedules?user_id=eq.${owner}&select=routine_id,weekday,start_time,duration_minutes,timezone&order=weekday&limit=700`,{token})]);
 return {routines:routines.map(r=>({...r,schedules:schedules.filter(s=>s.routine_id===r.id)})),server_now:new Date(clock()).toISOString()};},
 async today(user,token){const now=clock(),start=bogotaDay(now),end=start+86400000;const owner=encodeURIComponent(user.id);
 const rows=await sb(`/rest/v1/routine_occurrences?user_id=eq.${owner}&scheduled_start_at=lt.${encodeURIComponent(new Date(end).toISOString())}&evidence_deadline_at=gt.${encodeURIComponent(new Date(start).toISOString())}&select=id,routine_id,scheduled_start_at,scheduled_end_at,evidence_deadline_at,status,routines(name)&order=scheduled_start_at&limit=100`,{token});
 return {occurrences:rows.map(r=>({...r,scheduled_start_at:new Date(r.scheduled_start_at).toISOString(),scheduled_end_at:new Date(r.scheduled_end_at).toISOString(),evidence_deadline_at:new Date(r.evidence_deadline_at).toISOString(),name:r.routines?.name||'Rutina',status:stateOf(r,now),routines:undefined})),server_now:new Date(now).toISOString(),timezone};}
};}
