import { useState, useRef } from 'react';
import { NavLink, Link } from 'react-router-dom';
import { LayoutDashboard, Map, CloudSun, Fish, LifeBuoy, UserRound, Menu, X } from 'lucide-react';

const links = [
  ['/', 'Overview', LayoutDashboard],
  ['/fishing-zones', 'Fishing zones', Map],
  ['/marine-weather', 'Weather', CloudSun],
  ['/research', 'Species', Fish],
];

export default function Navbar({ user }) {
  const [open, setOpen] = useState(false);
  const toggle = useRef(null);
  return (
    <header
      className="top"
      onKeyDown={(e) => {
        if (e.key === 'Escape' && open) {
          setOpen(false);
          toggle.current.focus();
        }
      }}
      onBlur={(e) => {
        if (!e.currentTarget.contains(e.relatedTarget)) setOpen(false);
      }}
    >
      <div className="shell">
        <Link className="brand" to="/">
          <img src="/mark.svg" alt="" width="38" height="38" />
          Smart Sagar
        </Link>
        <button
          className="icon menu"
          ref={toggle}
          aria-label={open ? 'Close menu' : 'Open menu'}
          aria-expanded={open}
          aria-controls="nav"
          onClick={() => setOpen(!open)}
        >
          {open ? <X /> : <Menu />}
        </button>
        <nav id="nav" aria-label="Main" className={open ? 'expanded' : ''}>
          {links.map(([path, name, Icon]) => (
            <NavLink key={path} to={path}>
              <Icon />
              {name}
            </NavLink>
          ))}
        </nav>
        <div className="actions">
          <NavLink className="drill" to="/sos">
            <LifeBuoy />
            SOS drill
          </NavLink>
          <NavLink className="login" to="/account" aria-label={user ? 'Account' : 'Sign in'}>
            <UserRound />
            <span>{user ? 'Account' : 'Sign in'}</span>
          </NavLink>
        </div>
      </div>
    </header>
  );
}
