import { useState,useEffect } from 'react';
import { api,explain } from '../api/client';

export default function FishDetect(){
  const [data,setData]=useState([]);
  const [selection,setSelection]=useState('');
  const [error,setError]=useState('');
  useEffect(()=>{api.get('/api/observations').then(r=>setData(r.data)).catch(e=>setError(explain(e)));},[]);
  const key=r=>r.species+' · '+r.region;
  const names=[...new Set(data.map(key))];
  const rows=data.filter(r=>key(r)===(selection||names[0]));
  const years=[...new Set(rows.map(r=>r.year))].sort((a,b)=>b-a);
  const count=y=>rows.filter(r=>r.year===y).reduce((n,r)=>n+Number(r.records),0);
  const peak=Math.max(1,...years.map(count));
  return <section>
    <h1>Species observations</h1>
    <p>Annual occurrence records by region. Reporting effort varies. Missing years have no records in this dataset.</p>
    {error && <p role="alert">{error}</p>}
    <select aria-label="Species and region" value={selection} onChange={e=>setSelection(e.target.value)}>
      {names.map(n=><option key={n}>{n}</option>)}
    </select>
    <div className="panel"><h2>Records by year</h2>
      {years.map(y=><div key={y} className="bar"><span>{y}</span><i style={{width:count(y)*100/peak+'%'}}/><b>{count(y)}</b></div>)}
    </div>
    <p>These counts cannot establish population size or extinction risk.</p>
    {[...new Set(rows.map(r=>r.source))].filter(url=>url.startsWith('https://')).map(url=>
      <a key={url} href={url} target="_blank" rel="noreferrer">Source · {new URL(url).hostname} ↗ </a>)}
  </section>;
}
