const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080'

export function getToken() {
  return localStorage.getItem('esi_token')
}

export function getUser() {
  const raw = localStorage.getItem('esi_user')
  if (!raw) return null

  try {
    return JSON.parse(raw)
  } catch {
    clearAuth()
    return null
  }
}

export function saveAuth(authData) {
  localStorage.setItem('esi_token', authData.token)
  localStorage.setItem('esi_user', JSON.stringify({
    email: authData.email,
    rol: authData.rol
  }))
}

export function clearAuth() {
  localStorage.removeItem('esi_token')
  localStorage.removeItem('esi_user')
}

export async function apiRequest(path, options = {}) {
  const token = getToken()
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers
  }

  if (token) {
    headers.Authorization = `Bearer ${token}`
  }

  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers
  })

  if (response.status === 204) {
    return null
  }

  const data = await response.json().catch(() => null)

  if (!response.ok) {
    if (response.status === 401) {
      clearAuth()
      window.dispatchEvent(new Event('esi:unauthorized'))
    }

    const details = data?.details && typeof data.details === 'object'
      ? Object.entries(data.details).map(([field, message]) => `${field}: ${message}`)
      : []
    const message = [data?.message, ...details].filter(Boolean).join(' · ')
      || `Error HTTP ${response.status}`
    throw new Error(message)
  }

  return data
}
