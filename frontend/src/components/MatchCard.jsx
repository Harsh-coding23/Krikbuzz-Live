import { Link } from 'react-router-dom'
import { ArrowUpRight } from 'lucide-react'
import LiveIndicator from './LiveIndicator'

export default function MatchCard({ match }) {
  return <Link to="/live" className="match-card">
    <div className="match-card-head"><span className="eyebrow">ODI · LIVE MATCH</span>
      <LiveIndicator label={match.status} /></div>
    <div className="match-card-teams">
      <div><span className="team-flag india">IN</span><b>{match.team1}</b></div>
      <span className="vs">VS</span>
      <div><span className="team-flag australia">AU</span><b>{match.team2}</b></div>
    </div>
    <div className="match-card-score"><strong>{match.totalRuns}/{match.wickets}</strong><span>{Math.floor(match.legalBalls / 6)}.{match.legalBalls % 6} overs</span></div>
    <div className="match-card-foot">{match.battingTeam} batting <ArrowUpRight size={17} /></div>
  </Link>
}
