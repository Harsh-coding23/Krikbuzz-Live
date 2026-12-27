import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { ArrowRight } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { ErrorMessage } from '../components/Feedback'

function AuthForm({ signup }) {
  const { user, login, signup: register } = useAuth()
  const navigate = useNavigate()
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  if (user) return <Navigate to="/profile" replace />
  async function submit(event) {
    event.preventDefault()
    setLoading(true)
    setError('')
    try {
      if (signup) await register({ name, email, password })
      else await login({ email, password })
      navigate('/profile')
    } catch (err) {
      setError(err.response?.data?.error || err.response?.data?.message || 'Could not sign you in. Please try again.')
    } finally {
      setLoading(false)
    }
  }
  return <main className="auth-page">
    <section className="auth-card"><span className="eyebrow">{signup ? 'JOIN THE COMMUNITY' : 'WELCOME BACK'}</span>
      <h1>{signup ? 'Create your account' : 'Sign in to Krikbuzz'}</h1>
      <p>{signup ? 'Your seat with the fans is waiting.' : 'Get back to the match and your predictions.'}</p>
      <form onSubmit={submit} className="auth-form">
        {signup && <label>Your name<input value={name} onChange={(event) => setName(event.target.value)} required maxLength={80} autoComplete="name" /></label>}
        <label>Email address<input type="email" value={email} onChange={(event) => setEmail(event.target.value)} required autoComplete="email" /></label>
        <label>Password<input type="password" value={password} onChange={(event) => setPassword(event.target.value)}
          required minLength={signup ? 8 : 1} maxLength={72} autoComplete={signup ? 'new-password' : 'current-password'} /></label>
        <ErrorMessage message={error} />
        <button className="button button-primary full-width" disabled={loading}>{loading ? 'Please wait…' : signup ? 'Create account' : 'Sign in'} <ArrowRight size={16} /></button>
      </form>
      <div className="auth-switch">{signup ? 'Already have an account?' : 'New to Krikbuzz?'} <Link to={signup ? '/login' : '/signup'}>{signup ? 'Sign in' : 'Create an account'}</Link></div>
    </section>
  </main>
}

export function LoginPage() { return <AuthForm signup={false} /> }
export function SignupPage() { return <AuthForm signup /> }
