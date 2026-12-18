import { useEffect, useMemo, useRef, useState } from 'react';
import type { FormEvent } from 'react';
import { crearResena } from '../api/client';
import type { Resena, ServicioResumen } from '../api/types';
import { formatoFecha } from '../utils/formato';

const LIMITE = 500;
const MAX_FOTOS = 3;

interface Props {
  items: Resena[];
  servicios: ServicioResumen[];
  onPublicada: () => void;
}

interface Estado {
  cargando: boolean;
  exito: string | null;
  error: string | null;
  campos: Record<string, string>;
}

const estadoInicial: Estado = { cargando: false, exito: null, error: null, campos: {} };

export function Resenas({ items, servicios, onPublicada }: Props) {
  const [nombre, setNombre] = useState('');
  const [apellido, setApellido] = useState('');
  const [servicioId, setServicioId] = useState('');
  const [valoracion, setValoracion] = useState(5);
  const [comentario, setComentario] = useState('');
  const [fotos, setFotos] = useState<File[]>([]);
  const [previews, setPreviews] = useState<string[]>([]);
  const [indices, setIndices] = useState<Record<string, number>>({});
  const [honeypot, setHoneypot] = useState('');
  const [estado, setEstado] = useState<Estado>(estadoInicial);
  const [formularioAbierto, setFormularioAbierto] = useState(false);
  const previewsRef = useRef<string[]>([]);

  const liberarPreviews = () => {
    previewsRef.current.forEach((url) => URL.revokeObjectURL(url));
    previewsRef.current = [];
    setPreviews([]);
  };

  useEffect(() => () => {
    previewsRef.current.forEach((url) => URL.revokeObjectURL(url));
    previewsRef.current = [];
  }, []);

  const errores = useMemo(() => {
    const e: Record<string, string> = {};
    if (nombre.trim().length < 2) e.nombre = 'Escribe tu nombre (al menos 2 caracteres).';
    if (apellido.trim().length < 2) e.apellido = 'Escribe tus apellidos (al menos 2 caracteres).';
    if (!servicioId) e.servicioId = 'Selecciona un servicio.';
    if (!comentario.trim()) e.comentario = 'Escribe tu comentario.';
    if (comentario.length > LIMITE) e.comentario = `Máximo ${LIMITE} caracteres.`;
    if (fotos.length > MAX_FOTOS) e.fotos = 'Máximo 3 fotos por reseña.';
    return e;
  }, [nombre, apellido, servicioId, comentario, fotos.length]);

  const valido = Object.keys(errores).length === 0;

  const seleccionarFotos = (archivos: FileList | null) => {
    previewsRef.current.forEach((url) => URL.revokeObjectURL(url));
    const lista = Array.from(archivos ?? []);
    const urls = lista.map((archivo) => URL.createObjectURL(archivo));
    previewsRef.current = urls;
    setFotos(lista);
    setPreviews(urls);
  };

  const limpiarCampos = () => {
    setNombre('');
    setApellido('');
    setServicioId('');
    setValoracion(5);
    setComentario('');
    liberarPreviews();
    setFotos([]);
    setHoneypot('');
  };

  const abrirFormulario = () => {
    setEstado(estadoInicial);
    setFormularioAbierto(true);
  };

  const cerrarFormulario = () => {
    setEstado(estadoInicial);
    limpiarCampos();
    setFormularioAbierto(false);
  };

  const enviar = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setEstado({ ...estadoInicial, error: valido ? null : 'Revisa los campos marcados.' });
    if (!valido) return;
    setEstado({ ...estadoInicial, cargando: true });
    try {
      await crearResena({
        nombreClienta: nombre.trim(),
        apellidoCliente: apellido.trim(),
        servicioId,
        valoracion,
        comentario: comentario.trim(),
        honeypot,
        fotos,
      });
      setEstado({ ...estadoInicial, exito: '¡Gracias! Tu reseña ya está publicada.' });
      limpiarCampos();
      setFormularioAbierto(false);
      onPublicada();
    } catch (error) {
      const apiError = error as { message?: string; campos?: Record<string, string> };
      setEstado({
        ...estadoInicial,
        error: apiError.message || 'No se pudo publicar la reseña. Inténtalo de nuevo.',
        campos: apiError.campos ?? {},
      });
    }
  };

  const moverFoto = (id: string, delta: number, total: number) => {
    setIndices((prev) => {
      const actual = prev[id] ?? 0;
      return { ...prev, [id]: (actual + delta + total) % total };
    });
  };

  return (
    <section className="section section-soft" id="resenas" aria-labelledby="resenas-titulo">
      <div className="section-heading">
        <p className="eyebrow">Lo que dice quienes me acompañan</p>
        <h2 id="resenas-titulo">Reseñas</h2>
      </div>

      {items.length === 0 ? (
        <p className="empty-state">Todavía no hay reseñas publicadas. ¡Puedes ser la primera!</p>
      ) : (
        <div className="grid-resenas">
          {items.map((resena) => {
            const totalFotos = resena.fotoUrls.length;
            const indice = Math.min(indices[resena.id] ?? 0, Math.max(totalFotos - 1, 0));
            const nombreCompleto = `${resena.nombreClienta} ${resena.apellidoCliente}`.trim();
            return (
              <article className="resena-card" key={resena.id}>
                {totalFotos > 0 && (
                  <div className="resena-fotos">
                    <img
                      src={resena.fotoUrls[indice]}
                      alt={`Foto ${indice + 1} de ${totalFotos} de la reseña de ${nombreCompleto}`}
                      className="resena-foto-actual"
                    />
                    {totalFotos > 1 && (
                      <div className="resena-controles">
                        <button type="button" className="btn-round" aria-label="Foto anterior"
                                onClick={() => moverFoto(resena.id, -1, totalFotos)}>‹</button>
                        <span className="resena-contador" aria-live="polite">{indice + 1}/{totalFotos}</span>
                        <button type="button" className="btn-round" aria-label="Foto siguiente"
                                onClick={() => moverFoto(resena.id, 1, totalFotos)}>›</button>
                      </div>
                    )}
                  </div>
                )}
                <div className="resena-body">
                  <p className="estrellas" aria-label={`${resena.valoracion} de 5 estrellas`}>{'★'.repeat(resena.valoracion)}{'☆'.repeat(5 - resena.valoracion)}</p>
                  <h3>{nombreCompleto}</h3>
                  <p className="resena-meta">{resena.nombreServicio} · {formatoFecha(resena.fecha)}</p>
                  <p>{resena.comentario}</p>
                </div>
              </article>
            );
          })}
        </div>
      )}

      {!formularioAbierto && (
        <div className="accion-resena">
          <button type="button" className="btn btn-primary" onClick={abrirFormulario}>Agregar reseña</button>
        </div>
      )}

      {estado.exito && <p className="success-box" role="status">{estado.exito}</p>}

      {formularioAbierto && (
        <div className="formulario-resena">
          <h3>Déjame tu reseña</h3>
          <p>Tu foto y tu opinión alegran mi día.</p>
          <form onSubmit={enviar} noValidate>
            <div className="campo">
              <label htmlFor="nombre-clienta">Nombre</label>
              <input id="nombre-clienta" value={nombre} onChange={(e) => setNombre(e.target.value)} aria-invalid={Boolean(errores.nombre || estado.campos.nombre)} aria-describedby="error-nombre" />
              {(errores.nombre || estado.campos.nombre) && <p className="campo-error" id="error-nombre" role="alert">{errores.nombre || estado.campos.nombre}</p>}
            </div>
            <div className="campo">
              <label htmlFor="apellidos-clienta">Apellidos</label>
              <input id="apellidos-clienta" value={apellido} onChange={(e) => setApellido(e.target.value)} aria-invalid={Boolean(errores.apellido || estado.campos.apellido)} aria-describedby="error-apellido" />
              {(errores.apellido || estado.campos.apellido) && <p className="campo-error" id="error-apellido" role="alert">{errores.apellido || estado.campos.apellido}</p>}
            </div>
            <div className="campo">
              <label htmlFor="servicio-resena">Servicio</label>
              <select id="servicio-resena" value={servicioId} onChange={(e) => setServicioId(e.target.value)} aria-invalid={Boolean(errores.servicioId || estado.campos.servicioId)} aria-describedby="error-servicio">
                <option value="">Selecciona un servicio</option>
                {servicios.map((servicio) => <option value={servicio.id} key={servicio.id}>{servicio.nombre}</option>)}
              </select>
              {(errores.servicioId || estado.campos.servicioId) && <p className="campo-error" id="error-servicio" role="alert">{errores.servicioId || estado.campos.servicioId}</p>}
            </div>
            <fieldset className="campo">
              <legend>Valoración</legend>
              <div className="valoracion-opciones">
                {[1, 2, 3, 4, 5].map((numero) => (
                  <label key={numero} className="valoracion-opcion">
                    <input type="radio" name="valoracion" value={numero} checked={valoracion === numero} onChange={() => setValoracion(numero)} />
                    <span>{numero} ★</span>
                  </label>
                ))}
              </div>
            </fieldset>
            <div className="campo">
              <label htmlFor="comentario">Comentario</label>
              <textarea id="comentario" rows={4} maxLength={LIMITE} value={comentario} onChange={(e) => setComentario(e.target.value)} aria-invalid={Boolean(errores.comentario || estado.campos.comentario)} aria-describedby="contador-comentario error-comentario" />
              <p className="contador" id="contador-comentario">{comentario.length}/{LIMITE}</p>
              {(errores.comentario || estado.campos.comentario) && <p className="campo-error" id="error-comentario" role="alert">{errores.comentario || estado.campos.comentario}</p>}
            </div>
            <div className="campo">
              <label htmlFor="fotos">Fotos (opcional, hasta 3)</label>
              <input id="fotos" type="file" multiple accept="image/*" onChange={(e) => seleccionarFotos(e.target.files)} aria-invalid={Boolean(errores.fotos || estado.campos.fotos)} aria-describedby="error-fotos" />
              {previews.length > 0 && (
                <div className="foto-previews">
                  {previews.map((url, indice) => (
                    <img src={url} alt={`Vista previa ${indice + 1}`} className="foto-preview" key={url} />
                  ))}
                </div>
              )}
              {(errores.fotos || estado.campos.fotos) && <p className="campo-error" id="error-fotos" role="alert">{errores.fotos || estado.campos.fotos}</p>}
            </div>
            <div className="honeypot" aria-hidden="true">
              <label htmlFor="honeypot">No llenar</label>
              <input id="honeypot" type="text" tabIndex={-1} autoComplete="off" value={honeypot} onChange={(e) => setHoneypot(e.target.value)} />
            </div>
            {estado.error && <p className="error-box" role="alert">{estado.error}</p>}
            <div className="acciones-formulario">
              <button type="submit" className="btn btn-primary" disabled={estado.cargando}>
                {estado.cargando ? 'Publicando…' : 'Publicar reseña'}
              </button>
              <button type="button" className="btn btn-outline" onClick={cerrarFormulario}>Cancelar</button>
            </div>
          </form>
        </div>
      )}
    </section>
  );
}
