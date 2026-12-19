import { useEffect, useState } from 'react'
import { apiRequest } from '../api'

export default function JornadasPanel({ user }) {
  const [jornadas, setJornadas] = useState([])
  const [categorias, setCategorias] = useState([])
  const [categoriaId, setCategoriaId] = useState('')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(true)
  const [mostrarForm, setMostrarForm] = useState(false)

  const [form, setForm] = useState({
    titulo: '',
    referenteInstitucional: '',
    objetivoPedagogico: '',
    categoriaId: ''
  })

  const esAdmin = user?.rol === 'ADMIN'

  useEffect(() => {
    apiRequest('/api/categorias')
      .then((data) => {
        setCategorias(data)
        if (data.length > 0) {
          setForm((prev) => ({ ...prev, categoriaId: prev.categoriaId || String(data[0].id) }))
        }
      })
      .catch(() => {})
  }, [])

  useEffect(() => {
    cargarJornadas()
  }, [categoriaId, page])

  async function cargarJornadas() {
    setCargando(true)
    setError('')
    try {
      const params = new URLSearchParams({ page, size: 10, sort: 'id,ASC' })
      if (categoriaId) {
        params.append('categoriaId', categoriaId)
      }
      const data = await apiRequest(`/api/jornadas?${params.toString()}`)
      setJornadas(data.content || [])
      setTotalPages(data.page?.totalPages || 0)
    } catch (err) {
      setError(err.message)
    } finally {
      setCargando(false)
    }
  }

  async function handleCrear(e) {
    e.preventDefault()
    setError('')
    try {
      await apiRequest('/api/jornadas', {
        method: 'POST',
        body: JSON.stringify({
          ...form,
          categoriaId: Number(form.categoriaId)
        })
      })
      setMostrarForm(false)
      setForm((prev) => ({
        ...prev,
        titulo: '',
        referenteInstitucional: '',
        objetivoPedagogico: ''
      }))
      cargarJornadas()
    } catch (err) {
      setError(err.message)
    }
  }

  async function handleEliminar(id) {
    if (!confirm('¿Eliminar esta jornada?')) return
    setError('')
    try {
      await apiRequest(`/api/jornadas/${id}`, { method: 'DELETE' })
      cargarJornadas()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h2 className="text-lg font-semibold text-slate-900">Jornadas</h2>

        <div className="flex items-center gap-2">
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

          {esAdmin && (
            <button
              onClick={() => setMostrarForm((v) => !v)}
              className="px-3.5 py-2 bg-slate-900 text-white text-sm font-medium rounded-lg hover:bg-slate-800 transition"
            >
              {mostrarForm ? 'Cancelar' : '+ Nueva jornada'}
            </button>
          )}
        </div>
      </div>

      {error && (
        <p className="text-sm text-red-600 bg-red-50 border border-red-200 rounded-lg px-3 py-2">
          {error}
        </p>
      )}

      {mostrarForm && esAdmin && (
        <form
          onSubmit={handleCrear}
          className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm grid gap-3 md:grid-cols-2"
        >
          <input
            required
            placeholder="Título de la jornada"
            value={form.titulo}
            onChange={(e) => setForm({ ...form, titulo: e.target.value })}
            className="px-3 py-2 border border-slate-300 rounded-lg text-sm"
          />
          <input
            required
            placeholder="Referente institucional"
            value={form.referenteInstitucional}
            onChange={(e) => setForm({ ...form, referenteInstitucional: e.target.value })}
            className="px-3 py-2 border border-slate-300 rounded-lg text-sm"
          />
          <select
            required
            value={form.categoriaId}
            onChange={(e) => setForm({ ...form, categoriaId: e.target.value })}
            className="px-3 py-2 bg-white border border-slate-300 rounded-lg text-sm md:col-span-2"
          >
            {categorias.map((c) => (
              <option key={c.id} value={c.id}>
                {c.nombre}
              </option>
            ))}
          </select>
          <textarea
            rows={2}
            placeholder="Objetivo pedagógico (opcional)"
            value={form.objetivoPedagogico}
            onChange={(e) => setForm({ ...form, objetivoPedagogico: e.target.value })}
            className="px-3 py-2 border border-slate-300 rounded-lg text-sm md:col-span-2"
          />
          <div className="md:col-span-2 flex justify-end">
            <button
              type="submit"
              className="px-4 py-2 bg-slate-900 text-white text-sm font-medium rounded-lg hover:bg-slate-800"
            >
              Guardar jornada
            </button>
          </div>
        </form>
      )}

      {cargando ? (
        <p className="text-sm text-slate-500">Cargando jornadas...</p>
      ) : jornadas.length === 0 ? (
        <div className="bg-white rounded-xl border border-slate-200 p-6 text-sm text-slate-500">
          No hay jornadas para mostrar.
        </div>
      ) : (
        <div className="grid gap-4 md:grid-cols-2">
          {jornadas.map((j) => (
            <div
              key={j.id}
              className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm flex flex-col justify-between gap-3"
            >
              <div>
                <h3 className="font-semibold text-slate-900">{j.titulo}</h3>
                <p className="mt-1 text-xs text-slate-500">
                  {j.categoriaNombre} · Referente: {j.referenteInstitucional}
                </p>
                {j.objetivoPedagogico && (
                  <p className="mt-2 text-sm text-slate-600">{j.objetivoPedagogico}</p>
                )}
              </div>

              {esAdmin && (
                <div className="flex justify-end pt-2 border-t border-slate-100">
                  <button
                    onClick={() => handleEliminar(j.id)}
                    className="text-xs text-red-600 hover:text-red-800 font-medium"
                  >
                    Eliminar
                  </button>
                </div>
              )}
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
