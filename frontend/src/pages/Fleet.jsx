import { useState, useEffect } from 'react';
import { api, explain } from '../api/client';

export default function Fleet() {
  const [vessels,setVessels]=useState([]);
  const [id,setId]=useState('');
  const [history,setHistory]=useState([]);
  const [message,setMessage]=useState('');
  useEffect(()=>{ api.get('/api/vessels').then(r=>setVessels(r.data)).catch(e=>setMessage(explain(e))); },[]);
  async function add(event) {
    event.preventDefault();
    const form = event.target;
    const vessel = Object.fromEntries(new FormData(form));
    try {
      const r=await api.post('/api/vessels',{...vessel,crew:Number(vessel.crew)});
      setVessels([{...vessel,id:r.data},...vessels]);
      setId(String(r.data)); setHistory([]); setMessage('Vessel registered.'); form.reset();
    } catch(e) {setMessage(explain(e));}
  }
  async function select(value) {
    setId(value); setHistory([]);
    try { if(value) setHistory((await api.get('/api/vessels/'+value+'/history')).data); }
    catch(e) { setMessage(explain(e)); }
  }
  async function report(event) {
    event.preventDefault();
    const f=new FormData(event.target);
    try {
      const r=await api.post('/api/vessels/'+id+'/positions',{lat:Number(f.get('lat')),lng:Number(f.get('lng'))});
      setMessage(r.data.length?'Sample zone alert · '+r.data.join(', '):'Position recorded. No sample zone alerts.');
      await select(id);
    } catch(e){setMessage(explain(e));}
  }
  return <section><h1>Vessel log</h1><p>Use training coordinates only. Reports are stored with your account.</p>
    <div className="columns">
      <form onSubmit={add}><h2>Register a vessel</h2>
        <label>Vessel name<input name="name" required maxLength={100}/></label>
        <label>Crew size<input type="number" name="crew" required min={1} defaultValue={3}/></label>
        <button>Register</button>
      </form>
      <form onSubmit={report}><h2>Check a position</h2>
        <select value={id} onChange={e=>select(e.target.value)} required aria-label="Vessel">
          <option value="">Choose vessel</option>{vessels.map(v=><option key={v.id} value={v.id}>{v.name}</option>)}
        </select>
        <label>Latitude<input name="lat" type="number" min="-90" max="90" step="any" required defaultValue="19.0"/></label>
        <label>Longitude<input name="lng" type="number" min="-180" max="180" step="any" required defaultValue="72.8"/></label>
        <button>Record position</button>
      </form>
    </div>
    <p role="status">{message}</p>
    {history.map(h=><div key={h.id} className="panel">{new Date(h.recorded_at).toLocaleString()} · {h.lat}, {h.lng} · {h.alerts} alerts</div>)}
  </section>;
}
