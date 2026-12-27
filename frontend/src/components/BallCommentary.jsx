import { CircleDot, Sparkles, Zap } from 'lucide-react'

export default function BallCommentary({ balls }) {
  return <div className="commentary-list">
    {balls.map((ball) => <article className="ball-row" key={ball.seq}>
      <div className="ball-over">{ball.over}.{ball.ball}</div>
      <div className="ball-body">
        <div className="ball-meta"><span>{ball.batter}</span><span className="ball-separator">to</span><span>{ball.bowler}</span>
          <span className="ball-seq">#{ball.seq}</span></div>
        <p>{ball.commentary}</p>
        {(ball.wicket || ball.runs >= 4 || ball.extras > 0) && <div className="ball-tags">
          {ball.wicket && <span className="tag tag-wicket"><Zap size={12} /> WICKET · {ball.wicketType || 'OUT'}</span>}
          {ball.runs >= 4 && <span className="tag tag-boundary"><CircleDot size={12} /> {ball.runs} RUNS</span>}
          {ball.extras > 0 && <span className="tag"><Sparkles size={12} /> +{ball.extras} {ball.extraType}</span>}
        </div>}
      </div>
      <strong className={`ball-runs ${ball.wicket ? 'is-wicket' : ball.runs >= 4 ? 'is-boundary' : ''}`}>
        {ball.wicket ? 'W' : ball.runs + ball.extras}
      </strong>
    </article>)}
  </div>
}
