import {emailOf,passwordOf,nameOf,codeOf,tokenOf} from '../validators/auth.js';
import {ApiError} from '../config/supabase.js';
const session=(d)=>({access_token:d.access_token,refresh_token:d.refresh_token,expires_in:d.expires_in});
export function authService(sb){return {
 async register(b){const email=emailOf(b.email),password=passwordOf(b.password),name=nameOf(b.name);const d=await sb('/auth/v1/signup',{method:'POST',body:{email,password,data:{name}}});return {message:'Registro recibido. Revisa tu correo si se requiere confirmación.',session:d.access_token?session(d):null};},
 async login(b){const email=emailOf(b.email),password=passwordOf(b.password,false);try{return session(await sb('/auth/v1/token?grant_type=password',{method:'POST',body:{email,password}}));}catch(e){if(e.status===400||e.status===401)throw new ApiError(401,'Credenciales incorrectas o correo sin confirmar.');throw e;}},
 async refresh(b){try{return session(await sb('/auth/v1/token?grant_type=refresh_token',{method:'POST',body:{refresh_token:tokenOf(b.refresh_token)}}));}catch(e){if(e.status===400)throw new ApiError(401,'Sesión expirada.');throw e;}},
 async forgot(b){const email=emailOf(b.email);try{await sb('/auth/v1/recover',{method:'POST',body:{email}});}catch(e){if(e.status!==400&&e.status!==401)throw e;}return {message:'Si la cuenta existe, recibirás un código por correo.'};},
 async reset(b){const email=emailOf(b.email),token=codeOf(b.code),password=passwordOf(b.new_password);const d=await sb('/auth/v1/verify',{method:'POST',body:{email,token,type:'recovery'}});if(!d.access_token)throw new ApiError(400,'Código inválido o expirado.');await sb('/auth/v1/user',{method:'PUT',token:d.access_token,body:{password}});try{await sb('/auth/v1/logout?scope=global',{method:'POST',token:d.access_token});}catch(e){if(e.status!==401)return {message:'Contraseña actualizada. No se pudo confirmar el cierre de otras sesiones. Inicia sesión.'};}return {message:'Contraseña actualizada. Inicia sesión.'};},
 async user(token){const u=await sb('/auth/v1/user',{token});if(!u.id)throw new ApiError(401,'Sesión inválida.');return u;},
 async logout(token){await sb('/auth/v1/logout?scope=local',{method:'POST',token});return {message:'Sesión cerrada.'};}
};}
