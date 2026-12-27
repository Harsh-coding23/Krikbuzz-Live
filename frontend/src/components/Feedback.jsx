export function ErrorMessage({ message }) {
  return message ? <div className="notice error" role="alert">{message}</div> : null
}

export function EmptyState({ title, children }) {
  return <div className="empty-state"><strong>{title}</strong><p>{children}</p></div>
}
