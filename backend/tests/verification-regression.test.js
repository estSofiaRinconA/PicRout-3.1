import test from 'node:test';
import assert from 'node:assert/strict';
import {verificationService} from '../src/services/verification.js';
import {ApiError} from '../src/config/supabase.js';
const id='12345678-1234-1234-1234-123456789abc', user={id:'fixture-owner'};
const now=Date.parse('2026-11-28T15:10:00Z');
const questions=Array.from({length:5},(_,i)=>({question:`Pregunta de prueba ${i+1}`,options:['A','B','C','D'],correct_index:0}));
// Synthetic structural JPEG fixture: no personal photo, no external transport.
const image=Buffer.from('ffd8ffc0000b080001000101011100ffda0008010100003f0000ffd9','hex').toString('base64');
function fixture(method,{claimError,generateError,storeError}={}){
 const calls=[];let status='ready',round=0,action=null,uploaded=false,operation;let stored=[];
 const admin=async(path,{body}={})=>{
  calls.push(path.split('?')[0]);
  if(path.endsWith('/picrout_claim_verification')){
   assert.equal(body.p_user,user.id);assert.equal(body.p_id,id);operation=body.p_operation;
   if(claimError)throw claimError;
   action=body.p_action;status='processing';if(action==='quiz_generate'){assert.equal(body.p_hash,null);round++;}else assert.match(body.p_hash,/^[a-f0-9]{64}$/);
   return {action,method,path:'fixture.jpg',name:'Prueba',description:'Objeto ficticio',criteria:'Prueba'};
  }
  if(path.endsWith('/picrout_store_quiz')){assert.equal(body.p_operation,operation);if(storeError)return false;stored=body.p_questions;status='ready';return true;}
  if(path.endsWith('/picrout_mark_uploaded')){assert.equal(body.p_operation,operation);uploaded=true;return true;}
  if(path.endsWith('/picrout_finish_verification')){assert.equal(body.p_operation,operation);status=body.p_result==='accepted'?'completed':body.p_result;return true;}
  if(path.includes('/verification_requests?'))return [{id,occurrence_id:id,method,status,round,action,candidate_path:uploaded?'fixture.jpg':null}];
  if(path.includes('/routine_occurrences?'))return [{routine_id:id,scheduled_start_at:'2026-11-28T15:00:00Z',scheduled_end_at:'2026-11-28T15:05:00Z',evidence_deadline_at:'2026-11-28T15:20:00Z'}];
  if(path.includes('/routines?'))return [{name:'Prueba',points:5}];
  if(path.includes('/quiz_questions?'))return stored.map((q,i)=>({...q,position:i+1}));
  if(path.includes('/verification_photos?'))return [{uploaded}];
  throw new Error('Unexpected fixture call');
 };
 const storage={put:async(path,bytes)=>{assert.equal(path,'fixture.jpg');assert.ok(Buffer.isBuffer(bytes));calls.push('storage.put');}};
 const generate=async(_prompt,_data,images)=>{calls.push('mock.generate');if(generateError)throw new Error('fixture failure');if(method==='quiz')return {safe:true,questions};assert.equal(images.length,1);return {safe:true,accepted:true,reason:'Objeto ficticio correcto.'};};
 return {service:verificationService(admin,storage,generate,()=>now),calls};
}
test('regresion: cuestionario simulado se guarda y no expone respuestas',async()=>{const {service,calls}=fixture('quiz');const r=await service.quiz(user,id,{action:'generate'});assert.equal(r.questions.length,5);assert.ok(r.questions.every(q=>!('correct_index' in q)));assert.equal(r.round,1);assert.ok(calls.includes('/rest/v1/rpc/picrout_store_quiz'));assert.equal(r.server_now,new Date(now).toISOString());});
test('regresion: foto sintetica se almacena antes de evaluar',async()=>{const {service,calls}=fixture('single_photo');const r=await service.photo(user,id,{stage:'final',image,acknowledged:true});assert.equal(r.status,'completed');assert.equal(r.points,5);assert.ok(calls.indexOf('storage.put')<calls.indexOf('mock.generate'));});
test('regresion: conflicto RPC no evalua ni intenta finalizar',async()=>{const {service,calls}=fixture('quiz',{claimError:new ApiError(409,'Conflicto')});await assert.rejects(service.quiz(user,id,{action:'generate'}),{status:409});assert.equal(calls.length,1);});
test('regresion: fallo de evaluacion deja estado tecnico recuperable',async()=>{const {service}=fixture('quiz',{generateError:true});await assert.rejects(service.quiz(user,id,{action:'generate'}),{status:503});const r=await service.get(user,id);assert.equal(r.status,'technical_error');assert.equal(r.can_retry,true);});
test('regresion: fallo de guardado no se presenta como aceptacion',async()=>{const {service}=fixture('quiz',{storeError:true});await assert.rejects(service.quiz(user,id,{action:'generate'}),{status:503});assert.equal((await service.get(user,id)).status,'technical_error');});
