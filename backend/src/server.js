import {readConfig} from './config/env.js';
import {createSupabase} from './config/supabase.js';
import {createApp} from './app.js';
if(process.env.RENDER!=='true'){try{process.loadEnvFile();}catch(e){if(e.code!=='ENOENT')throw e;}}
const config=readConfig();const server=createApp(createSupabase(config),{trustProxy:process.env.RENDER==='true'}).listen(config.port,'0.0.0.0',()=>console.log('PicRout API lista en puerto '+config.port));
for(const signal of ['SIGTERM','SIGINT'])process.once(signal,()=>server.close());
