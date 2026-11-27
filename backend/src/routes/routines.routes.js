import {Router} from 'express';
import {preview} from '../services/routines.js';
export function routineRoutes(service,protect,wrap){const r=Router();r.use(protect);
 r.get('/',wrap(async(req,res)=>res.json(await service.list(req.user,req.token))));
 r.get('/today',wrap(async(req,res)=>res.json(await service.today(req.user,req.token))));
 r.post('/preview',wrap(async(req,res)=>res.json(preview(req.body))));
 return r;
}
