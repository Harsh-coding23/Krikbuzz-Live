import { NavLink, Link } from 'react-router-dom'
import { Activity, Menu, UserCircle, X } from 'lucide-react'
import { useState } from 'react'
import { useAuth } from '../context/AuthContext'

const links = [
  ['/', 'Home'], ['/live', 'Live match'], ['/predictions', 'Predictions'],
  ['/leaderboard', 'Leaderboard'], ['/chat', 'Fan chat'],
]

export default function Navbar() {
  const [open, setOpen] = useState(false)
  const { user } = useAuth()
  return <header className="site-header">
    <div className="nav-inner">
      <Link to="/" className="brand" aria-label="Krikbuzz Live home">
        <span className="brand-mark"><Activity size={19} strokeWidth={2.5} /></span>
        <span>krikbuzz<span className="brand-live">.live</span></span>
      </Link>
      <button className="menu-toggle" type="button" aria-label={open ? 'Close menu' : 'Open menu'}
        aria-expanded={open} onClick={() => setOpen(!open)}>
        {open ? <X size={22} /> : <Menu size={22} />}
      </button>
      <nav className={`nav-links ${open ? 'is-open' : ''}`} aria-label="Main navigation">
        {links.map(([to, label]) => <NavLink key={to} to={to} end={to === '/'}
          onClick={() => setOpen(false)}>{label}</NavLink>)}
        <Link className="profile-link" to={user ? '/profile' : '/login'} onClick={() => setOpen(false)}>
          <UserCircle size={17} />{user?.name || 'Sign in'}
        </Link>
      </nav>
    </div>
  </header>
}
