import { useEffect, useState } from 'react'
import { ArrowRight, Sparkles, Trophy, Users } from 'lucide-react'
import { Link } from 'react-router-dom'
import MatchCard from '../components/MatchCard'
import LoadingSpinner from '../components/LoadingSpinner'
import { EmptyState, ErrorMessage } from '../components/Feedback'
import { api } from '../services/api'

export default function HomePage() {
  const [matches, setMatches] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  useEffect(() => {
    api.get('/matches').then(({ data }) => setMatches(data))
      .catch(() => setError('Could not load live matches. Check that the backend is running.'))
      .finally(() => setLoading(false))
  }, [])
  return <main className="page-container home-page">
    <section className="hero">
      <div className="hero-copy">
        <span className="eyebrow"><span className="live-dot" /> CRICKET, IN THE MOMENT</span>
        <h1>Every ball.<br /><span>Every moment.</span></h1>
        <p>Your front-row seat to the game. Live scores, sharp insights, and a community that feels every delivery.</p>
        <div className="hero-actions"><Link className="button button-primary" to="/live">Follow the live match <ArrowRight size={17} /></Link>
          <Link className="button button-quiet" to="/predictions">Make a prediction</Link></div>
      </div>
      <div className="hero-art" aria-hidden="true"><div className="orbit orbit-one" /><div className="orbit orbit-two" />
        <div className="hero-ball"><Sparkles size={28} /></div><div className="hero-score"><span>LIVE SCORE</span><b>IND <i>vs</i> AUS</b><small>One match. All the action.</small></div>
        <div className="hero-caption">THE GAME NEVER STANDS STILL <span>●</span></div></div>
    </section>
    <section className="section-block">
      <div className="section-heading"><div><span className="eyebrow">ON THE FIELD</span><h2>Live matches</h2></div><Link to="/live" className="text-link">View match centre <ArrowRight size={15} /></Link></div>
      {loading ? <LoadingSpinner label="Loading matches..." /> : error ? <ErrorMessage message={error} /> :
        matches.length ? <div className="match-grid">{matches.map((match) => <MatchCard key={match.id} match={match} />)}</div> :
          <EmptyState title="No matches available">Check back when a match goes live.</EmptyState>}
    </section>
    <section className="feature-strip">
      <div><span className="feature-icon"><Sparkles size={19} /></span><span><b>Match-aware AI</b><small>Ask questions grounded in the actual scorecard.</small></span></div>
      <div><span className="feature-icon"><Trophy size={19} /></span><span><b>Predict & compete</b><small>Make your call. Climb the live leaderboard.</small></span></div>
      <div><span className="feature-icon"><Users size={19} /></span><span><b>Fans together</b><small>Share the moment with the community.</small></span></div>
    </section>
  </main>
}
