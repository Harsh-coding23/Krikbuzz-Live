import { useEffect, useState } from 'react'
import { Target } from 'lucide-react'
import PredictionCard from '../components/PredictionCard'
import LoadingSpinner from '../components/LoadingSpinner'
import { ErrorMessage } from '../components/Feedback'
import { api } from '../services/api'

export default function PredictionsPage() {
  const [match, setMatch] = useState(null)
  const [error, setError] = useState('')
  useEffect(() => {
    api.get('/matches').then(({ data }) => setMatch(data.find((item) => item.id === 'demo') || null))
      .catch(() => setError('Could not load the live match.'))
  }, [])
  return <main className="page-container content-page">
    <div className="page-title-row"><div><span className="eyebrow">TRUST YOUR CRICKET INSTINCT</span><h1>Over predictions</h1></div><span className="feature-icon large"><Target /></span></div>
    <p className="page-intro">Call the runs before the over begins. Exact picks earn 10 points; one bucket away earns 3.</p>
    {error && <ErrorMessage message={error} />}{!match && !error ? <LoadingSpinner /> :
      match && <div className="prediction-page-grid"><PredictionCard match={match} />
        <div className="panel scoring-guide"><span className="eyebrow">HOW SCORING WORKS</span><h2>Every call counts.</h2>
          <div><b className="guide-score">+10</b><span><strong>Exact bucket</strong><small>Your selected range matches the over total.</small></span></div>
          <div><b className="guide-score">+3</b><span><strong>One bucket away</strong><small>Close is still worth something.</small></span></div>
          <div><b className="guide-score">0</b><span><strong>Two buckets away</strong><small>There is always another over.</small></span></div>
          <p className="muted-copy">One prediction per fan, per innings, per over. Picks lock once a delivery is bowled.</p></div></div>}
  </main>
}
