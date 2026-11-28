import test from 'node:test';import assert from 'node:assert/strict';import {validateAnalysis,analysisService} from '../src/services/ai.js';
import {provider} from '../src/services/provider.js';
const good={safe:true,category:'Estudio',difficulty:'medium',method:'quiz',criteria:'Comprensión de un tema',points:999};
test('escala controlada por servidor',()=>assert.equal(validateAnalysis(good).points,10));
test('rechaza rutina insegura',()=>assert.throws(()=>validateAnalysis({safe:false}),{status:422}));
for(const bad of [{method:'manual'},{category:'inventada'},{difficulty:'toString'},{criteria:''},{safe:undefined}])test('respuesta inválida '+JSON.stringify(bad),()=>assert.throws(()=>validateAnalysis({...good,...bad}),{status:503}));
test('sin configuración no simula IA',async()=>assert.rejects(provider({})('prompt',{}),{status:503}));
test('proveedor HTTP fallido',async()=>assert.rejects(provider({AI_PROVIDER_APPROVED:'true',GROQ_API_KEY:'fake'},async()=>({ok:false}))('prompt',{}),{status:503}));
test('análisis vinculado al usuario y no expone dificultad',async()=>{const service=analysisService(async(path,opt)=>{assert.equal(opt.body.user_id,'owner');assert.equal(opt.body.points,10);return [{id:'analysis'}]},async()=>good);const result=await service({id:'owner'},{name:'Leer',description:'Capítulo',weekdays:[1],start_time:'08:00',duration_minutes:30,points:999});assert.deepEqual(result,{analysis_id:'analysis',category:'Estudio',points:10,method:'quiz'});});
