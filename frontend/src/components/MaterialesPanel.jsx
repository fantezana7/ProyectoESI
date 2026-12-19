import { useEffect, useState } from 'react'
import { apiRequest } from '../api'

export default function MaterialesPanel({ user }) {
  const [materiales, setMateriales] = useState([])
  const [categorias, setCategorias] = useState([])
  const [categoriaId, setCategoriaId] = useState('')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(true)

  const esAdmin = user?.rol === 'ADMIN'

  useEffect(() => {
    apiRequest('/api/categorias')
      .then(setCategorias)
      .catch(() => {})
  }, [])

  useEffect(() => {
    cargarMateriales()
  }, [categoriaId, page])

  async function cargarMateriales() {
    setCargando(true)
    setError('')
    try {
      const params = new URLSearchParams({ page, size: 10, sort: 'id,ASC' })
      if (categoriaId) {
        params.append('categoriaId', categoriaId)
      }
      const data = await apiRequest(`/api/materiales?${params.toString()}`)
      setMateriales(data.content || [])
      setTotalPages(data.page?.totalPages || 0)
    } catch (err) {
      setError(err.message)
    } finally {
      setCargando(false)
    }
  }

  async function handleEliminar(id) {
    if (!confirm('¿Eliminar este material?')) return
    try {
      await apiRequest(`/api/materiales/${id}`, { method: 'DELETE' })
      cargarMateriales()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h2 className="text-lg font-semibold text-slate-900">Materiales</h2>

        <select
          value={categoriaId}
          onChange={(e) => { setCategoriaId(e.target.value); setPage(0) }}
          className="px-3 py-2 bg-white border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-slate-900"
        >
          <option value="">Todas las categorías</option>
          {categorias.map((c) => (
            <option key={c.id} value={c.id}>
              {c.nombre}
            </option>
          ))}
        </select>
      </div>

      {error && (
        <p className="text-sm text-red-600 bg-red-50 border border-red-200 rounded-lg px-3 py-2">
          {error}
        </p>
      )}

      {cargando ? (
        <p className="text-sm text-slate-500">Cargando materiales...</p>
      ) : materiales.length === 0 ? (
        <div className="bg-white rounded-xl border border-slate-200 p-6 text-sm text-slate-500">
          No hay materiales para mostrar.
        </div>
      ) : (
        <div className="grid gap-4 md:grid-cols-2">
          {materiales.map((m) => (
            <div
              key={m.id}
              className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm flex flex-col justify-between gap-3"
            >
              <div>
                <div className="flex items-start justify-between gap-2">
                  <h3 className="font-semibold text-slate-900">{m.titulo}</h3>
                  {m.tratamiento === 'Es Prioritario' && (
                    <span className="shrink-0 bg-amber-100 text-amber-800 text-xs font-medium px-2 py-0.5 rounded-full">
                      Prioritario
                    </span>
                  )}
                </div>

                <p className="mt-1 text-xs text-slate-500">
                  {m.categoriaNombre} · {m.fuente}
                  {m.procedencia ? ` · ${m.procedencia}` : ''}
                </p>
                <p className="mt-2 text-sm text-slate-600">{m.descripcion}</p>
              </div>

              <div className="flex items-center justify-between pt-2 border-t border-slate-100">
                <a
                  href={m.enlace}
                  target="_blank"
                  rel="noreferrer"
                  className="text-sm font-medium text-blue-600 hover:underline"
                >
                  Ver recurso →
                </a>

                {esAdmin && (
                  <button
                    onClick={() => handleEliminar(m.id)}
                    className="text-xs text-red-600 hover:text-red-800 font-medium"
                  >
                    Eliminar
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {totalPages > 1 && (
        <div className="flex items-center justify-center gap-3 pt-2">
          <button
            disabled={page === 0}
            onClick={() => setPage((p) => p - 1)}
            className="px-3 py-1.5 text-sm bg-white border border-slate-300 rounded-lg disabled:opacity-40"
          >
            Anterior
          </button>
          <span className="text-sm text-slate-600">
            Página {page + 1} de {totalPages}
          </span>
          <button
            disabled={page + 1 >= totalPages}
            onClick={() => setPage((p) => p + 1)}
            className="px-3 py-1.5 text-sm bg-white border border-slate-300 rounded-lg disabled:opacity-40"
          >
            Siguiente
          </button>
        </div>
      )}
    </div>
  )
}
