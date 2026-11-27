import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import AuthStatusBox from './AuthStatusBox'

describe('AuthStatusBox', () => {
  it('renders loading state', () => {
    render(<AuthStatusBox status="loading" />)
    expect(screen.getByText('Loading...')).toBeInTheDocument()
    expect(screen.getByRole('status')).toBeInTheDocument()
  })

  it('renders error state with default message', () => {
    render(<AuthStatusBox status="error" />)
    expect(screen.getByRole('alert')).toBeInTheDocument()
    expect(
      screen.getByText(/Check your connection and try again/)
    ).toBeInTheDocument()
  })

  it('renders error state with custom message', () => {
    const customMessage = 'Custom error message'
    render(<AuthStatusBox status="error" message={customMessage} />)
    expect(screen.getByText(customMessage)).toBeInTheDocument()
  })
})
