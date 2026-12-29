import { useCallback, useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ArrowRight,
  CalendarDays,
  ChevronDown,
  ChevronRight,
  MapPin,
  Map,
  Fish,
  X,
  Clock3,
  RefreshCw,
  Store,
  ArrowUpRight,
} from 'lucide-react';
import { getMarketPrices } from '../api/marketApi';
import { getWeatherByCoords } from '../api/weatherApi';
import { getAllZones } from '../api/zoneApi';
import { ports, formatDate } from '../ports';
import { useLoad } from '../useLoad';
import Conditions from '../components/Conditions';
import Load from '../components/Load';
import ZoneMap from '../components/ZoneMap';

function Clock() {
  const [now, setNow] = useState(() => new Date());
  useEffect(() => {
    const tick = setInterval(() => setNow(new Date()), 10000);
    return () => clearInterval(tick);
  }, []);
  return (
    <div className="stamp">
      <CalendarDays />
      {formatDate(now, { weekday: 'short', day: 'numeric', month: 'short', year: 'numeric' })}
      <span>
        <Clock3 />
        {formatDate(now, { hour: 'numeric', minute: '2-digit' })} IST
      </span>
    </div>
  );
}

function WeatherBanner() {
  const [port, setPort] = useState(
    () => ports.find((p) => p.name === localStorage.getItem('port')) || ports[0],
  );
  const query = useLoad(useCallback(() => getWeatherByCoords(port.lat, port.lng), [port]));
  return (
    <section className="hero" aria-label="Local weather">
      <div className="location-row">
        <label className="location">
          <MapPin />
          {port.name}, {port.state}
          <ChevronDown />
          <select
            aria-label="Weather location"
            value={port.name}
            onChange={(e) => {
              setPort(ports.find((p) => p.name === e.target.value));
              localStorage.setItem('port', e.target.value);
            }}
          >
            {ports.map((p) => (
              <option key={p.name} value={p.name}>
                {p.name}, {p.state}
              </option>
            ))}
          </select>
        </label>
        <button
          className="refresh"
          title="Refresh weather"
          aria-label="Refresh weather"
          disabled={query.loading}
          onClick={query.retry}
        >
          <RefreshCw />
        </button>
      </div>
      <div aria-live="polite">
        <Load query={query} name="weather">
          {(reading) => <Conditions reading={reading} />}
        </Load>
      </div>
      <Link className="weather-link" to={'/marine-weather?port=' + port.name}>
        View weather map <ArrowUpRight />
      </Link>
    </section>
  );
}

function Illustration({ name }) {
  const row = ['anchov', 'bombay', 'mackerel', 'sardine'].findIndex((s) =>
    name.toLowerCase().includes(s),
  );
  return row < 0 ? (
    <Fish />
  ) : (
    <span
      aria-hidden="true"
      className="fish-art"
      style={{ backgroundPosition: 'center ' + (row * 100) / 3 + '%' }}
    />
  );
}

function PriceDetails({ item, close }) {
  const modal = useRef(null);
  const [kg, setKg] = useState('1');
  useEffect(() => {
    const el = modal.current;
    el.showModal();
    return () => el.close();
  }, []);
  return (
    <dialog
      ref={modal}
      aria-label={item.fishName}
      onCancel={close}
      onClick={(e) => {
        if (e.target === modal.current) close();
      }}
    >
      <div className="quote">
        <button autoFocus className="icon" aria-label="Close" onClick={close}>
          <X />
        </button>
        <Illustration name={item.fishName} />
        <h2>{item.fishName}</h2>
        <p>
          ₹{item.minPrice} – ₹{item.maxPrice} {item.unit} · {item.source}
        </p>
        {item.unit === 'per kg' && (
          <label>
            Weight (kg)
            <input
              type="number"
              min="0.1"
              step="0.1"
              max="10000"
              value={kg}
              onChange={(e) => setKg(e.target.value)}
            />
            <output>
              {kg > 0 && kg <= 10000
                ? 'Estimated total   ₹' +
                  (kg * item.minPrice).toLocaleString('en-IN') +
                  ' – ₹' +
                  (kg * item.maxPrice).toLocaleString('en-IN')
                : 'Enter a weight up to 10,000 kg'}
            </output>
          </label>
        )}
        <small>Illustrative prices only. Actual market rates may vary.</small>
      </div>
    </dialog>
  );
}

function Market() {
  const prices = useLoad(getMarketPrices);
  const [selected, setSelected] = useState(null);
  return (
    <section className="panel market">
      <div className="panel-head">
        <h2>
          <Store />
          Market prices
        </h2>
        <span className="badge">Sample data</span>
      </div>
      <Load query={prices} name="prices">
        {(items) =>
          items.length ? (
            <div className="prices">
              <div className="labels">
                <span>Fish</span>
                <span>Price range</span>
              </div>
              {items.map((item) => (
                <button key={item.id} className="price" onClick={() => setSelected(item)}>
                  <Illustration name={item.fishName} />
                  <span>{item.fishName.split(' (')[0]}</span>
                  <span>
                    ₹{item.minPrice} – ₹{item.maxPrice}
                    <small>{item.unit}</small>
                  </span>
                  <ChevronRight />
                </button>
              ))}
            </div>
          ) : (
            <p className="placeholder">No prices recorded yet.</p>
          )
        }
      </Load>
      {selected && <PriceDetails item={selected} close={() => setSelected(null)} />}
    </section>
  );
}

export default function Home() {
  const zones = useLoad(getAllZones);
  return (
    <>
      <div className="page-head">
        <h1>Coastal overview</h1>
        <Clock />
      </div>
      <WeatherBanner />
      <div className="overview">
        <section className="panel map-panel">
          <div className="panel-head">
            <h2>
              <Map />
              Fishing zones
            </h2>
            <Link to="/fishing-zones">
              Explore zones <ArrowRight />
            </Link>
          </div>
          <Load query={zones} name="zones">
            {(rows) => <ZoneMap zones={rows} compact />}
          </Load>
        </section>
        <Market />
      </div>
    </>
  );
}
