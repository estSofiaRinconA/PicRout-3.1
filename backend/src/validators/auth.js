import {ApiError} from '../config/supabase.js';
const fail=(message)=>{throw new ApiError(400,message);};
export function emailOf(v){if(typeof v!=='string'||v.length>254||!/^\S+@[^\s@]+\.[^\s@]+$/.test(v.trim())) fail('Correo electrónico inválido.');return v.trim().toLowerCase();}
export function passwordOf(v, strong=true){if(typeof v!=='string'||v.length>(128)||v.length<(strong?8:1)) fail('La contraseña debe tener al menos 8 caracteres.');return v;}
export function nameOf(v){if(typeof v!=='string'||v.trim().length<2||v.trim().length>80)fail('El nombre debe tener entre 2 y 80 caracteres.');return v.trim();}
export function codeOf(v){if(typeof v!=='string'||!/^\d{6}$/.test(v))fail('Ingresa el código de seis dígitos.');return v;}
export function tokenOf(v){if(typeof v!=='string'||!v||v.length>8192)throw new ApiError(401,'Sesión inválida.');return v;}
