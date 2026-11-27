import {ApiError} from '../config/supabase.js';
// Contrato estándar chat/completions; solo un proveedor autorizado por la institución.
export function provider(env=process.env,transport=fetch){return async (system,data,images=[])=>{
 const fail=()=>new ApiError(503,'Servicio de IA no disponible. Intenta nuevamente.');
 if(env.AI_PROVIDER_APPROVED!=='true'||!env.GROQ_API_KEY)throw fail();
 try{
 const url=new URL('https://api.groq.com/openai/v1/chat/completions');if(url.protocol!=='https:'||url.username||url.password||url.search||url.hash)throw fail();
 const content=[{type:'text',text:JSON.stringify(data)},...images.map(data=>({type:'image_url',image_url:{url:'data:image/jpeg;base64,'+data}}))];
 const res=await transport(url,{method:'POST',headers:{Authorization:'Bearer '+env.GROQ_API_KEY,'Content-Type':'application/json'},signal:AbortSignal.timeout(35000),body:JSON.stringify({model:env.GROQ_MODEL||'qwen/qwen3.8-27b',messages:[{role:'system',content:system},{role:'user',content}],response_format:{type:'json_object'},temperature:0.2,max_completion_tokens:4096})});
 if(!res.ok)throw fail();const json=await res.json();const choice=json.choices?.[0];if(choice?.finish_reason!=='stop'||typeof choice.message?.content!=='string')throw fail();return JSON.parse(choice.message.content);
 }catch{throw fail();}
};}
