import { useEffect, useState, useRef } from 'react';
import { Client } from '@stomp/stompjs';
import { api, explain } from '../api/client';
import { startDistressProtocol } from '../api/sosApi';
import Account from './Account';

const actions = {
  CREATED: ['ESCALATED'],
  NOTIFIED: ['ACKNOWLEDGED', 'ESCALATED'],
  ESCALATED: ['ACKNOWLEDGED'],
  ACKNOWLEDGED: ['ASSIGNED', 'ESCALATED'],
  ASSIGNED: ['RESOLVED'],
};

export default function SOS({ user }) {
  const [rows, setRows] = useState([]);
  const [device, setDevice] = useState(false);
  const [events, setEvents] = useState([]);
  const [point, setPoint] = useState({ latitude: 19.076, longitude: 72.8777 });
  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);
  const pending = useRef(null);
  const operator = ['OPERATOR', 'ADMIN'].includes(user?.role);
  async function load() {
    try {
      setRows((await api.get('/api/incidents')).data);
    } catch (e) {
      setMessage(explain(e));
    }
  }
  useEffect(() => {
    if (!user) return;
    const url = new URL('/live', window.location.href);
    url.protocol = location.protocol === 'https:' ? 'wss:' : 'ws:';
    const client = new Client({
      brokerURL: url.href,
      reconnectDelay: 5000,
      onConnect: () => {
        client.subscribe('/topic/refresh', load);
        load();
      },
    });
    client.activate();
    const interval = setInterval(load, 20000);
    return () => {
      clearInterval(interval);
      client.deactivate();
    };
  }, [user]);

  function locate() {
    if (!navigator.geolocation) return setMessage('Location unavailable.');
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => {
        setDevice(true);
        setPoint({ latitude: coords.latitude, longitude: coords.longitude });
        setMessage('Location selected. Submitting stores it and shares it with drill operators.');
      },
      () => setMessage('Location unavailable. Check the coordinates before submitting.'),
      { timeout: 8000 },
    );
  }
  async function submit(event) {
    event.preventDefault();
    const data = Object.fromEntries(new FormData(event.target));
    const body = {
      ...data,
      ...point,
      crewCount: Number(data.crewCount),
      needsMedicalAid: !!data.needsMedicalAid,
    };
    const fingerprint = JSON.stringify(body);
    if (pending.current?.fingerprint !== fingerprint)
      pending.current = { fingerprint, key: crypto.randomUUID() };
    setBusy(true);
    try {
      const result = await startDistressProtocol(body, pending.current.key);
      pending.current = null;
      setMessage(
        result.message +
          ' Nearest sample station: ' +
          result.nearestStation.stationName +
          ' · ' +
          result.nearestStation.distanceKm +
          ' km',
      );
      await load();
    } catch (e) {
      setMessage(explain(e));
    } finally {
      setBusy(false);
    }
  }
  async function change(row, state) {
    try {
      await api.put('/api/incidents/' + row.id, null, { params: { state, version: row.version } });
      setMessage('Drill updated.');
      await load();
    } catch (e) {
      setMessage(explain(e));
      await load();
    }
  }
  return (
    <section>
      <h1>SOS training room</h1>
      <p className="warning">
        Simulation only. This app cannot contact rescue services or send distress signals.
      </p>
      {!user ? (
        <Account />
      ) : (
        <div className="columns">
          <form className="panel pad" onSubmit={submit}>
            <h2>New drill</h2>
            <label>
              Scenario
              <select name="incidentType">
                {[
                  'VESSEL_DISTRESS',
                  'MEDICAL_EMERGENCY',
                  'FIRE_ONBOARD',
                  'COLLISION',
                  'MAN_OVERBOARD',
                  'ENGINE_FAILURE',
                ].map((t) => (
                  <option key={t} value={t}>
                    {t.replaceAll('_', ' ')}
                  </option>
                ))}
              </select>
            </label>
            <label>
              Severity
              <select name="severity" defaultValue="HIGH">
                {['LOW', 'MODERATE', 'HIGH', 'CRITICAL'].map((t) => (
                  <option key={t}>{t}</option>
                ))}
              </select>
            </label>
            <label>
              Crew
              <input name="crewCount" type="number" required min="1" defaultValue="1" />
            </label>
            <label>
              <input name="needsMedicalAid" type="checkbox" /> Medical aid scenario
            </label>
            <label>
              Simulated connection
              <select name="connectionType">
                <option>WIFI</option>
                <option>SATELLITE</option>
              </select>
            </label>
            <p>
              {device ? 'Device location' : 'Sample location · Mumbai'}
              <br />
              {point.latitude.toFixed(4)}, {point.longitude.toFixed(4)}
            </p>
            <button type="button" className="subtle" onClick={locate}>
              Use device location
            </button>
            <small>
              Submitting shares the position with operators and saves it to drill history. Use sample
              data.
            </small>
            <button disabled={busy}>{busy ? 'Saving…' : 'Record simulation'}</button>
            <p role="status">{message}</p>
          </form>
          <div>
            <h2>{operator ? 'Operator queue' : 'My drills'}</h2>
            {!rows.length && <p>No simulations yet.</p>}
            {rows.map((row) => (
              <article className="panel pad" key={row.id}>
                <strong>
                  #{row.id} · {row.status}
                </strong>
                <p>
                  {row.incident_type.replaceAll('_', ' ')} · {row.severity}
                </p>
                <p>
                  {row.crew_count} crew · {row.latitude.toFixed(3)}, {row.longitude.toFixed(3)}
                </p>
                {row.needs_medical_aid && <p>Medical aid requested in drill</p>}
                {(operator
                  ? actions[row.status] || []
                  : ['CREATED', 'NOTIFIED', 'ESCALATED'].includes(row.status)
                    ? ['CANCELLED']
                    : []
                ).map((s) => (
                  <button key={s} onClick={() => change(row, s)}>
                    {s === 'ASSIGNED' ? 'Assign to me' : s}
                  </button>
                ))}
                <button
                  className="subtle"
                  onClick={() =>
                    api
                      .get('/api/incidents/' + row.id + '/events')
                      .then((r) => setEvents([row.id, r.data]))
                      .catch((e) => setMessage(explain(e)))
                  }
                >
                  Timeline
                </button>
                {events[0] === row.id &&
                  events[1].map((item, i) => (
                    <p key={i}>
                      {new Date(item.occurred_at).toLocaleTimeString()} · {item.state}
                    </p>
                  ))}
              </article>
            ))}
          </div>
        </div>
      )}
    </section>
  );
}
