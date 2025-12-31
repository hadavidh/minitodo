import React, { useEffect, useState } from 'react'

async function api(path, options) {
  const res = await fetch(path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  if (!res.ok) {
    const text = await res.text()
    throw new Error(`${res.status} ${res.statusText}: ${text}`)
  }
  return res.status === 204 ? null : res.json()
}

export default function App() {
  const [todos, setTodos] = useState([])
  const [title, setTitle] = useState('')
  const [error, setError] = useState('')

  const load = async () => {
    try {
      setError('')
      const data = await api('/api/todos')
      setTodos(data)
    } catch (e) {
      setError(e.message)
    }
  }

  useEffect(() => {
    load()
  }, [])

  const addTodo = async () => {
    try {
      setError('')
      await api('/api/todos', { method: 'POST', body: JSON.stringify({ title }) })
      setTitle('')
      await load()
    } catch (e) {
      setError(e.message)
    }
  }

  const toggleTodo = async (id) => {
    try {
      setError('')
      await api(`/api/todos/${id}/toggle`, { method: 'POST' })
      await load()
    } catch (e) {
      setError(e.message)
    }
  }

  const deleteTodo = async (id) => {
    try {
      setError('')
      await api(`/api/todos/${id}`, { method: 'DELETE' })
      await load()
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <div style={{ maxWidth: 720, margin: '40px auto', fontFamily: 'system-ui, sans-serif' }}>
      <h1>Mini Todo</h1>

      <div style={{ display: 'flex', gap: 8 }}>
        <input
          data-testid="todo-input"
          placeholder="Ajouter une tâche"
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          style={{ flex: 1, padding: 10 }}
        />
        <button
          data-testid="todo-add"
          onClick={addTodo}
          disabled={!title.trim()}
          style={{ padding: '10px 16px' }}
        >
          Add
        </button>
      </div>

      {error ? (
        <p style={{ color: 'crimson', marginTop: 12 }} data-testid="error">
          {error}
        </p>
      ) : null}

      <ul style={{ listStyle: 'none', padding: 0, marginTop: 20, display: 'grid', gap: 8 }}>
        {todos.map((t) => (
          <li
            key={t.id}
            data-testid="todo-row"
            style={{
              display: 'flex',
              alignItems: 'center',
              gap: 10,
              padding: 10,
              border: '1px solid #ddd',
              borderRadius: 10,
            }}
          >
            <input
              type="checkbox"
              checked={t.completed}
              onChange={() => toggleTodo(t.id)}
              aria-label={`toggle-${t.id}`}
            />
            <span style={{ textDecoration: t.completed ? 'line-through' : 'none', flex: 1 }}>
              {t.title}
            </span>
            <button data-testid="todo-delete" onClick={() => deleteTodo(t.id)}>
              Delete
            </button>
          </li>
        ))}
      </ul>

      <p style={{ marginTop: 24, color: '#666' }}>
        Endpoints: <code>GET/POST /api/todos</code>, <code>POST /api/todos/:id/toggle</code>, <code>DELETE /api/todos/:id</code>
      </p>
    </div>
  )
}
