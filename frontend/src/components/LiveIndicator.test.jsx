import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import LiveIndicator from './LiveIndicator'

describe('LiveIndicator', () => {
  it('announces an active live connection', () => {
    render(<LiveIndicator status="connected" />)
    expect(screen.getByText('LIVE')).toBeInTheDocument()
  })

  it('announces a reconnecting connection accessibly', () => {
    render(<LiveIndicator status="reconnecting" />)
    expect(screen.getByText('RECONNECTING')).toBeInTheDocument()
  })
})
