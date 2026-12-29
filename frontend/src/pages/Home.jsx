import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getMarketPrices, getOceanIntelligence } from '../api/marketApi';
import { getWeatherByCoords } from '../api/weatherApi';

export default function Home() {
  const [prices,setPrices]=useState([]);
  const [data,setData]=useState(null);
  const [weather,setWeather]=useState(null);
  const [failed,setFailed]=useState(false);
  useEffect(()=>{
    getMarketPrices().then(setPrices).catch(()=>setFailed(true));
    getOceanIntelligence().then(setData).catch(()=>setFailed(true));
    getWeatherByCoords(19.076,72.8777).then(setWeather).catch(()=>setWeather(false));
  },[]);
  return <section>
    <div className="hero">
      <div><small>INDIAN COAST &nbsp; / &nbsp; MARINE OPERATIONS</small>
        <h1>Coastal overview</h1>
        <p>Explore observations, check a location or run an incident drill.</p>
        <Link className="cta" to="/marine-weather">Open weather map →</Link>
      </div>
      <div className="panel"><small>MUMBAI &nbsp; 19.08° N &nbsp; 72.88° E</small>
        {weather ? <><h2>{weather.temperature}°C · {weather.condition}</h2>
          <p>Wind {weather.windSpeed} km/h</p>
          <small>Open-Meteo · {new Date(weather.observedAt).toLocaleString()}</small></> :
          <p>{weather===false?'Weather unavailable. Try the map again later.':'Checking conditions…'}</p>}
      </div>
    </div>
    {failed && <p role="alert">Some data is unavailable. Please try again.</p>}
    <div className="metrics">{[['observations','Observation records','/fish-detect'],['species','Catalogued species','/research'],
      ['zones','Sample zones','/fishing-zones'],['stations','Sample stations','/sos']].map(([key,label,to])=>
      <Link className="panel" key={key} to={to}><b>{data?.[key]??'—'}</b>{label} ↗</Link>)}</div>
    <h2>Market board</h2><p>Illustrative prices in Indian rupees</p>
    <div className="metrics">{prices.map(item=><div className="panel" key={item.id}>
      <p>{item.fishName}</p><h3>₹{item.minPrice} – {item.maxPrice}</h3><small>{item.unit} · {item.source || 'Sample'}</small>
    </div>)}</div>
    <div className="columns"><Link to="/fleet" className="panel"><h2>Vessel log →</h2><p>Report a position and check sample boundaries.</p></Link>
      <Link to="/sos" className="panel"><h2>SOS training room →</h2><p>Follow a simulated incident from creation to resolution.</p></Link></div>
  </section>;
}
