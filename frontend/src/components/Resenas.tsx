import { useMemo, useState } from 'react';
import type { FormEvent } from 'react';
import { crearResena } from '../api/client';
import type { Resena, ServicioResumen } from '../api/types';
import { formatoFecha } from '../utils/formato';

const LIMITE = 500;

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
  const [servicioId, setServicioId] = useState('');
  const [valoracion, setValoracion] = useState(5);
  const [comentario, setComentario] = useState('');
  const [foto, setFoto] = useState<File | null>(null);
  const [preview, setPreview] = useState<string | null>(null);
  const [honeypot, setHoneypot] = useState('');
  const [estado, setEstado] = useState<Estado>(estadoInicial);
  const [formularioAbierto, setFormularioAbierto] = useState(false);

  const errores = useMemo(() => {
    const e: Record<string, string> = {};
    if (nombre.trim().length < 2) e.nombre = 'Escribe tu nombre (al menos 2 caracteres).';
    if (!servicioId) e.servicioId = 'Selecciona un servicio.';
    if (!comentario.trim()) e.comentario = 'Escribe tu comentario.';
    if (comentario.length > LIMITE) e.comentario = `Máximo ${LIMITE} caracteres.`;
    if (!foto) e.foto = 'Selecciona una foto.';
    return e;
  }, [nombre, servicioId, comentario, foto]);

  const valido = Object.keys(errores).length === 0;

  const seleccionarFoto = (archivo: File | null) => {
    setFoto(archivo);
    setPreview(archivo ? URL.createObjectURL(archivo) : null);
  };

  const limpiarCampos = () => {
    setNombre('');
    setServicioId('');
    setValoracion(5);
    setComentario('');
    seleccionarFoto(null);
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
    if (!valido || !foto) return;
    setEstado({ ...estadoInicial, cargando: true });
    try {
      await crearResena({ nombreClienta: nombre.trim(), servicioId, valoracion, comentario: comentario.trim(), honeypot, foto });
      setEstado({ ...estadoInicial, exito: '¡Gracias! Tu reseña quedó pendiente de publicación.' });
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
          {items.map((resena) => (
            <article className="resena-card" key={resena.id}>
              {resena.fotoUrl && <img src={resena.fotoUrl} alt={`Foto enviada por ${resena.nombreClienta}`} className="resena-foto" />}
              <div className="resena-body">
                <p className="estrellas" aria-label={`${resena.valoracion} de 5 estrellas`}>{'★'.repeat(resena.valoracion)}{'☆'.repeat(5 - resena.valoracion)}</p>
                <h3>{resena.nombreClienta}</h3>
                <p className="resena-meta">{resena.nombreServicio} · {formatoFecha(resena.fecha)}</p>
                <p>{resena.comentario}</p>
              </div>
            </article>
          ))}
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
          <p>Tu foto y tu opinión alegran mi día. La publicaré después de revisarla.</p>
          <form onSubmit={enviar} noValidate>
            <div className="campo">
              <label htmlFor="nombre-clienta">Nombre</label>
              <input id="nombre-clienta" value={nombre} onChange={(e) => setNombre(e.target.value)} aria-invalid={Boolean(errores.nombre || estado.campos.nombre)} aria-describedby="error-nombre" />
              {(errores.nombre || estado.campos.nombre) && <p className="campo-error" id="error-nombre" role="alert">{errores.nombre || estado.campos.nombre}</p>}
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
              <label htmlFor="foto">Foto</label>
              <input id="foto" type="file" accept="image/*" onChange={(e) => seleccionarFoto(e.target.files?.[0] ?? null)} aria-invalid={Boolean(errores.foto || estado.campos.foto)} aria-describedby="error-foto" />
              {preview && <img src={preview} alt="Vista previa de tu foto" className="foto-preview" />}
              {(errores.foto || estado.campos.foto) && <p className="campo-error" id="error-foto" role="alert">{errores.foto || estado.campos.foto}</p>}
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
