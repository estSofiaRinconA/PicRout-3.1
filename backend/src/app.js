import express from 'express';
import helmet from 'helmet';
import rateLimit from 'express-rate-limit';
import {authService} from './services/auth.js';
import {profileService} from './services/profile.js';
import {authRoutes} from './routes/auth.routes.js';
import {profileRoutes} from './routes/profile.routes.js';
import {routineRoutes} from './routes/routines.routes.js';
import {routineService} from './services/routines.js';
import {ApiError} from './config/supabase.js';
import {tokenOf} from './validators/auth.js';
export function createApp(sb,{trustProxy=false}={}){
 const app=express();app.disable('x-powered-by');if(trustProxy)app.set('trust proxy',1);app.use(helmet());app.use(express.json({limit:'16kb'}));app.use((req,res,next)=>{res.set('Cache-Control','no-store');if(req.body===undefined||req.body===null)req.body={};next();});
 const wrap=fn=>(req,res,next)=>Promise.resolve(fn(req,res,next)).catch(next);
 const auth=authService(sb),profile=profileService(sb);
 const protect=wrap(async(req,res,next)=>{const header=req.get('authorization')||'';if(!header.startsWith('Bearer '))throw new ApiError(401,'Inicia sesión.');req.token=tokenOf(header.slice(7));req.user=await auth.user(req.token);next();});
 app.get('/api/v1/health',(req,res)=>res.json({status:'ok',service:'picrout-api',version:'3.1.0',phase:2}));
 app.get('/api/v1/health/db',wrap(async(req,res)=>{await sb('/rest/v1/profiles?select=id&limit=0');res.json({database:'connected'});}));
 app.use('/api/v1/auth',rateLimit({windowMs:60000,limit:20,standardHeaders:'draft-7',legacyHeaders:false,message:{message:'Demasiados intentos. Espera un momento.'}}),authRoutes(auth,protect,wrap));
 app.use('/api/v1/profile',profileRoutes(profile,protect,wrap));
 app.use('/api/v1/routines',routineRoutes(routineService(sb),protect,wrap));
 app.use((req,res)=>res.status(404).json({message:'Ruta no encontrada.'}));
 app.use((err,req,res,next)=>{const status=err instanceof ApiError?err.status:err.type==='entity.parse.failed'?400:err.type==='entity.too.large'?413:500;res.status(status).json({message:err instanceof ApiError?err.message:status===400?'JSON inválido.':status===413?'Solicitud demasiado grande.':'Error interno del servidor.'});});
 return app;
}
