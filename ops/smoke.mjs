// Local, synthetic data only. Run via node --env-file=.env ops/smoke.mjs
import assert from 'node:assert/strict';
import { Client } from '../frontend/node_modules/@stomp/stompjs/esm6/index.js';
import { setTimeout as sleep } from 'node:timers/promises';
import { performance } from 'node:perf_hooks';
const origin='http://127.0.0.1:'+(process.env.APP_PORT || 8080);
const api=async(path,token,body,method=body?'POST':'GET',key)=>{
  const res=await fetch(origin+'/api/'+path,{method,headers:{
    ...(token && {Authorization:'Bearer '+token}), ...(body && {'Content-Type':'application/json'}),
    ...(key && {'Idempotency-Key':key})},body:JSON.stringify(body)});
  const text=await res.text();
  assert.ok(res.ok,path+' returned '+res.status);
  return text ? JSON.parse(text) : null;
};
const user=await api('auth/register',null,{email:crypto.randomUUID()+'@example.test',password:crypto.randomUUID()});
const admin=await api('auth/login',null,{email:process.env.ADMIN_EMAIL,password:process.env.ADMIN_PASSWORD});
let updates=0;
const client=new Client({brokerURL:origin.replace('http','ws')+'/live',reconnectDelay:0,
  onConnect:()=>client.subscribe('/topic/refresh',()=>updates++)});
client.activate();
try {
  for (let i=0;i<50 && !client.connected;i++) await sleep(100);
  assert.ok(client.connected,'STOMP handshake timed out');
  const token=user.accessToken;
  const vesselId=await api('vessels',token,{name:'Demo',crew:3});
  const zones=await api('vessels/'+vesselId+'/positions',token,{lat:19,lng:72.8});
  assert.ok(zones.includes('Mumbai Danger Zone'));
  const key=crypto.randomUUID();
  const data={incidentType:'ENGINE_FAILURE',severity:'HIGH',crewCount:3,latitude:19,longitude:72.8,connectionType:'WIFI',vesselId};
  const start=performance.now();
  const requests=await Promise.all(Array.from({length:8},()=>api('sos/start',token,data,'POST',key)));
  assert.equal(new Set(requests.map(s=>s.incidentId)).size,1);
  console.log('Eight concurrent retries, one incident, elapsed ms',Math.round(performance.now()-start));
  const id=requests[0].incidentId;
  const path='incidents/'+id;
  let row;
  for(let i=0;i<40;i++){
    row=(await api('incidents',token)).find(r=>r.id===id);
    if(row.status==='NOTIFIED') break;
    await sleep(500);
  }
  assert.equal(row.status,'NOTIFIED');
  for (const state of ['ACKNOWLEDGED','ASSIGNED','RESOLVED']) {
    await api(path+'?state='+state+'&version='+row.version++,admin.accessToken,undefined,'PUT');
  }
  const timeline=await api(path+'/events',token);
  assert.equal(timeline.length,5);
  for (let i=0;i<50 && !updates;i++) await sleep(100);
  console.log('Timeline',timeline.map(r=>r.state),'WebSocket updates',updates);
  assert.ok(updates>0);
} finally {
  await client.deactivate();
  await Promise.all([user,admin].map(s=>api('auth/logout',null,{refreshToken:s.refreshToken})));
}
