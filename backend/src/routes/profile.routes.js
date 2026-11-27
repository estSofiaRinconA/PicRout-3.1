import {Router} from 'express';
export function profileRoutes(profile,protect,wrap){const r=Router();r.use(protect);r.get('/',wrap(async(req,res)=>res.json(await profile.get(req.user,req.token))));r.patch('/',wrap(async(req,res)=>res.json(await profile.update(req.user,req.token,req.body))));return r;}
