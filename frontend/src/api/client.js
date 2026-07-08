const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

export async function apiFetch(path, options = {}, token) {
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {}),
  }
  if (token) headers.Authorization = 'Bearer ' + token

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  })

  if (!response.ok) {
    let message = 'Request failed'
    try {
      const err = await response.json()
      message = err.error || message
    } catch (_) {}
    throw new Error(message)
  }

  if (response.status === 204) return null
  return response.json()
}

export { API_BASE }
