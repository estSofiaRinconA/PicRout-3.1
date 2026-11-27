import {readConfig} from './config/env.js';
import {createSupabase} from './config/supabase.js';
import {evidenceStorage} from './services/evidence-storage.js';
import {createApp} from './app.js';
if(process.env.RENDER!=='true'){try{process.loadEnvFile();}catch(e){if(e.code!=='ENOENT')throw e;}}
const config=readConfig();const privileged={url:config.url,key:process.env.SUPABASE_SERVICE_ROLE_KEY};if(!privileged.key)throw new Error('Configura SUPABASE_SERVICE_ROLE_KEY');const server=createApp(createSupabase(config),{trustProxy:process.env.RENDER==='true',aiEnabled:process.env.AI_PROVIDER_APPROVED==='true'&&Boolean(process.env.GROQ_API_KEY),admin:createSupabase(privileged),storage:evidenceStorage(privileged)}).listen(config.port,'0.0.0.0',()=>console.log('PicRout API lista en puerto '+config.port));
for(const signal of ['SIGTERM','SIGINT'])process.once(signal,()=>server.close());
