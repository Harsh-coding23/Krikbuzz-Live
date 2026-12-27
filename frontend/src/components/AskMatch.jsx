import { useState } from 'react'
import { api } from '../services/api'
import { ErrorMessage } from './Feedback'

const suggestions = ['Who is the top scorer?', 'What is the current run rate?', 'How many sixes have been hit?']
export default function AskMatch({ matchId }) {
  const [question, setQuestion] = useState('')
  const [answer, setAnswer] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  async function ask(value = question) {
    if (!value.trim()) return
    setQuestion(value)
    setLoading(true)
    setError('')
    try {
      const { data } = await api.post(`/matches/${matchId}/ask`, { question: value })
      setAnswer(data.answer)
    } catch (err) {
      setError(err.response?.data?.error || 'The match assistant is unavailable.')
    } finally {
      setLoading(false)
    }
  }
  return <section className="ask-card">
    <span className="eyebrow">MATCH INTELLIGENCE</span><h3>Ask the match</h3>
    <p>Answers are grounded in this match's recorded deliveries.</p>
    <div className="suggestions">{suggestions.map((item) => <button key={item} type="button"
      onClick={() => ask(item)}>{item}</button>)}</div>
    <form className="ask-form" onSubmit={(event) => { event.preventDefault(); ask() }}>
      <label className="visually-hidden" htmlFor="match-question">Ask about the match</label>
      <input id="match-question" value={question} onChange={(event) => setQuestion(event.target.value)}
        placeholder="Ask a question about this match..." maxLength={500} />
      <button className="button button-primary" disabled={loading || !question.trim()}>{loading ? 'Thinking…' : 'Ask'}</button>
    </form>
    {answer && <div className="answer" role="status"><strong>Match assistant</strong><p>{answer}</p></div>}
    <ErrorMessage message={error} />
  </section>
}
