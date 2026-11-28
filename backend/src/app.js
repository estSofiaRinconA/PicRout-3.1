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
import {analysisService} from './services/ai.js';
import {creationService} from './services/creation.js';
import {verificationService} from './services/verification.js';
import {routineManagement} from './services/routine-management.js';
import {gamificationService} from './services/gamification.js';
import {provider} from './services/provider.js';
export function createApp(sb,{trustProxy=false,admin,storage,generate=provider(),aiEnabled=true}={}){
 const app=express();app.disable('x-powered-by');if(trustProxy)app.set('trust proxy',1);app.use(helmet());app.use((req,res,next)=>express.json({limit:/^\/api\/v1\/verification\/[0-9a-f-]+\/photos$/i.test(req.path)?'1500kb':'16kb'})(req,res,next));app.use((req,res,next)=>{res.set('Cache-Control','no-store');if(req.body===undefined||req.body===null)req.body={};next();});
 const wrap=fn=>(req,res,next)=>Promise.resolve(fn(req,res,next)).catch(next);
 const auth=authService(sb),profile=profileService(sb);
 const protect=wrap(async(req,res,next)=>{const header=req.get('authorization')||'';if(!header.startsWith('Bearer '))throw new ApiError(401,'Inicia sesión.');req.token=tokenOf(header.slice(7));req.user=await auth.user(req.token);next();});
 app.get('/api/v1/health',(req,res)=>res.json({status:'ok',service:'picrout-api',version:'3.1.0',phase:4}));
 app.get('/api/v1/health/db',wrap(async(req,res)=>{await sb('/rest/v1/profiles?select=id&limit=0');res.json({database:'connected'});}));
 app.use('/api/v1/auth',rateLimit({windowMs:60000,limit:20,standardHeaders:'draft-7',legacyHeaders:false,message:{message:'Demasiados intentos. Espera un momento.'}}),authRoutes(auth,protect,wrap));
 app.use('/api/v1/profile',profileRoutes(profile,protect,wrap));
 const requireAI=(req,res,next)=>aiEnabled?next():next(new ApiError(503,'La IA aún no está habilitada para este proyecto.'));
 const creation=admin?creationService(admin):null;
 const routines=routineService(sb);
 const limiter=rateLimit({windowMs:60000,limit:12,standardHeaders:'draft-7',legacyHeaders:false,message:{message:'Demasiadas solicitudes. Intenta nuevamente.'}});
 if(admin){
  const game=gamificationService(admin);
  app.get('/api/v1/progress',protect,wrap(async(req,res)=>res.json(await game.progress(req.user))));
  app.post('/api/v1/rewards/redeem',protect,limiter,wrap(async(req,res)=>res.json(await game.redeem(req.user,req.body))));
  app.post('/api/v1/rewards/equip',protect,limiter,wrap(async(req,res)=>res.json(await game.equip(req.user,req.body))));
  const management=routineManagement(admin);
  app.patch('/api/v1/routines/:id',protect,limiter,wrap(async(req,res)=>res.json(await management.edit(req.user,req.params.id,req.body))));
  app.delete('/api/v1/routines/:id',protect,limiter,wrap(async(req,res)=>res.json(await management.remove(req.user,req.params.id))));
  const analyze=analysisService(admin,generate);
  app.post('/api/v1/ai/analyze',protect,limiter,requireAI,wrap(async(req,res)=>res.json(await analyze(req.user,req.body))));
  app.post('/api/v1/routines',protect,limiter,wrap(async(req,res)=>res.status(201).json(await creation.create(req.user,req.body))));
  if(storage){const v=verificationService(admin,storage,generate);const base='/api/v1/verification';
   app.post(base+'/start',protect,limiter,wrap(async(req,res)=>res.json(await v.start(req.user,req.body))));
   app.get(base+'/:id',protect,wrap(async(req,res)=>res.json(await v.get(req.user,req.params.id))));
   app.get(base+'/:id/initial',protect,wrap(async(req,res)=>res.json(await v.initial(req.user,req.params.id))));
   app.post(base+'/:id/photos',protect,limiter,requireAI,wrap(async(req,res)=>res.json(await v.photo(req.user,req.params.id,req.body))));
   app.post(base+'/:id/retry',protect,limiter,requireAI,wrap(async(req,res)=>res.json(await v.retry(req.user,req.params.id))));
   app.post(base+'/:id/quiz',protect,limiter,requireAI,wrap(async(req,res)=>res.json(await v.quiz(req.user,req.params.id,req.body))));
  }
 }
 app.use('/api/v1/routines',routineRoutes({...routines,today:async(user,token)=>{if(creation)await creation.generate(user);return routines.today(user,token);}},protect,wrap));
 app.use((req,res)=>res.status(404).json({message:'Ruta no encontrada.'}));
 app.use((err,req,res,next)=>{const status=err instanceof ApiError?err.status:err.type==='entity.parse.failed'?400:err.type==='entity.too.large'?413:500;res.status(status).json({message:err instanceof ApiError?err.message:status===400?'JSON inválido.':status===413?'Solicitud demasiado grande.':'Error interno del servidor.'});});
 return app;
}
