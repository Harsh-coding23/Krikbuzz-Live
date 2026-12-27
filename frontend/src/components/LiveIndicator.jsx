export default function LiveIndicator({ status = 'connected', label }) {
  const connected = status === 'connected'
  return <span className={`live-indicator ${status === 'connected' ? '' : 'muted'}`}>
    <span className="live-dot" />{label || (connected ? 'LIVE' : 'RECONNECTING')}
  </span>
}
