import { describe, expect, it } from 'vitest'
import { socketUrl } from './api'

describe('socketUrl', () => {
  it('uses the same-origin WebSocket proxy and preserves the replay cursor', () => {
    const url = new URL(socketUrl('demo', 12))
    expect(url.protocol).toBe('ws:')
    expect(url.host).toBe(window.location.host)
    expect(url.pathname).toBe('/ws')
    expect(url.searchParams.get('matchId')).toBe('demo')
    expect(url.searchParams.get('since')).toBe('12')
  })
})
