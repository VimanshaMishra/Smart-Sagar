import { lazy, Suspense, useEffect, useSyncExternalStore } from 'react';
import { BrowserRouter, Routes, Route, Navigate, useLocation } from 'react-router-dom';
import { currentUser, subscribe } from './api/client';
import Navbar from './components/Navbar';
import Home from './pages/Home';
import './dashboard.css';

const FishingZones = lazy(() => import('./pages/FishingZones'));
const MarineWeather = lazy(() => import('./pages/MarineWeather'));
const SOS = lazy(() => import('./pages/SOS'));
const Research = lazy(() => import('./pages/Research'));
const Account = lazy(() => import('./pages/Account'));

function Shell() {
  const user = useSyncExternalStore(subscribe, currentUser);
  const { pathname } = useLocation();
  useEffect(() => {
    window.scrollTo(0, 0);
    const titles = {
      '/': 'Coastal overview',
      '/research': 'Species',
      '/fishing-zones': 'Fishing zones',
      '/marine-weather': 'Marine weather',
      '/sos': 'SOS drill',
      '/account': 'Account',
    };
    document.title = (titles[pathname] || 'Dashboard') + ' · Smart Sagar';
  }, [pathname]);
  return (
    <>
      <a href="#content" className="skip">
        Skip to content
      </a>
      <Navbar user={user} key={pathname} />
      <main id="content" key={user?.email || 'guest'}>
        <Suspense fallback={<p role="status">Loading…</p>}>
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/fishing-zones" element={<FishingZones />} />
            <Route path="/marine-weather" element={<MarineWeather />} />
            <Route path="/research" element={<Research />} />
            <Route path="/account" element={<Account user={user} />} />
            <Route path="/sos" element={<SOS user={user} />} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </Suspense>
      </main>
      <footer>
        <span>Smart Sagar · Coastal research & training</span>
        <span>Check official advisories · No emergency dispatch</span>
      </footer>
    </>
  );
}
export default function App() {
  return (
    <BrowserRouter>
      <Shell />
    </BrowserRouter>
  );
}
