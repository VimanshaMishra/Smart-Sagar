import { Link } from 'react-router-dom';

function Navbar() {
  return (
    <nav className="navbar">
      <div className="logo">Smart Sagar</div>
      <div className="nav-links">
        <Link to="/">Home</Link>
        <Link to="/fishing-zones">Fishing Zones</Link>
        <Link to="/marine-weather">Marine Weather</Link>
        <Link to="/fish-detect">Fish Detect</Link>
        <Link to="/research">Research</Link>
        <Link to="/sos" className="sos-btn">SOS</Link>
      </div>
    </nav>
  );
}

export default Navbar;