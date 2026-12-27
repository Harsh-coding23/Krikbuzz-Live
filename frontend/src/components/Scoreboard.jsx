import { ArrowRightLeft, CircleDot } from 'lucide-react'
import LiveIndicator from './LiveIndicator'

export default function Scoreboard({ match, status }) {
  if (!match) return null
  const overs = `${Math.floor(match.legalBalls / 6)}.${match.legalBalls % 6}`
  return <section className="score-card">
    <div className="score-card-top">
      <div><span className="eyebrow">INTERNATIONAL · ONE DAY</span><span className="match-id">MATCH {match.id.toUpperCase()}</span></div>
      <LiveIndicator status={status} />
    </div>
    <div className="score-main">
      <div className="team-block"><span className="team-flag india">IN</span><span>{match.team1}</span></div>
      <div className="score-center">
        <strong>{match.totalRuns}<span className="wickets">/{match.wickets}</span></strong>
        <span className="overs">{overs} overs</span>
      </div>
      <div className="team-block team-away"><span>{match.team2}</span><span className="team-flag australia">AU</span></div>
    </div>
    <div className="score-footer">
      <span><CircleDot size={14} /> Innings {match.currentInnings} · {match.battingTeam} batting</span>
      <span className="run-rate">CRR <b>{Number(match.currentRunRate).toFixed(2)}</b></span>
    </div>
    <div className="match-context"><ArrowRightLeft size={14} /> {match.bowlingTeam} bowling</div>
    <div className="player-strip">
      <span><small>AT THE CREASE</small><b>{match.currentBatter || '—'} <i>·</i> {match.battingPartner || '—'}</b></span>
      <span><small>ON THE ATTACK</small><b>{match.currentBowler || '—'}</b></span>
    </div>
    {match.recentOvers?.length > 0 && <div className="recent-overs"><small>RECENT OVERS</small>
      {match.recentOvers.map((over) => <span key={over.label}><b>{over.label}</b> {over.runs}</span>)}
    </div>}
  </section>
}
