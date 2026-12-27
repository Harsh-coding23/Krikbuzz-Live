import { Link, Navigate } from 'react-router-dom'
import { LogOut, UserRound } from 'lucide-react'
import { useAuth } from '../context/AuthContext'

export default function ProfilePage() {
  const { user, logout } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  return <main className="page-container content-page profile-page">
    <div className="page-title-row"><div><span className="eyebrow">YOUR KRikBUZZ ACCOUNT</span><h1>Profile</h1></div><span className="feature-icon large"><UserRound /></span></div>
    <section className="panel profile-card"><span className="avatar profile-avatar">{user.name.slice(0, 1).toUpperCase()}</span>
      <div><span className="eyebrow">FAN ACCOUNT</span><h2>{user.name}</h2><p>{user.email}</p><span className="role-pill">{user.role}</span></div>
      <button className="button button-quiet" onClick={logout}><LogOut size={16} /> Sign out</button>
    </section>
    <Link to="/predictions" className="text-link profile-prediction">Make a prediction for the next over →</Link>
  </main>
}
