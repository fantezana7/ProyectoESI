import { useState } from 'react'
import { apiRequest, saveAuth } from '../api'

export default function AuthForm({ onAuthSuccess }) {
  const [modo, setModo] = useState('login')
  const [nombre, setNombre] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setCargando(true)

    try {
      const endpoint = modo === 'login' ? '/api/auth/login' : '/api/auth/register'
      const body = modo === 'login'
        ? { email, password }
        : { nombre, email, password }

      const data = await apiRequest(endpoint, {
        method: 'POST',
        body: JSON.stringify(body)
      })

      saveAuth(data)
      onAuthSuccess({ email: data.email, rol: data.rol })
    } catch (err) {
      setError(err.message)
    } finally {
      setCargando(false)
    }
  }

  return (
    <div className="max-w-md mx-auto bg-white rounded-xl border border-slate-200 p-6 shadow-sm">
      <div className="flex gap-2 mb-6">
        <button
          type="button"
          onClick={() => { setModo('login'); setError('') }}
          className={`flex-1 py-2 text-sm font-medium rounded-lg transition ${
            modo === 'login'
              ? 'bg-slate-900 text-white'
              : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
          }`}
        >
          Iniciar sesión
        </button>
        <button
          type="button"
          onClick={() => { setModo('register'); setError('') }}
          className={`flex-1 py-2 text-sm font-medium rounded-lg transition ${
            modo === 'register'
              ? 'bg-slate-900 text-white'
              : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
          }`}
        >
          Registrarse
        </button>
      </div>

      <form onSubmit={handleSubmit} className="space-y-4">
        {modo === 'register' && (
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">
              Nombre
            </label>
            <input
              type="text"
              required
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
              className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-slate-900"
              placeholder="Tu nombre"
            />
          </div>
        )}

        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1">
            Email
          </label>
          <input
            type="email"
            required
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-slate-900"
            placeholder="tu@email.com"
          />
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1">
            Contraseña
          </label>
          <input
            type="password"
            required
            minLength={6}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-slate-900"
            placeholder="Mínimo 6 caracteres"
          />
        </div>

        {error && (
          <p className="text-sm text-red-600 bg-red-50 border border-red-200 rounded-lg px-3 py-2">
            {error}
          </p>
        )}

        <button
          type="submit"
          disabled={cargando}
          className="w-full bg-slate-900 text-white py-2.5 rounded-lg text-sm font-medium hover:bg-slate-800 disabled:opacity-50 transition"
        >
          {cargando
            ? 'Procesando...'
            : modo === 'login'
              ? 'Entrar'
              : 'Crear cuenta'}
        </button>
      </form>
    </div>
  )
}
