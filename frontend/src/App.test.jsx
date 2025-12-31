import { render, screen } from '@testing-library/react'
import { vi } from 'vitest'
import App from './App.jsx'

beforeEach(() => {
  global.fetch = vi.fn(async () => ({
    ok: true,
    status: 200,
    json: async () => ([]),
    text: async () => (''),
    statusText: 'OK',
  }))
})

test('renders title and disabled add button when input empty', () => {
  render(<App />)
  expect(screen.getByText('Mini Todo')).toBeInTheDocument()
  expect(screen.getByTestId('todo-add')).toBeDisabled()
})
