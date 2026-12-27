import { useEffect, useRef, useState } from 'react'
import { socketUrl } from '../services/api'

export function useMatchSocket(matchId, onMessage) {
  const callbackRef = useRef(onMessage)
  const sequenceRef = useRef(0)
  const [status, setStatus] = useState('connecting')

  useEffect(() => {
    callbackRef.current = onMessage
  }, [onMessage])

  useEffect(() => {
    let socket
    let retryTimer
    let stopped = false
    const connect = () => {
      if (stopped) return
      socket = new WebSocket(socketUrl(matchId, sequenceRef.current))
      socket.onopen = () => setStatus('connected')
      socket.onmessage = (event) => {
        const message = JSON.parse(event.data)
        if (message.type === 'ball' && message.seq <= sequenceRef.current) return
        if (message.type === 'ball') sequenceRef.current = message.seq
        callbackRef.current(message)
      }
      socket.onerror = () => socket.close()
      socket.onclose = () => {
        setStatus('reconnecting')
        if (!stopped) retryTimer = window.setTimeout(connect, 1500)
      }
    }
    connect()
    return () => {
      stopped = true
      window.clearTimeout(retryTimer)
      socket?.close()
    }
  }, [matchId])

  return status
}
