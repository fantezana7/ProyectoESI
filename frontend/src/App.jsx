export default function App() {
  return (
    <div className="min-h-screen bg-slate-50">
      <header className="bg-slate-900 text-white px-6 py-4 shadow">
        <div className="max-w-5xl mx-auto flex items-center justify-between">
          <h1 className="text-xl font-bold tracking-tight">Proyecto ESI</h1>
          <span className="text-xs bg-slate-700 px-2.5 py-1 rounded-full">
            React + Vite + Tailwind
          </span>
        </div>
      </header>

      <main className="max-w-5xl mx-auto px-6 py-10">
        <div className="bg-white rounded-xl border border-slate-200 p-6 shadow-sm">
          <h2 className="text-lg font-semibold text-slate-900">
            Frontend inicializado correctamente
          </h2>
          <p className="mt-2 text-sm text-slate-600">
            Base lista para conectar con la API REST de Spring Boot.
          </p>
        </div>
      </main>
    </div>
  )
}
