import { useEffect, useRef, useState } from 'react'
import { api } from '../services/api'
import { ErrorMessage, EmptyState } from './Feedback'
import { useAuth } from '../context/AuthContext'

export default function ChatWindow({ matchId, socketStatus, socketMessage }) {
  const { user } = useAuth()
  const [messages, setMessages] = useState([])
  const [text, setText] = useState('')
  const [error, setError] = useState('')
  const bottom = useRef(null)
  useEffect(() => {
    api.get(`/matches/${matchId}/chat`).then(({ data }) => setMessages(data))
      .catch(() => setError('Chat history is unavailable right now.'))
  }, [matchId])
  useEffect(() => {
    if (socketMessage?.type === 'chat') {
      setMessages((old) => old.some((item) => item.id === socketMessage.message.id)
        ? old : [...old, socketMessage.message])
    }
  }, [socketMessage])
  useEffect(() => bottom.current?.scrollIntoView({ behavior: 'smooth' }), [messages])

  async function send(event) {
    event.preventDefault()
    if (!text.trim()) return
    setError('')
    try {
      await api.post(`/matches/${matchId}/chat`, { text })
      setText('')
    } catch (err) {
      setError(err.response?.data?.error || 'Your message could not be sent.')
    }
  }
  return <section className="chat-window">
    <div className="chat-status"><span className={`status-light ${socketStatus === 'connected' ? 'on' : ''}`} />
      {socketStatus === 'connected' ? 'Connected to live chat' : 'Reconnecting to live chat'}</div>
    <div className="chat-messages" aria-live="polite">
      {messages.length ? messages.map((message) => <article className="chat-message" key={message.id}>
        <span className="avatar">{message.username.slice(0, 1).toUpperCase()}</span><div><div className="chat-meta">
          <b>{message.username}</b><time>{new Date(message.timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</time>
        </div><p>{message.text}</p></div>
      </article>) : <EmptyState title="Start the conversation">Say something about the match.</EmptyState>}
      <div ref={bottom} />
    </div>
    {user ? <form className="chat-compose" onSubmit={send}>
      <label className="visually-hidden" htmlFor="chat-text">Write a chat message</label>
      <input id="chat-text" value={text} maxLength={500} onChange={(event) => setText(event.target.value)}
        placeholder="Share a thought with the fans..." />
      <button className="button button-primary" disabled={!text.trim()}>Send</button>
    </form> : <div className="chat-signin">Sign in to join the conversation.</div>}
    <ErrorMessage message={error} />
  </section>
}
