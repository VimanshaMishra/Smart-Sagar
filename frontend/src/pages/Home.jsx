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
import { ports, formatDate, feedDate, readingTime } from '../ports';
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

function range(item, kg = 1) {
  const fmt = (value) => '₹' + (value * kg).toLocaleString('en-IN', { maximumFractionDigits: 2 });
  return item.minPrice === item.maxPrice
    ? fmt(item.minPrice)
    : fmt(item.minPrice) + ' – ' + fmt(item.maxPrice);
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
          {item.source} · {feedDate(item.date)}
        </p>
        {Object.entries(item.sizes).map(([size, value]) => (
          <p key={size} className="bar">
            {size}
            <strong>₹{value} per kg</strong>
          </p>
        ))}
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
            {kg >= 0.1 && kg <= 10000
              ? 'Estimated total ' + range(item, kg)
              : 'Enter a weight up to 10,000 kg'}
          </output>
        </label>
        <small>Estimate based on reported retail prices. Actual transaction prices may vary.</small>
      </div>
    </dialog>
  );
}

function Market() {
  const prices = useLoad(getMarketPrices, 900000);
  const [selected, setSelected] = useState(null);
  const [search, setSearch] = useState('');
  return (
    <section className="panel market">
      <div className="panel-head">
        <h2>
          <Store />
          Market prices
        </h2>
        <a href="https://fmpisnfdb.in/prices" target="_blank" rel="noreferrer">
          NFDB FMPIS ↗
        </a>
      </div>
      <Load query={prices} name="NFDB prices">
        {(report) => {
          const rows = report.items.filter((item) =>
            item.fishName.toLowerCase().includes(search.toLowerCase().trim()),
          );
          return (
            <>
              <div className="quote-info">
                <small>
                  Sassoon Dock retail · Mumbai {report.date && ' · ' + feedDate(report.date)}
                </small>
                {!!report.items.length && (
                  <input
                    type="search"
                    aria-label="Search reported fish prices"
                    placeholder={'Search ' + report.items.length + ' species'}
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                  />
                )}
              </div>
              {rows.length ? (
                <div className="price-scroll" key={search}>
                  {rows.map((item) => (
                    <button
                      key={item.fishName}
                      className="price"
                      onClick={() => setSelected({ ...item, source: report.source, date: report.date })}
                    >
                      <Illustration name={item.fishName} />
                      <span>{item.fishName}</span>
                      <span>
                        {range(item)}
                        <small>per kg</small>
                      </span>
                      <ChevronRight />
                    </button>
                  ))}
                </div>
              ) : (
                <p className="placeholder">
                  {report.items.length ? 'No matching fish.' : 'No prices reported today or yesterday.'}
                </p>
              )}
              <small className="checked">Checked {readingTime(report.checkedAt)}</small>
            </>
          );
        }}
      </Load>
      {selected && <PriceDetails item={selected} close={() => setSelected(null)} />}
    </section>
  );
}

export default function Home() {
  const zones = useLoad(getAllZones, 900000);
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
              Potential fishing zones
            </h2>
            <Link to="/fishing-zones">
              Explore zones <ArrowRight />
            </Link>
          </div>
          <Load query={zones} name="zones">
            {(report) => <ZoneMap zones={report.items} report={report} />}
          </Load>
        </section>
        <Market />
      </div>
    </>
  );
}
