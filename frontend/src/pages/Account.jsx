import { useEffect, useState } from 'react';
import { api, authenticate, explain, logout } from '../api/client';

export default function Account({user}) {
  const [mode,setMode] = useState('login');
  const [error,setError] = useState('');
  const [users,setUsers] = useState([]);
  useEffect(() => {
    if (user?.role === 'ADMIN') api.get('/api/admin/users').then(r => setUsers(r.data)).catch(e => setError(explain(e)));
  },[user?.role]);
  async function submit(event) {
    event.preventDefault();
    setError('');
    try { await authenticate(mode,Object.fromEntries(new FormData(event.target))); }
    catch(e) { setError(explain(e)); }
  }
  async function update(id,role) {
    try {
      await api.put('/api/admin/users/'+id+'/role',null,{params:{role}});
      setUsers(users.map(item => item.id===id ? {...item,role} : item));
    } catch(e) { setError(explain(e)); }
  }
  return <section className="narrow">
    <h1>{user ? 'Your account' : mode==='login' ? 'Sign in' : 'Create account'}</h1>
    {error && <p role="alert">{error}</p>}
    {user ? <>
      <p>{user.email} · {user.role}</p>
      <button onClick={()=>logout().catch(e=>setError(explain(e)))}>Sign out</button>
      {users.map(item=><div key={item.id} className="panel">{item.email}
        <select aria-label={'Role for '+item.email} disabled={item.email===user.email}
          value={item.role} onChange={e=>update(item.id,e.target.value)}>
          {['FISHERMAN','RESEARCHER','OPERATOR','ADMIN'].map(r=><option key={r}>{r}</option>)}
        </select></div>)}
    </> : <>
      <p>Use a test email and a unique password. Sessions stay in this tab until refresh.</p>
      <form onSubmit={submit}>
        <label>Email<input name="email" type="email" required autoComplete="username"/></label>
        <label>Password · 12 characters minimum<input name="password" type="password" required minLength={12} maxLength={72}
          autoComplete={mode==='login'?'current-password':'new-password'}/></label>
        <button>{mode==='login'?'Sign in':'Create account'}</button>
      </form>
      <button className="subtle" onClick={()=>{setMode(mode==='login'?'register':'login');setError('');}}>
        {mode==='login'?'Create a new account':'Already registered? Sign in'}</button>
    </>}
  </section>;
}
