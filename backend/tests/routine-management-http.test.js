import test from 'node:test';import assert from 'node:assert/strict';import {createApp} from '../src/app.js';
const id='12345678-1234-1234-1234-123456789abc';
test('gestión HTTP: autenticación, inmutabilidad, propietario y eliminación',async()=>{
 const calls=[];const app=createApp(async path=>path==='/auth/v1/user'?{id:'owner'}:[],{admin:async(path,o)=>{calls.push(o.body);return{id};},aiEnabled:false});
 const server=app.listen(0,'127.0.0.1');await new Promise(r=>server.once('listening',r));const url=`http://127.0.0.1:${server.address().port}/api/v1/routines/${id}`;
 const headers={Authorization:'Bearer jwt','Content-Type':'application/json'},draft={weekdays:[5],start_time:'14:00',duration_minutes:30};
 try{assert.equal((await fetch(url,{method:'DELETE'})).status,401);assert.equal((await fetch(url,{method:'PATCH',headers,body:JSON.stringify({...draft,name:'cambio'})})).status,400);assert.equal(calls.length,0);assert.equal((await fetch(url,{method:'PATCH',headers,body:JSON.stringify(draft)})).status,200);assert.equal((await fetch(url,{method:'DELETE',headers})).status,200);assert.deepEqual(calls,[{p_user:'owner',p_routine:id,p_schedule:draft},{p_user:'owner',p_routine:id,p_schedule:null}]);}finally{server.close();}
});
