import { useEffect, useState } from 'react'
import { apiRequest } from '../api'

const ESTADOS_BADGE = {
  PENDIENTE: 'bg-amber-100 text-amber-800',
  ACEPTADA: 'bg-emerald-100 text-emerald-800',
  RECHAZADA: 'bg-red-100 text-red-800'
}

export default function PropuestasPanel({ user }) {
  const [propuestas, setPropuestas] = useState([])
  const [categorias, setCategorias] = useState([])
  const [estadoFiltro, setEstadoFiltro] = useState('')
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(true)
  const [mostrarForm, setMostrarForm] = useState(false)
  const [editandoId, setEditandoId] = useState(null)

  const [form, setForm] = useState({
    titulo: '',
    origen: '',
    categoriaId: '',
    autor: '',
    fecha: new Date().toISOString().slice(0, 10),
    descripcion: '',
    motivacion: ''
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
    cargarPropuestas()
  }, [estadoFiltro, page])

  async function cargarPropuestas() {
    setCargando(true)
    setError('')
    try {
      const params = new URLSearchParams({ page, size: 10, sort: 'id,ASC' })
      if (estadoFiltro) {
        params.append('estado', estadoFiltro)
      }
      const data = await apiRequest(`/api/propuestas?${params.toString()}`)
      setPropuestas(data.content || [])
      setTotalPages(data.page?.totalPages || 0)
    } catch (err) {
      setError(err.message)
    } finally {
      setCargando(false)
    }
  }

  function resetForm() {
    setMostrarForm(false)
    setEditandoId(null)
    setForm({
      titulo: '',
      origen: '',
      categoriaId: categorias.length > 0 ? String(categorias[0].id) : '',
      autor: '',
      fecha: new Date().toISOString().slice(0, 10),
      descripcion: '',
      motivacion: ''
    })
  }

  function handleEditar(p) {
    setError('')
    setEditandoId(p.id)
    setForm({
      titulo: p.titulo || '',
      origen: p.origen || '',
      categoriaId: String(p.categoriaId),
      autor: p.autor || '',
      fecha: p.fecha || new Date().toISOString().slice(0, 10),
      descripcion: p.descripcion || '',
      motivacion: p.motivacion || ''
    })
    setMostrarForm(true)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  async function handleGuardar(e) {
    e.preventDefault()
    setError('')
    try {
      const payload = {
        ...form,
        categoriaId: Number(form.categoriaId)
      }
      if (editandoId) {
        await apiRequest(`/api/propuestas/${editandoId}`, {
          method: 'PUT',
          body: JSON.stringify(payload)
        })
      } else {
        await apiRequest('/api/propuestas', {
          method: 'POST',
          body: JSON.stringify(payload)
        })
      }
      resetForm()
      cargarPropuestas()
    } catch (err) {
      setError(err.message)
    }
  }

  async function handleCambiarEstado(id, nuevoEstado) {
    let motivoRechazo = null
    if (nuevoEstado === 'RECHAZADA') {
      motivoRechazo = prompt('Indicá el motivo de rechazo:')
      if (!motivoRechazo || !motivoRechazo.trim()) return
    }

    setError('')
    try {
      await apiRequest(`/api/propuestas/${id}/estado`, {
        method: 'PATCH',
        body: JSON.stringify({ estado: nuevoEstado, motivoRechazo })
      })
      cargarPropuestas()
    } catch (err) {
      setError(err.message)
    }
  }

  async function handleEliminar(id) {
    if (!confirm('¿Eliminar esta propuesta?')) return
    setError('')
    try {
      await apiRequest(`/api/propuestas/${id}`, { method: 'DELETE' })
      cargarPropuestas()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h2 className="text-lg font-semibold text-slate-900">Propuestas</h2>

        <div className="flex items-center gap-2">
          <select
            value={estadoFiltro}
            onChange={(e) => { setEstadoFiltro(e.target.value); setPage(0) }}
            className="px-3 py-2 bg-white border border-slate-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-slate-900"
          >
            <option value="">Todos los estados</option>
            <option value="PENDIENTE">Pendiente</option>
            <option value="ACEPTADA">Aceptada</option>
            <option value="RECHAZADA">Rechazada</option>
          </select>

          <button
            onClick={() => (mostrarForm ? resetForm() : setMostrarForm(true))}
            className="px-3.5 py-2 bg-slate-900 text-white text-sm font-medium rounded-lg hover:bg-slate-800 transition"
          >
            {mostrarForm ? 'Cancelar' : '+ Nueva propuesta'}
          </button>
        </div>
      </div>

      {error && (
        <p className="text-sm text-red-600 bg-red-50 border border-red-200 rounded-lg px-3 py-2">
          {error}
        </p>
      )}

      {mostrarForm && (
        <form
          onSubmit={handleGuardar}
          className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm grid gap-3 md:grid-cols-2"
        >
          <input
            required
            placeholder="Título"
            value={form.titulo}
            onChange={(e) => setForm({ ...form, titulo: e.target.value })}
            className="px-3 py-2 border border-slate-300 rounded-lg text-sm"
          />
          <input
            required
            placeholder="Origen (ej: Docente, Estudiantes)"
            value={form.origen}
            onChange={(e) => setForm({ ...form, origen: e.target.value })}
            className="px-3 py-2 border border-slate-300 rounded-lg text-sm"
          />
          <select
            required
            value={form.categoriaId}
            onChange={(e) => setForm({ ...form, categoriaId: e.target.value })}
            className="px-3 py-2 bg-white border border-slate-300 rounded-lg text-sm"
          >
            {categorias.map((c) => (
              <option key={c.id} value={c.id}>
                {c.nombre}
              </option>
            ))}
          </select>
          <input
            placeholder="Autor (opcional)"
            value={form.autor}
            onChange={(e) => setForm({ ...form, autor: e.target.value })}
            className="px-3 py-2 border border-slate-300 rounded-lg text-sm"
          />
          <input
            required
            type="date"
            value={form.fecha}
            onChange={(e) => setForm({ ...form, fecha: e.target.value })}
            className="px-3 py-2 border border-slate-300 rounded-lg text-sm"
          />
          <input
            required
            placeholder="Motivación"
            value={form.motivacion}
            onChange={(e) => setForm({ ...form, motivacion: e.target.value })}
            className="px-3 py-2 border border-slate-300 rounded-lg text-sm"
          />
          <textarea
            required
            rows={2}
            placeholder="Descripción"
            value={form.descripcion}
            onChange={(e) => setForm({ ...form, descripcion: e.target.value })}
            className="px-3 py-2 border border-slate-300 rounded-lg text-sm md:col-span-2"
          />
          <div className="md:col-span-2 flex justify-end">
            <button
              type="submit"
              className="px-4 py-2 bg-slate-900 text-white text-sm font-medium rounded-lg hover:bg-slate-800"
            >
              {editandoId ? 'Guardar cambios' : 'Guardar propuesta'}
            </button>
          </div>
        </form>
      )}

      {cargando ? (
        <p className="text-sm text-slate-500">Cargando propuestas...</p>
      ) : propuestas.length === 0 ? (
        <div className="bg-white rounded-xl border border-slate-200 p-6 text-sm text-slate-500">
          No hay propuestas para mostrar.
        </div>
      ) : (
        <div className="space-y-3">
          {propuestas.map((p) => (
            <div
              key={p.id}
              className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm flex flex-col gap-3"
            >
              <div className="flex items-start justify-between gap-3">
                <div>
                  <h3 className="font-semibold text-slate-900">{p.titulo}</h3>
                  <p className="text-xs text-slate-500 mt-0.5">
                    {p.categoriaNombre} · {p.origen}
                    {p.autor ? ` · ${p.autor}` : ''} · {p.fecha}
                  </p>
                </div>
                <span className={`shrink-0 text-xs font-medium px-2.5 py-0.5 rounded-full ${ESTADOS_BADGE[p.estado] || 'bg-slate-100 text-slate-700'}`}>
                  {p.estado}
                </span>
              </div>

              <p className="text-sm text-slate-600">{p.descripcion}</p>
              <p className="text-xs text-slate-500">
                <span className="font-medium text-slate-700">Motivación:</span> {p.motivacion}
              </p>

              {p.motivoRechazo && (
                <p className="text-xs text-red-700 bg-red-50 border border-red-200 rounded-lg px-3 py-1.5">
                  <span className="font-medium">Motivo de rechazo:</span> {p.motivoRechazo}
                </p>
              )}

              {esAdmin && (
                <div className="flex flex-wrap items-center gap-2 pt-2 border-t border-slate-100">
                  {p.estado !== 'ACEPTADA' && (
                    <button
                      onClick={() => handleCambiarEstado(p.id, 'ACEPTADA')}
                      className="text-xs px-2.5 py-1 bg-emerald-600 text-white rounded-lg hover:bg-emerald-700"
                    >
                      Aceptar
                    </button>
                  )}
                  {p.estado !== 'RECHAZADA' && (
                    <button
                      onClick={() => handleCambiarEstado(p.id, 'RECHAZADA')}
                      className="text-xs px-2.5 py-1 bg-red-600 text-white rounded-lg hover:bg-red-700"
                    >
                      Rechazar
                    </button>
                  )}
                  <button
                    onClick={() => handleEditar(p)}
                    className="ml-auto text-xs text-slate-700 hover:text-slate-900 font-medium"
                  >
                    Editar
                  </button>
                  <button
                    onClick={() => handleEliminar(p.id)}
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
