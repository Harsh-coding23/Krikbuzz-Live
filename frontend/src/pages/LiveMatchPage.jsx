import { useCallback, useEffect, useMemo, useState } from 'react'
import { ArrowUpRight, MessageCircle, Radio, Sparkles } from 'lucide-react'
import Scoreboard from '../components/Scoreboard'
import BallCommentary from '../components/BallCommentary'
import PredictionCard from '../components/PredictionCard'
import AskMatch from '../components/AskMatch'
import ChatWindow from '../components/ChatWindow'
import LoadingSpinner from '../components/LoadingSpinner'
import { EmptyState, ErrorMessage } from '../components/Feedback'
import { useMatchSocket } from '../hooks/useMatchSocket'
import { api } from '../services/api'

const initialMatch = null
export default function LiveMatchPage() {
  const [match, setMatch] = useState(initialMatch)
  const [balls, setBalls] = useState([])
  const [error, setError] = useState('')
  const [lastMessage, setLastMessage] = useState(null)
  const onMessage = useCallback((message) => {
    setLastMessage(message)
    if (message.type === 'ball') {
      setBalls((previous) => previous.some((item) => item.seq === message.seq)
        ? previous : [message, ...previous].slice(0, 80))
      setMatch((previous) => {
        if (!previous) return previous
        return {
          ...previous,
          currentInnings: message.innings,
          totalRuns: message.totalRuns,
          wickets: message.wickets,
          legalBalls: message.legalBalls,
          currentRunRate: message.currentRunRate,
          battingTeam: message.battingTeam,
          bowlingTeam: message.bowlingTeam,
          currentBatter: message.batter,
          battingPartner: previous.currentBatter || '—',
          currentBowler: message.bowler,
          predictionOver: message.over + 1,
        }
      })
    } else if (message.type === 'commentary') {
      setBalls((previous) => previous.map((ball) => ball.seq === message.seq
        ? { ...ball, commentary: message.commentary } : ball))
    }
  }, [])
  const socketStatus = useMatchSocket('demo', onMessage)
  const recentOvers = useMemo(() => {
    const grouped = new Map()
    for (const ball of balls) {
      const label = `${ball.innings}.${ball.over}`
      const group = grouped.get(label) || { label, runs: 0, seq: ball.seq }
      group.runs += ball.runs + ball.extras
      group.seq = Math.max(group.seq, ball.seq)
      grouped.set(label, group)
    }
    return [...grouped.values()].sort((first, second) => second.seq - first.seq).slice(0, 3)
  }, [balls])

  useEffect(() => {
    api.get('/matches').then(({ data }) => {
      const demo = data.find((item) => item.id === 'demo')
      if (demo) setMatch((current) => current || demo)
      else setError('The demo match is not available yet.')
    }).catch(() => setError('Could not connect to the live match service.'))
  }, [])

  useEffect(() => {
    setMatch((current) => current ? { ...current, recentOvers } : current)
  }, [recentOvers])

  if (!match && !error) return <main className="page-container"><LoadingSpinner label="Connecting to the match..." /></main>
  return <main className="page-container live-page">
    <div className="page-title-row"><div><span className="eyebrow">MATCH CENTRE / LIVE</span><h1>India <span className="title-versus">vs</span> Australia</h1></div>
      <div className="match-tools"><span className="live-source"><Radio size={14} /> Live data stream</span><a href="#commentary" className="icon-button" aria-label="Jump to commentary"><ArrowUpRight /></a></div></div>
    <ErrorMessage message={error} />
    {match && <Scoreboard match={match} status={socketStatus} />}
    <div className="live-layout">
      <section className="live-main">
        <div className="panel">
          <div className="panel-heading"><div><span className="eyebrow">BALL BY BALL</span><h2 id="commentary">The commentary</h2></div>
            <span className="event-count">{balls.length} recent deliveries</span></div>
          {balls.length ? <BallCommentary balls={balls} /> :
            <EmptyState title="Waiting for the first delivery">Live ball-by-ball updates will appear here.</EmptyState>}
        </div>
      </section>
      <aside className="live-sidebar">
        {match && <PredictionCard match={match} />}
        <section className="panel ask-panel"><div className="panel-heading compact"><Sparkles size={17} /><span>AI MATCH ASSISTANT</span></div><AskMatch matchId="demo" /></section>
        <section className="panel fan-panel"><div className="panel-heading compact"><MessageCircle size={17} /><span>FAN CHAT</span></div>
          <ChatWindow matchId="demo" socketStatus={socketStatus} socketMessage={lastMessage} /></section>
      </aside>
    </div>
  </main>
}
