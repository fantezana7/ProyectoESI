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
  const [mostrarForm, setMostrarForm] = useState(false)

  const [form, setForm] = useState({
    titulo: '',
    categoriaId: '',
    descripcion: '',
    fuente: '',
    enlace: '',
    tratamiento: 'Normal',
    procedencia: ''
  })

  const [detalleId, setDetalleId] = useState(null)
  const [detalle, setDetalle] = useState(null)
  const [propuestasAceptadas, setPropuestasAceptadas] = useState([])
  const [propuestaSeleccionada, setPropuestaSeleccionada] = useState('')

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

  async function handleCrear(e) {
    e.preventDefault()
    setError('')
    try {
      await apiRequest('/api/materiales', {
        method: 'POST',
        body: JSON.stringify({
          ...form,
          categoriaId: Number(form.categoriaId),
          procedencia: form.procedencia.trim() || null
        })
      })
      setMostrarForm(false)
      setForm((prev) => ({
        ...prev,
        titulo: '',
        descripcion: '',
        fuente: '',
        enlace: '',
        procedencia: ''
      }))
      cargarMateriales()
    } catch (err) {
      setError(err.message)
    }
  }

  async function handleToggleDetalle(material) {
    if (detalleId === material.id) {
      setDetalleId(null)
      setDetalle(null)
      return
    }
    setError('')
    try {
      const data = await apiRequest(`/api/materiales/${material.id}`)
      setDetalleId(material.id)
      setDetalle(data)

      if (esAdmin) {
        const aceptadas = await apiRequest(`/api/propuestas/aceptadas?categoriaId=${material.categoriaId}`)
        setPropuestasAceptadas(aceptadas || [])
        setPropuestaSeleccionada(aceptadas.length > 0 ? String(aceptadas[0].id) : '')
      }
    } catch (err) {
      setError(err.message)
    }
  }

  async function handleAsignarPropuesta(materialId) {
    if (!propuestaSeleccionada) return
    setError('')
    try {
      const actualizado = await apiRequest(
        `/api/materiales/${materialId}/propuestas/${propuestaSeleccionada}`,
        { method: 'POST' }
      )
      setDetalle(actualizado)
      cargarMateriales()
    } catch (err) {
      setError(err.message)
    }
  }

  async function handleEliminar(id) {
    if (!confirm('¿Eliminar este material?')) return
    try {
      await apiRequest(`/api/materiales/${id}`, { method: 'DELETE' })
      if (detalleId === id) {
        setDetalleId(null)
        setDetalle(null)
      }
      cargarMateriales()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h2 className="text-lg font-semibold text-slate-900">Materiales</h2>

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
              {mostrarForm ? 'Cancelar' : '+ Nuevo material'}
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
            placeholder="Título"
            value={form.titulo}
            onChange={(e) => setForm({ ...form, titulo: e.target.value })}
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
            required
            placeholder="Fuente (ej: Ministerio de Educación)"
            value={form.fuente}
            onChange={(e) => setForm({ ...form, fuente: e.target.value })}
            className="px-3 py-2 border border-slate-300 rounded-lg text-sm"
          />
          <input
            required
            placeholder="Enlace (https://...)"
            value={form.enlace}
            onChange={(e) => setForm({ ...form, enlace: e.target.value })}
            className="px-3 py-2 border border-slate-300 rounded-lg text-sm"
          />
          <input
            placeholder="Procedencia (opcional, ej: Propuesta)"
            value={form.procedencia}
            onChange={(e) => setForm({ ...form, procedencia: e.target.value })}
            className="px-3 py-2 border border-slate-300 rounded-lg text-sm"
          />
          <input
            placeholder="Tratamiento (ej: Normal)"
            value={form.tratamiento}
            onChange={(e) => setForm({ ...form, tratamiento: e.target.value })}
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
              Guardar material
            </button>
          </div>
        </form>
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

              <div className="flex items-center justify-between pt-2 border-t border-slate-100 gap-2">
                <div className="flex items-center gap-3">
                  <a
                    href={m.enlace}
                    target="_blank"
                    rel="noreferrer"
                    className="text-sm font-medium text-blue-600 hover:underline"
                  >
                    Ver recurso →
                  </a>
                  <button
                    onClick={() => handleToggleDetalle(m)}
                    className="text-xs font-medium text-slate-600 hover:text-slate-900"
                  >
                    {detalleId === m.id ? 'Ocultar detalle' : 'Ver detalle'}
                  </button>
                </div>

                {esAdmin && (
                  <button
                    onClick={() => handleEliminar(m.id)}
                    className="text-xs text-red-600 hover:text-red-800 font-medium"
                  >
                    Eliminar
                  </button>
                )}
              </div>

              {detalleId === m.id && detalle && (
                <div className="mt-2 pt-3 border-t border-slate-100 space-y-2 text-xs">
                  <p className="font-semibold text-slate-700">
                    Propuestas asociadas ({detalle.propuestas?.length || 0})
                  </p>
                  {detalle.propuestas?.length > 0 ? (
                    <ul className="list-disc list-inside text-slate-600 space-y-1">
                      {detalle.propuestas.map((p) => (
                        <li key={p.id}>{p.titulo}</li>
                      ))}
                    </ul>
                  ) : (
                    <p className="text-slate-400">Sin propuestas asociadas.</p>
                  )}

                  {esAdmin && (
                    <div className="flex gap-2 pt-2">
                      <select
                        value={propuestaSeleccionada}
                        onChange={(e) => setPropuestaSeleccionada(e.target.value)}
                        className="flex-1 px-2 py-1.5 bg-white border border-slate-300 rounded-lg text-xs"
                      >
                        {propuestasAceptadas.length === 0 ? (
                          <option value="">Sin propuestas aceptadas en esta categoría</option>
                        ) : (
                          propuestasAceptadas.map((p) => (
                            <option key={p.id} value={p.id}>
                              {p.titulo}
                            </option>
                          ))
                        )}
                      </select>
                      <button
                        disabled={!propuestaSeleccionada}
                        onClick={() => handleAsignarPropuesta(m.id)}
                        className="px-2.5 py-1.5 bg-slate-900 text-white rounded-lg disabled:opacity-40"
                      >
                        Asignar
                      </button>
                    </div>
                  )}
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
