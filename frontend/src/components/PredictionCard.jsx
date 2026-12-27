import { useEffect, useState } from 'react'
import { api } from '../services/api'
import { ErrorMessage } from './Feedback'
import { useAuth } from '../context/AuthContext'

const buckets = ['0-5', '6-10', '11+']
export default function PredictionCard({ match }) {
  const { user } = useAuth()
  const [selected, setSelected] = useState('')
  const [status, setStatus] = useState('')
  const [error, setError] = useState('')
  const over = match?.predictionOver || 1
  useEffect(() => {
    setSelected('')
    setStatus('')
  }, [match?.currentInnings, over])
  async function submit(event) {
    event.preventDefault()
    setError('')
    try {
      await api.post(`/matches/${match.id}/predictions`, { innings: match.currentInnings, over, bucket: selected })
      setStatus(`Your ${selected} run pick is locked in for over ${over}.`)
    } catch (err) {
      setError(err.response?.data?.error || 'Could not save your prediction. Please try again.')
    }
  }
  return <form className="prediction-card" onSubmit={submit}>
    <div className="card-icon mint">✳</div>
    <span className="eyebrow">MAKE YOUR CALL</span>
    <h3>Runs in over {over}?</h3>
    <p>Pick a range before over {over} starts. Your call locks when the first ball is bowled.</p>
    {!user ? <a className="text-link" href="/login">Sign in to make a prediction →</a> :
      <><div className="bucket-options">{buckets.map((bucket) => <button type="button" key={bucket}
        className={selected === bucket ? 'bucket active' : 'bucket'} onClick={() => setSelected(bucket)}
        aria-pressed={selected === bucket}>{bucket}<small>{bucket === '0-5' ? 'QUIET' : bucket === '6-10' ? 'STEADY' : 'BIG OVER'}</small></button>)}</div>
        <button className="button button-primary full-width"
          disabled={!selected || !!status || match.wickets >= 10}>Lock prediction</button>
        {status && <p className="success-text" role="status">{status}</p>}</>}
    <ErrorMessage message={error} />
  </form>
}
