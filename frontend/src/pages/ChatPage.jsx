import { useCallback, useState } from 'react'
import { MessageCircle } from 'lucide-react'
import ChatWindow from '../components/ChatWindow'
import { useMatchSocket } from '../hooks/useMatchSocket'

export default function ChatPage() {
  const [lastMessage, setLastMessage] = useState(null)
  const onMessage = useCallback((message) => setLastMessage(message), [])
  const status = useMatchSocket('demo', onMessage)
  return <main className="page-container content-page">
    <div className="page-title-row"><div><span className="eyebrow">MATCH DAY, TOGETHER</span><h1>Fan chat</h1></div><span className="feature-icon large"><MessageCircle /></span></div>
    <p className="page-intro">Join the live conversation. Keep it kind—messages are moderated and limited to five every ten seconds.</p>
    <section className="panel standalone-chat"><ChatWindow matchId="demo" socketStatus={status} socketMessage={lastMessage} /></section>
  </main>
}
