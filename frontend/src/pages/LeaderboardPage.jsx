import { useCallback, useEffect, useState } from 'react'
import { Trophy } from 'lucide-react'
import LeaderboardTable from '../components/LeaderboardTable'
import LoadingSpinner from '../components/LoadingSpinner'
import { ErrorMessage } from '../components/Feedback'
import { api } from '../services/api'
import { useMatchSocket } from '../hooks/useMatchSocket'

export default function LeaderboardPage() {
  const [rows, setRows] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const onMessage = useCallback((message) => {
    if (message.type === 'leaderboard') setRows(message.rows)
  }, [])
  useMatchSocket('demo', onMessage)
  useEffect(() => {
    api.get('/matches/demo/leaderboard').then(({ data }) => setRows(data))
      .catch(() => setError('Could not load the leaderboard.')).finally(() => setLoading(false))
  }, [])
  return <main className="page-container content-page">
    <div className="page-title-row"><div><span className="eyebrow">PREDICTION SEASON</span><h1>Fan leaderboard</h1></div><span className="feature-icon large"><Trophy /></span></div>
    <p className="page-intro">Every over is a fresh chance to climb. Ten points for an exact range, three for a near call.</p>
    <section className="panel leaderboard-panel">
      <div className="panel-heading"><div><span className="eyebrow">DEMO MATCH</span><h2>Top predictors</h2></div><span className="eyebrow">POINTS · CORRECT · PICKS</span></div>
      {loading ? <LoadingSpinner /> : <><ErrorMessage message={error} />{!error && <LeaderboardTable rows={rows} />}</>}
    </section>
  </main>
}
