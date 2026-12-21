import { useEffect, useMemo, useRef, useState } from 'react';
import type { FormEvent } from 'react';
import { crearResena, editarResena, eliminarResena } from '../api/client';
import type { Resena, ServicioResumen } from '../api/types';
import { formatoFecha } from '../utils/formato';

const LIMITE = 500;
const MAX_FOTOS = 3;
const NOMBRE_REGEX = /^[\p{L}]+(?:[ '\-][\p{L}]+)*$/u;
const CLAVE_EDICIONES = 'mely.ediciones.resenas';

interface EdicionGuardada {
  token: string;
  editableHasta: number;
}

type Ediciones = Record<string, EdicionGuardada>;

interface Props {
  items: Resena[];
  servicios: ServicioResumen[];
  esAdmin?: boolean;
  onPublicada: () => void;
}

interface Estado {
  cargando: boolean;
  exito: string | null;
  error: string | null;
  campos: Record<string, string>;
}

const estadoInicial: Estado = { cargando: false, exito: null, error: null, campos: {} };

function leerEdiciones(): Ediciones {
  try {
    const crudo = localStorage.getItem(CLAVE_EDICIONES);
    if (!crudo) return {};
    const datos = JSON.parse(crudo) as Ediciones;
    return datos && typeof datos === 'object' ? datos : {};
  } catch {
    return {};
  }
}

function guardarEdiciones(datos: Ediciones): void {
  try {
    localStorage.setItem(CLAVE_EDICIONES, JSON.stringify(datos));
  } catch {
    // almacenamiento no disponible: la edición no podrá ofrecerse en este navegador
  }
}

function tiempoRestante(milisegundos: number): string {
  const segundos = Math.max(0, Math.ceil(milisegundos / 1000));
  return `${Math.floor(segundos / 60)}:${String(segundos % 60).padStart(2, '0')}`;
}

export function Resenas({ items, servicios, esAdmin = false, onPublicada }: Props) {
  const [nombre, setNombre] = useState('');
  const [apellido, setApellido] = useState('');
  const [servicioIds, setServicioIds] = useState<string[]>([]);
  const [opcionIds, setOpcionIds] = useState<string[]>([]);
  const [valoracion, setValoracion] = useState(5);
  const [comentario, setComentario] = useState('');
  const [fotos, setFotos] = useState<File[]>([]);
  const [previews, setPreviews] = useState<string[]>([]);
  const [reemplazarFotos, setReemplazarFotos] = useState(false);
  const [indices, setIndices] = useState<Record<string, number>>({});
  const [honeypot, setHoneypot] = useState('');
  const [estado, setEstado] = useState<Estado>(estadoInicial);
  const [formularioAbierto, setFormularioAbierto] = useState(false);
  const [resenaEditando, setResenaEditando] = useState<Resena | null>(null);
  const [ediciones, setEdiciones] = useState<Ediciones>(() => leerEdiciones());
  const [ahora, setAhora] = useState(() => Date.now());
  const [errorAdmin, setErrorAdmin] = useState<string | null>(null);
  const [eliminandoId, setEliminandoId] = useState<string | null>(null);
  const previewsRef = useRef<string[]>([]);
  const cerrarRef = useRef<HTMLButtonElement>(null);
  const exitoTimerRef = useRef<number | null>(null);

  const liberarPreviews = () => {
    previewsRef.current.forEach((url) => URL.revokeObjectURL(url));
    previewsRef.current = [];
    setPreviews([]);
  };

  useEffect(() => () => {
    previewsRef.current.forEach((url) => URL.revokeObjectURL(url));
    previewsRef.current = [];
    if (exitoTimerRef.current !== null) {
      window.clearTimeout(exitoTimerRef.current);
    }
  }, []);

  useEffect(() => {
    if (exitoTimerRef.current !== null) {
      window.clearTimeout(exitoTimerRef.current);
      exitoTimerRef.current = null;
    }
    if (!estado.exito) return;
    exitoTimerRef.current = window.setTimeout(() => {
      setEstado((prev) => ({ ...prev, exito: null }));
      exitoTimerRef.current = null;
    }, 4500);
    return () => {
      if (exitoTimerRef.current !== null) {
        window.clearTimeout(exitoTimerRef.current);
        exitoTimerRef.current = null;
      }
    };
  }, [estado.exito]);

  useEffect(() => {
    const temporizador = window.setInterval(() => {
      const momento = Date.now();
      setAhora(momento);
      const vigentes = Object.fromEntries(
        Object.entries(leerEdiciones()).filter(([, datos]) => datos.editableHasta > momento),
      );
      if (Object.keys(vigentes).length !== Object.keys(ediciones).length) {
        guardarEdiciones(vigentes);
        setEdiciones(vigentes);
      }
    }, 1000);
    return () => window.clearInterval(temporizador);
  }, [ediciones]);

  const seleccionados = useMemo(
    () => servicios.filter((servicio) => servicioIds.includes(servicio.id)),
    [servicios, servicioIds],
  );

  const errores = useMemo(() => {
    const e: Record<string, string> = {};
    const nombreLimpio = nombre.trim();
    const apellidoLimpio = apellido.trim();
    if (nombreLimpio.length < 2 || nombreLimpio.length > 80) {
      e.nombre = 'Escribe tu nombre (entre 2 y 80 caracteres).';
    } else if (!NOMBRE_REGEX.test(nombreLimpio)) {
      e.nombre = 'El nombre solo puede contener letras, espacios, apóstrofe o guion.';
    }
    if (apellidoLimpio.length < 2 || apellidoLimpio.length > 80) {
      e.apellido = 'Escribe tus apellidos (entre 2 y 80 caracteres).';
    } else if (!NOMBRE_REGEX.test(apellidoLimpio)) {
      e.apellido = 'Los apellidos solo pueden contener letras, espacios, apóstrofe o guion.';
    }
    if (servicioIds.length === 0) e.servicioIds = 'Selecciona al menos un servicio.';
    const permitidas = new Set(
      seleccionados.flatMap((servicio) => servicio.opciones.filter((opcion) => opcion.activo)
        .map((opcion) => opcion.id)),
    );
    if (opcionIds.some((id) => !permitidas.has(id))) {
      e.opcionIds = 'Las opciones deben pertenecer a los servicios seleccionados.';
    } else if (seleccionados.some((servicio) => servicio.opciones.some((opcion) => opcion.activo)
      && !opcionIds.some((id) => servicio.opciones.some((opcion) => opcion.id === id && opcion.activo)))) {
      e.opcionIds = 'Selecciona una opción para cada servicio que la requiera.';
    }
    if (!comentario.trim()) e.comentario = 'Escribe tu comentario.';
    if (comentario.length > LIMITE) e.comentario = `Máximo ${LIMITE} caracteres.`;
    if (fotos.length > MAX_FOTOS) e.fotos = 'Máximo 3 fotos por reseña.';
    return e;
  }, [nombre, apellido, servicioIds, opcionIds, seleccionados, comentario, fotos.length]);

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
    setServicioIds([]);
    setOpcionIds([]);
    setValoracion(5);
    setComentario('');
    liberarPreviews();
    setFotos([]);
    setReemplazarFotos(false);
    setHoneypot('');
  };

  const abrirFormulario = () => {
    setEstado(estadoInicial);
    setResenaEditando(null);
    limpiarCampos();
    setFormularioAbierto(true);
  };

  const cerrarFormulario = () => {
    setEstado(estadoInicial);
    limpiarCampos();
    setResenaEditando(null);
    setFormularioAbierto(false);
  };

  const cerrarTrasGuardar = () => {
    limpiarCampos();
    setResenaEditando(null);
    setFormularioAbierto(false);
  };

  useEffect(() => {
    if (!formularioAbierto) return;
    cerrarRef.current?.focus();
    const onKey = (event: KeyboardEvent) => { if (event.key === 'Escape') cerrarFormulario(); };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [formularioAbierto]);

  const alternarServicio = (id: string, marcado: boolean) => {
    const proximos = marcado ? [...servicioIds, id] : servicioIds.filter((actual) => actual !== id);
    setServicioIds(proximos);
    const permitidas = new Set(
      servicios.filter((servicio) => proximos.includes(servicio.id))
        .flatMap((servicio) => servicio.opciones.map((opcion) => opcion.id)),
    );
    setOpcionIds((prev) => prev.filter((opcionId) => permitidas.has(opcionId)));
  };

  const alternarOpcion = (id: string, marcado: boolean) => {
    setOpcionIds((prev) => marcado ? [...prev, id] : prev.filter((actual) => actual !== id));
  };

  const abrirEdicion = (resena: Resena) => {
    const datos = ediciones[resena.id];
    if (!datos || datos.editableHasta <= Date.now()) {
      const vigentes = { ...ediciones };
      delete vigentes[resena.id];
      guardarEdiciones(vigentes);
      setEdiciones(vigentes);
      setErrorAdmin('El tiempo para editar esa reseña ha terminado.');
      return;
    }
    const nombresServicios = new Set(resena.servicios?.length ? resena.servicios : [resena.nombreServicio]);
    const idsServicios = servicios
      .filter((servicio) => nombresServicios.has(servicio.nombre))
      .map((servicio) => servicio.id);
    const nombresOpciones = new Set(resena.opciones ?? []);
    const idsOpciones = servicios
      .filter((servicio) => idsServicios.includes(servicio.id))
      .flatMap((servicio) => servicio.opciones
        .filter((opcion) => nombresOpciones.has(opcion.nombre))
        .map((opcion) => opcion.id));

    setEstado(estadoInicial);
    setErrorAdmin(null);
    setNombre(resena.nombreClienta);
    setApellido(resena.apellidoCliente);
    setServicioIds(idsServicios);
    setOpcionIds(idsOpciones);
    setValoracion(resena.valoracion);
    setComentario(resena.comentario);
    liberarPreviews();
    setFotos([]);
    setReemplazarFotos(false);
    setResenaEditando(resena);
    setFormularioAbierto(true);
  };

  const descartarEdicion = (id: string) => {
    const vigentes = { ...ediciones };
    delete vigentes[id];
    guardarEdiciones(vigentes);
    setEdiciones(vigentes);
  };

  const eliminar = async (resena: Resena) => {
    if (!window.confirm('¿Eliminar esta reseña? Esta acción no se puede deshacer.')) return;
    setErrorAdmin(null);
    setEliminandoId(resena.id);
    try {
      await eliminarResena(resena.id);
      descartarEdicion(resena.id);
      onPublicada();
    } catch (error) {
      setErrorAdmin((error as Error).message || 'No se pudo eliminar la reseña.');
    } finally {
      setEliminandoId(null);
    }
  };

  const enviar = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setEstado({ ...estadoInicial, error: valido ? null : 'Revisa los campos marcados.' });
    if (!valido) return;
    setEstado({ ...estadoInicial, cargando: true });
    try {
      if (resenaEditando) {
        const datosEdicion = ediciones[resenaEditando.id];
        if (!datosEdicion || datosEdicion.editableHasta <= Date.now()) {
          descartarEdicion(resenaEditando.id);
          throw new Error('El tiempo para editar la reseña ha terminado.');
        }
        await editarResena({
          id: resenaEditando.id,
          nombreClienta: nombre.trim(),
          apellidoCliente: apellido.trim(),
          servicioIds,
          opcionIds,
          valoracion,
          comentario: comentario.trim(),
          tokenEdicion: datosEdicion.token,
          reemplazarFotos,
          fotos,
        });
        setEstado({ ...estadoInicial, exito: 'Tu reseña se actualizó correctamente.' });
        cerrarTrasGuardar();
        onPublicada();
        return;
      }

      const creada = await crearResena({
        nombreClienta: nombre.trim(),
        apellidoCliente: apellido.trim(),
        servicioIds,
        opcionIds,
        valoracion,
        comentario: comentario.trim(),
        honeypot,
        fotos,
      });
      if (creada.edicionToken && creada.editableHasta) {
        const vigentes = { ...leerEdiciones(), [creada.id]: {
          token: creada.edicionToken,
          editableHasta: new Date(creada.editableHasta).getTime(),
        } };
        guardarEdiciones(vigentes);
        setEdiciones(vigentes);
      }
      setEstado({ ...estadoInicial, exito: '¡Gracias! Tu reseña ya está publicada.' });
      cerrarTrasGuardar();
      onPublicada();
    } catch (error) {
      const apiError = error as { message?: string; status?: number; campos?: Record<string, string> };
      if (resenaEditando && apiError.status === 403) descartarEdicion(resenaEditando.id);
      setEstado({
        ...estadoInicial,
        error: apiError.message || 'No se pudo guardar la reseña. Inténtalo de nuevo.',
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
      <div className="resenas-cabecera">
        <div className="section-heading">
          <p className="eyebrow">Lo que dice quienes me acompañan</p>
          <h2 id="resenas-titulo">Reseñas</h2>
        </div>
        {!formularioAbierto && (
          <button type="button" className="btn btn-primary" onClick={abrirFormulario}>Agregar reseña</button>
        )}
      </div>

      {errorAdmin && <p className="error-box" role="alert">{errorAdmin}</p>}

      {items.length === 0 ? (
        <p className="empty-state">Todavía no hay reseñas publicadas. ¡Puedes ser la primera!</p>
      ) : (
        <div className="grid-resenas">
          {items.map((resena) => {
            const totalFotos = resena.fotoUrls.length;
            const indice = Math.min(indices[resena.id] ?? 0, Math.max(totalFotos - 1, 0));
            const nombreCompleto = `${resena.nombreClienta} ${resena.apellidoCliente}`.trim();
            const serviciosTexto = (resena.servicios?.length ? resena.servicios : [resena.nombreServicio]).join(' · ');
            const meta = [serviciosTexto, ...(resena.opciones ?? []), formatoFecha(resena.fecha)].filter(Boolean);
            const edicion = ediciones[resena.id];
            const restante = edicion ? edicion.editableHasta - ahora : 0;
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
                  <p className="resena-meta">{meta.join(' · ')}</p>
                  <p>{resena.comentario}</p>
                  {(edicion || esAdmin) && (
                    <div className="resena-acciones">
                      {edicion && restante > 0 && (
                        <button type="button" className="btn btn-outline" onClick={() => abrirEdicion(resena)}>
                          Editar reseña <span className="edicion-contador" aria-live="off">({tiempoRestante(restante)})</span>
                        </button>
                      )}
                      {esAdmin && (
                        <button type="button" className="btn btn-outline btn-peligro" disabled={eliminandoId === resena.id}
                                onClick={() => eliminar(resena)}>
                          {eliminandoId === resena.id ? 'Eliminando…' : 'Eliminar'}
                        </button>
                      )}
                    </div>
                  )}
                </div>
              </article>
            );
          })}
        </div>
      )}

      {estado.exito && (
        <div className="notificacion notificacion-exito" role="status" aria-live="polite">
          <p>{estado.exito}</p>
          <button type="button" className="notificacion-cerrar" aria-label="Cerrar notificación" onClick={() => setEstado((prev) => ({ ...prev, exito: null }))}>×</button>
        </div>
      )}

      {formularioAbierto && (
        <div className="modal-backdrop" role="presentation" onMouseDown={(e) => { if (e.target === e.currentTarget) cerrarFormulario(); }}>
          <section className="modal modal-formulario" role="dialog" aria-modal="true" aria-labelledby="formulario-resena-titulo">
            <button ref={cerrarRef} type="button" className="btn modal-close" onClick={cerrarFormulario} aria-label="Cerrar formulario">×</button>
            <div className="formulario-resena">
              <h3 id="formulario-resena-titulo">{resenaEditando ? 'Edita tu reseña' : 'Déjame tu reseña'}</h3>
              <p>{resenaEditando
                ? 'Puedes actualizar todos los detalles durante unos minutos después de publicarla.'
                : 'Tu foto y tu opinión alegran mi día.'}</p>
              <form onSubmit={enviar} noValidate>
                <div className="campo">
                  <label htmlFor="nombre-clienta">Nombre</label>
                  <input id="nombre-clienta" value={nombre} maxLength={80} onChange={(e) => setNombre(e.target.value)} aria-invalid={Boolean(errores.nombre || estado.campos.nombre)} aria-describedby="error-nombre" />
                  {(errores.nombre || estado.campos.nombre) && <p className="campo-error" id="error-nombre" role="alert">{errores.nombre || estado.campos.nombre}</p>}
                </div>
                <div className="campo">
                  <label htmlFor="apellidos-clienta">Apellidos</label>
                  <input id="apellidos-clienta" value={apellido} maxLength={80} onChange={(e) => setApellido(e.target.value)} aria-invalid={Boolean(errores.apellido || estado.campos.apellido)} aria-describedby="error-apellido" />
                  {(errores.apellido || estado.campos.apellido) && <p className="campo-error" id="error-apellido" role="alert">{errores.apellido || estado.campos.apellido}</p>}
                </div>
                <fieldset className="campo" aria-describedby="error-servicio">
                  <legend>Servicios</legend>
                  <div className="lista-servicios-resena">
                    {servicios.map((servicio) => (
                      <label key={servicio.id} className="servicio-resena-opcion">
                        <input
                          type="checkbox"
                          checked={servicioIds.includes(servicio.id)}
                          onChange={(e) => alternarServicio(servicio.id, e.target.checked)}
                          aria-invalid={Boolean(errores.servicioIds || estado.campos.servicioIds)}
                        />
                        <span>{servicio.nombre}</span>
                      </label>
                    ))}
                  </div>
                  {(errores.servicioIds || estado.campos.servicioIds) && <p className="campo-error" id="error-servicio" role="alert">{errores.servicioIds || estado.campos.servicioIds}</p>}
                </fieldset>
                {seleccionados.filter((servicio) => servicio.opciones.some((opcion) => opcion.activo)).map((servicio) => (
                  <fieldset className="campo grupo-opciones-resena" key={`opciones-${servicio.id}`} aria-describedby="error-opciones">
                    <legend>Opciones de {servicio.nombre}</legend>
                    <div className="lista-opciones-resena">
                      {servicio.opciones.filter((opcion) => opcion.activo).map((opcion) => (
                        <label key={opcion.id} className="opcion-resena">
                          <input
                            type="checkbox"
                            checked={opcionIds.includes(opcion.id)}
                            onChange={(e) => alternarOpcion(opcion.id, e.target.checked)}
                            aria-invalid={Boolean(errores.opcionIds || estado.campos.opcionIds)}
                          />
                          <span>{opcion.nombre}</span>
                        </label>
                      ))}
                    </div>
                  </fieldset>
                ))}
                {(errores.opcionIds || estado.campos.opcionIds) && <p className="campo-error" id="error-opciones" role="alert">{errores.opcionIds || estado.campos.opcionIds}</p>}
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
                  <label htmlFor="fotos">{resenaEditando ? 'Nuevas fotos' : 'Fotos (opcional, hasta 3)'}</label>
                  {resenaEditando?.fotoUrls.length ? (
                    <div className="foto-previews">
                      {resenaEditando.fotoUrls.map((url, indice) => (
                        <img src={url} alt={`Foto actual ${indice + 1}`} className="foto-preview" key={url} />
                      ))}
                    </div>
                  ) : null}
                  {resenaEditando && (
                    <label className="reemplazar-fotos">
                      <input type="checkbox" checked={reemplazarFotos} onChange={(e) => setReemplazarFotos(e.target.checked)} />
                      <span>Reemplazar las fotos actuales</span>
                    </label>
                  )}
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
                {!resenaEditando && (
                  <div className="honeypot" aria-hidden="true">
                    <label htmlFor="honeypot">No llenar</label>
                    <input id="honeypot" type="text" tabIndex={-1} autoComplete="off" value={honeypot} onChange={(e) => setHoneypot(e.target.value)} />
                  </div>
                )}
                {estado.error && <p className="error-box" role="alert">{estado.error}</p>}
                <div className="acciones-formulario">
                  <button type="submit" className="btn btn-primary" disabled={estado.cargando}>
                    {estado.cargando
                      ? (resenaEditando ? 'Guardando…' : 'Publicando…')
                      : (resenaEditando ? 'Guardar cambios' : 'Publicar reseña')}
                  </button>
                  <button type="button" className="btn btn-outline" onClick={cerrarFormulario}>Cancelar</button>
                </div>
              </form>
            </div>
          </section>
        </div>
      )}
    </section>
  );
}
