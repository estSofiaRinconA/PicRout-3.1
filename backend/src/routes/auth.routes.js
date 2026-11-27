import {Router} from 'express';
export function authRoutes(auth,protect,wrap){const r=Router();
 r.post('/register',wrap(async(req,res)=>res.status(201).json(await auth.register(req.body))));
 r.post('/login',wrap(async(req,res)=>res.json(await auth.login(req.body))));
 r.post('/refresh',wrap(async(req,res)=>res.json(await auth.refresh(req.body))));
 r.post('/forgot-password',wrap(async(req,res)=>res.json(await auth.forgot(req.body))));
 r.post('/reset-password',wrap(async(req,res)=>res.json(await auth.reset(req.body))));
 r.post('/logout',protect,wrap(async(req,res)=>res.json(await auth.logout(req.token))));
 return r;}
