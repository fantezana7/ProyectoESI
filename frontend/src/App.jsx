import { useEffect, useState } from 'react'
import { clearAuth, getUser } from './api'
import AuthForm from './components/AuthForm'
import JornadasPanel from './components/JornadasPanel'
import MaterialesPanel from './components/MaterialesPanel'
import PropuestasPanel from './components/PropuestasPanel'

export default function App() {
  const [user, setUser] = useState(getUser())
  const [tab, setTab] = useState('propuestas')

  useEffect(() => {
    function handleUnauthorized() {
      setUser(null)
    }

    window.addEventListener('esi:unauthorized', handleUnauthorized)
    return () => window.removeEventListener('esi:unauthorized', handleUnauthorized)
  }, [])

  function handleLogout() {
    clearAuth()
    setUser(null)
  }

  return (
    <div className="min-h-screen bg-slate-50">
      <header className="bg-slate-900 text-white px-6 py-4 shadow">
        <div className="max-w-5xl mx-auto flex items-center justify-between gap-4">
          <h1 className="text-xl font-bold tracking-tight">Proyecto ESI</h1>

          {user && (
            <div className="flex items-center gap-3 text-sm">
              <span className="text-slate-300 hidden sm:inline">{user.email}</span>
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

      <main className="max-w-5xl mx-auto px-6 py-8">
        {!user ? (
          <AuthForm onAuthSuccess={setUser} />
        ) : (
          <div className="space-y-6">
            <nav className="flex gap-2 border-b border-slate-200 pb-3">
              {['propuestas', 'materiales', 'jornadas'].map((item) => (
                <button
                  key={item}
                  onClick={() => setTab(item)}
                  className={`px-4 py-1.5 rounded-lg text-sm font-medium capitalize transition ${
                    tab === item
                      ? 'bg-slate-900 text-white'
                      : 'text-slate-600 hover:bg-slate-200'
                  }`}
                >
                  {item}
                </button>
              ))}
            </nav>

            {tab === 'propuestas' && <PropuestasPanel user={user} />}
            {tab === 'materiales' && <MaterialesPanel user={user} />}
            {tab === 'jornadas' && <JornadasPanel user={user} />}
          </div>
        )}
      </main>
    </div>
  )
}
