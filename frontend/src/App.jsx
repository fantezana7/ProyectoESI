import { useState } from 'react'
import { clearAuth, getUser } from './api'
import AuthForm from './components/AuthForm'

export default function App() {
  const [user, setUser] = useState(getUser())

  function handleLogout() {
    clearAuth()
    setUser(null)
  }

  return (
    <div className="min-h-screen bg-slate-50">
      <header className="bg-slate-900 text-white px-6 py-4 shadow">
        <div className="max-w-5xl mx-auto flex items-center justify-between">
          <h1 className="text-xl font-bold tracking-tight">Proyecto ESI</h1>

          {user && (
            <div className="flex items-center gap-3 text-sm">
              <span className="text-slate-300">{user.email}</span>
              <span className="bg-slate-700 px-2.5 py-0.5 rounded-full text-xs font-medium">
                {user.rol}
              </span>
              <button
                onClick={handleLogout}
                className="bg-slate-700 hover:bg-slate-600 px-3 py-1 rounded-lg text-xs transition"
              >
                Salir
              </button>
            </div>
          )}
        </div>
      </header>

      <main className="max-w-5xl mx-auto px-6 py-10">
        {!user ? (
          <AuthForm onAuthSuccess={setUser} />
        ) : (
          <div className="bg-white rounded-xl border border-slate-200 p-6 shadow-sm">
            <h2 className="text-lg font-semibold text-slate-900">
              Sesión iniciada como {user.rol}
            </h2>
            <p className="mt-2 text-sm text-slate-600">
              El token JWT está guardado y listo para usarse en las pantallas de Materiales, Propuestas y Jornadas.
            </p>
          </div>
        )}
      </main>
    </div>
  )
}
