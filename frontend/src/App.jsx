import { BrowserRouter, Routes, Route } from 'react-router-dom';
import Navbar from './components/Navbar';
import Home from './pages/Home';
import FishingZones from './pages/FishingZones';
import MarineWeather from './pages/MarineWeather';
import FishDetect from './pages/FishDetect';
import SOS from './pages/SOS';
import Research from './pages/Research';

function App() {
  return (
    <BrowserRouter>
      <Navbar />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/fishing-zones" element={<FishingZones />} />
        <Route path="/marine-weather" element={<MarineWeather />} />
        <Route path="/fish-detect" element={<FishDetect />} />
        <Route path="/sos" element={<SOS />} />
        <Route path="/research" element={<Research />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;