import { useSyncExternalStore } from 'react';
import { BrowserRouter, Routes, Route, NavLink } from 'react-router-dom';
import { currentUser, subscribe } from './api/client';
import Home from './pages/Home';
import FishingZones from './pages/FishingZones';
import MarineWeather from './pages/MarineWeather';
import FishDetect from './pages/FishDetect';
import SOS from './pages/SOS';
import Research from './pages/Research';
import Account from './pages/Account';
import Fleet from './pages/Fleet';
import './dashboard.css';

function App() {
  const user = useSyncExternalStore(subscribe, currentUser);
  return <BrowserRouter>
    <nav><NavLink className="brand" to="/">≋ Smart Sagar</NavLink>
      {Object.entries({'/':'Overview','/fishing-zones':'Zones','/marine-weather':'Weather',
        '/fish-detect':'Trends','/research':'Species','/fleet':'Fleet','/sos':'SOS drill',
        '/account':user ? 'Account' : 'Sign in'}).map(([path,label]) =>
          <NavLink key={path} to={path}>{label}</NavLink>)}
    </nav>
    <main key={user?.email || 'guest'}>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/fishing-zones" element={<FishingZones />} />
        <Route path="/marine-weather" element={<MarineWeather />} />
        <Route path="/fish-detect" element={<FishDetect />} />
        <Route path="/research" element={<Research />} />
        <Route path="/account" element={<Account user={user} />} />
        <Route path="/fleet" element={user ? <Fleet /> : <Account />} />
        <Route path="/sos" element={<SOS user={user} />} />
      </Routes>
    </main>
    <footer>Training and research dashboard · No emergency dispatch · Sample zones and prices</footer>
  </BrowserRouter>;
}
export default App;
