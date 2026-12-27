import { EmptyState } from './Feedback'
export default function LeaderboardTable({ rows }) {
  if (!rows.length) return <EmptyState title="No predictions scored yet">Make a prediction to get on the board.</EmptyState>
  return <div className="table-wrap"><table><thead><tr><th>RANK</th><th>FAN</th><th>POINTS</th><th>CORRECT</th><th>PICKS</th></tr></thead>
    <tbody>{rows.map((row) => <tr key={row.username}><td><span className="rank-chip">{row.rank}</span></td>
      <td className="fan-name">{row.username}</td><td className="points">{row.points}</td>
      <td>{row.correctPredictions}</td><td>{row.predictions}</td></tr>)}</tbody>
  </table></div>
}
