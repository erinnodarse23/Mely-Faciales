import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import type { ServicioDetalle, ServicioOpcion } from '../api/types';
import type { ServicioOpcionPayload, ServicioPayload } from '../api/client';

type TipoServicio = 'COMUN' | 'CON_OPCIONES';
type MedioServicio = 'FOTOS' | 'VIDEO';

interface OpcionForm {
  id?: string;
  nombre: string;
  descripcion: string;
  incluye: string;
  orden: string;
  activo: boolean;
  medio: MedioServicio;
  fotos: File[];
  video: File | null;
  excesoFotos: boolean;
  reemplazar: boolean;
}

interface Props {
  abierto: boolean;
  modo: 'crear' | 'editar';
  inicial?: ServicioDetalle | null;
  guardando: boolean;
  error: string | null;
  campos: Record<string, string>;
  onCerrar: () => void;
  onGuardar: (payload: ServicioPayload) => Promise<void>;
}

const MAX_FOTOS_OPCION = 3;
const MAX_FOTOS_SERVICIO = 10;

const opcionVacia = (orden: number): OpcionForm => ({
  nombre: '',
  descripcion: '',
  incluye: '',
  orden: String(orden),
  activo: true,
  medio: 'FOTOS',
  fotos: [],
  video: null,
  excesoFotos: false,
  reemplazar: false,
});

function medioDesde(videoUrl: string | null | undefined): MedioServicio {
  return videoUrl ? 'VIDEO' : 'FOTOS';
}

function opcionesDesde(servicio?: ServicioDetalle | null): OpcionForm[] {
  if (!servicio?.opciones?.length) return [opcionVacia(0)];
  return [...servicio.opciones]
    .sort((a, b) => a.orden - b.orden)
    .map((o: ServicioOpcion, i) => ({
      id: o.id,
      nombre: o.nombre,
      descripcion: o.descripcion ?? '',
      incluye: o.incluye ?? '',
      orden: String(o.orden ?? i),
      activo: o.activo,
      medio: medioDesde(o.videoUrl),
      fotos: [],
      video: null,
      excesoFotos: false,
      reemplazar: false,
    }));
}

export function ServicioFormModal({ abierto, modo, inicial, guardando, error, campos, onCerrar, onGuardar }: Props) {
  const [tipo, setTipo] = useState<TipoServicio>('COMUN');
  const [medio, setMedio] = useState<MedioServicio>('FOTOS');
  const [nombre, setNombre] = useState('');
  const [descripcion, setDescripcion] = useState('');
  const [incluye, setIncluye] = useState('');
  const [precio, setPrecio] = useState('');
  const [opciones, setOpciones] = useState<OpcionForm[]>([opcionVacia(0)]);
  const [video, setVideo] = useState<File | null>(null);
  const [fotos, setFotos] = useState<File[]>([]);
  const [excesoFotos, setExcesoFotos] = useState(false);
  const [reemplazarFotos, setReemplazarFotos] = useState(false);
  const [localError, setLocalError] = useState<string | null>(null);

  useEffect(() => {
    if (!abierto) return;
    setTipo(inicial?.opciones?.length ? 'CON_OPCIONES' : 'COMUN');
    setMedio(inicial?.videoUrl ? 'VIDEO' : 'FOTOS');
    setNombre(inicial?.nombre ?? '');
    setDescripcion(inicial?.descripcion ?? '');
    setIncluye(inicial?.incluye ?? '');
    setPrecio(inicial?.precio == null ? '' : String(inicial.precio));
    setOpciones(opcionesDesde(inicial));
    setVideo(null);
    setFotos([]);
    setExcesoFotos(false);
    setReemplazarFotos(false);
    setLocalError(null);
  }, [abierto, inicial]);

  if (!abierto) return null;

  const cambiarTipo = (nuevo: TipoServicio) => {
    if (nuevo === tipo) return;
    if (modo === 'editar' && !window.confirm(
      '¿Cambiar el tipo de servicio? Las opciones existentes se conservarán desactivadas.',
    )) {
      return;
    }
    if (nuevo === 'COMUN') {
      setOpciones((prev) => prev.filter((o) => o.id).map((o) => ({ ...o, activo: false })));
    } else {
      setOpciones((prev) => (
        prev.some((o) => o.activo && o.nombre.trim())
          ? prev
          : [...prev, opcionVacia(prev.length)]
      ));
    }
    setTipo(nuevo);
    setLocalError(null);
  };

  const cambiarMedio = (nuevo: MedioServicio) => {
    if (nuevo === medio) return;
    const medioGuardado = inicial?.videoUrl
      ? 'VIDEO'
      : (inicial?.fotoUrls?.length || inicial?.imagenUrl ? 'FOTOS' : null);
    if (modo === 'editar' && medioGuardado && !window.confirm(
      '¿Cambiar el medio del servicio? Se conservarán las publicaciones anteriores.',
    )) {
      return;
    }
    setVideo(null);
    setFotos([]);
    setExcesoFotos(false);
    setMedio(nuevo);
    setLocalError(null);
  };

  const setOpcion = (i: number, cambio: Partial<OpcionForm>) => {
    setOpciones((prev) => prev.map((o, idx) => (idx === i ? { ...o, ...cambio } : o)));
  };

  const quitarOpcion = (i: number) => {
    setOpciones((prev) => {
      const opcion = prev[i];
      if (!opcion?.id) return prev.filter((_, idx) => idx !== i);
      return prev.map((o, idx) => (idx === i ? { ...o, activo: false } : o));
    });
  };

  const cambiarMedioOpcion = (i: number, nuevo: MedioServicio) => {
    const opcion = opciones[i];
    if (!opcion || nuevo === opcion.medio) return;
    const tieneMedia = Boolean(inicial?.opciones?.find((o) => o.id === opcion.id)?.videoUrl
      || inicial?.opciones?.find((o) => o.id === opcion.id)?.fotoUrls?.length);
    if (modo === 'editar' && tieneMedia && !window.confirm(
      '¿Cambiar el medio de la opción? Se reemplazará el medio actual al guardar.',
    )) {
      return;
    }
    setOpcion(i, { medio: nuevo, fotos: [], video: null, excesoFotos: false, reemplazar: true });
    setLocalError(null);
  };

  const onFotosOpcion = (i: number, lista: FileList | null) => {
    const seleccionadas = Array.from(lista ?? []);
    setOpcion(i, {
      fotos: seleccionadas.slice(0, MAX_FOTOS_OPCION),
      excesoFotos: seleccionadas.length > MAX_FOTOS_OPCION,
      reemplazar: seleccionadas.length > 0,
    });
    setLocalError(seleccionadas.length > MAX_FOTOS_OPCION ? 'Máximo 3 fotos por opción.' : null);
  };

  const onVideoOpcion = (i: number, archivo: File | null) => {
    setOpcion(i, { video: archivo, reemplazar: Boolean(archivo) });
    setLocalError(null);
  };

  const validarMedia = (proximoVideo: File | null, proximasFotos: File[]): string | null => {
    if (proximoVideo && proximasFotos.length > 0) return 'El servicio puede tener video o fotos, no ambos.';
    if (proximasFotos.length > MAX_FOTOS_SERVICIO) return 'Máximo 10 fotos por servicio.';
    return null;
  };

  const onFotos = (lista: FileList | null) => {
    const seleccionadas = Array.from(lista ?? []);
    setFotos(seleccionadas.slice(0, MAX_FOTOS_SERVICIO));
    setExcesoFotos(seleccionadas.length > MAX_FOTOS_SERVICIO);
    if (seleccionadas.length > 0) setVideo(null);
    setLocalError(validarMedia(video && seleccionadas.length > 0 ? null : video, seleccionadas));
  };

  const onVideo = (archivo: File | null) => {
    setVideo(archivo);
    if (archivo) {
      setFotos([]);
      setExcesoFotos(false);
    }
    setLocalError(validarMedia(archivo, archivo ? [] : fotos));
  };

  const enviar = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const errorMedia = excesoFotos
      ? 'Máximo 10 fotos por servicio.'
      : validarMedia(video, fotos);
    if (errorMedia) {
      setLocalError(errorMedia);
      return;
    }
    const precioValor = precio.trim() === '' ? null : Number(precio);
    if (precioValor !== null && (!Number.isFinite(precioValor) || precioValor < 0)) {
      setLocalError('El precio debe ser un número mayor o igual a 0.');
      return;
    }
    const opcionesLimpias = opciones
      .filter((o) => o.nombre.trim() !== '' || o.descripcion.trim() !== '' || o.incluye.trim() !== '')
      .map((o, i): Omit<OpcionForm, 'orden' | 'nombre'> & { orden: number; nombre: string } => ({
        ...o,
        nombre: o.nombre.trim(),
        orden: o.orden.trim() === '' ? i : Number(o.orden),
      }));
    if (opcionesLimpias.some((o) => !o.nombre)) {
      setLocalError('Cada opción debe tener nombre.');
      return;
    }
    if (tipo === 'CON_OPCIONES' && !opcionesLimpias.some((o) => o.activo && o.nombre)) {
      setLocalError('Debe haber al menos una opción activa.');
      return;
    }
    if (opcionesLimpias.some((o) => o.excesoFotos)) {
      setLocalError('Máximo 3 fotos por opción.');
      return;
    }
    setLocalError(null);
    const opcionesPayload: ServicioOpcionPayload[] = tipo === 'COMUN' ? [] : opcionesLimpias.map((o) => ({
      ...(o.id ? { id: o.id } : {}),
      nombre: o.nombre,
      descripcion: o.descripcion.trim() || null,
      incluye: o.incluye.trim() || null,
      orden: o.orden,
      activo: o.activo,
      fotos: o.medio === 'FOTOS' && o.activo && (modo === 'crear' || o.reemplazar) ? o.fotos : [],
      video: o.medio === 'VIDEO' && o.activo && (modo === 'crear' || o.reemplazar) ? o.video : null,
      reemplazar: modo === 'editar' ? o.reemplazar : false,
    }));
    await onGuardar({
      nombre: nombre.trim(),
      descripcion: descripcion.trim() || null,
      incluye: tipo === 'COMUN' ? incluye.trim() || null : null,
      precio: precioValor,
      orden: inicial?.orden ?? 0,
      activo: true,
      opciones: opcionesPayload,
      video: tipo === 'COMUN' ? video : null,
      fotos: tipo === 'COMUN' && modo === 'editar' && !reemplazarFotos ? [] : (tipo === 'COMUN' ? fotos : []),
      reemplazarFotos: modo === 'editar' ? reemplazarFotos : (tipo === 'COMUN' && fotos.length > 0),
    });
  };

  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={(e) => { if (e.target === e.currentTarget) onCerrar(); }}>
      <section className="modal modal-formulario" role="dialog" aria-modal="true" aria-labelledby="servicio-form-titulo">
        <button type="button" className="btn modal-close" onClick={onCerrar} aria-label="Cerrar formulario">×</button>
        <div className="formulario-resena">
          <h3 id="servicio-form-titulo">{modo === 'crear' ? 'Agregar servicio' : 'Editar servicio'}</h3>
          <form onSubmit={(e) => void enviar(e)} noValidate>
            <fieldset className="campo">
              <legend>Tipo de servicio</legend>
              <label className="opcion-tipo">
                <input type="radio" name="tipo-servicio" checked={tipo === 'COMUN'}
                       onChange={() => cambiarTipo('COMUN')} />
                Servicio común
              </label>
              <label className="opcion-tipo">
                <input type="radio" name="tipo-servicio" checked={tipo === 'CON_OPCIONES'}
                       onChange={() => cambiarTipo('CON_OPCIONES')} />
                Servicio con opciones
              </label>
            </fieldset>
            <div className="campo">
              <label htmlFor="servicio-nombre">Nombre</label>
              <input id="servicio-nombre" value={nombre} maxLength={120} onChange={(e) => setNombre(e.target.value)} required />
              {campos.nombre && <p className="campo-error" role="alert">{campos.nombre}</p>}
            </div>
            <div className="campo">
              <label htmlFor="servicio-descripcion">Descripción</label>
              <textarea id="servicio-descripcion" rows={3} value={descripcion} onChange={(e) => setDescripcion(e.target.value)} />
            </div>
            {tipo === 'COMUN' && (
              <div className="campo">
                <label htmlFor="servicio-incluye">Incluye del servicio</label>
                <textarea id="servicio-incluye" rows={3} value={incluye} onChange={(e) => setIncluye(e.target.value)} />
              </div>
            )}
            <div className="campo-grid">
              <div className="campo">
                <label htmlFor="servicio-precio">Precio</label>
                <input id="servicio-precio" type="number" min="0" step="0.01" value={precio} onChange={(e) => setPrecio(e.target.value)} />
              </div>
            </div>

            {tipo === 'CON_OPCIONES' && (
              <fieldset className="campo">
                <legend>Opciones</legend>
                {opciones.map((opcion, i) => (
                  <div className="opcion-admin" key={opcion.id ?? `nueva-${i}`}>
                    <div className="campo">
                      <label htmlFor={`opcion-nombre-${i}`}>Nombre de opción {i + 1}</label>
                      <input id={`opcion-nombre-${i}`} value={opcion.nombre} maxLength={120}
                             onChange={(e) => setOpcion(i, { nombre: e.target.value })} />
                    </div>
                    <div className="campo">
                      <label htmlFor={`opcion-descripcion-${i}`}>Descripción</label>
                      <input id={`opcion-descripcion-${i}`} value={opcion.descripcion}
                             onChange={(e) => setOpcion(i, { descripcion: e.target.value })} />
                    </div>
                    <div className="campo">
                      <label htmlFor={`opcion-incluye-${i}`}>Incluye de opción {i + 1}</label>
                      <textarea id={`opcion-incluye-${i}`} rows={2} value={opcion.incluye}
                                onChange={(e) => setOpcion(i, { incluye: e.target.value })} />
                    </div>
                    <fieldset className="campo">
                      <legend>Medio de la opción {i + 1}</legend>
                      <label className="opcion-tipo">
                        <input type="radio" name={`medio-opcion-${i}`} checked={opcion.medio === 'FOTOS'}
                               onChange={() => cambiarMedioOpcion(i, 'FOTOS')} />
                        Fotos
                      </label>
                      <label className="opcion-tipo">
                        <input type="radio" name={`medio-opcion-${i}`} checked={opcion.medio === 'VIDEO'}
                               onChange={() => cambiarMedioOpcion(i, 'VIDEO')} />
                        Video
                      </label>
                    </fieldset>
                    {opcion.medio === 'FOTOS' && (
                      <div className="campo">
                        <label htmlFor={`opcion-fotos-${i}`}>Fotos (opcional, hasta 3)</label>
                        {modo === 'editar' && (
                          <label className="reemplazar-fotos">
                            <input type="checkbox" checked={opcion.reemplazar}
                                   onChange={(e) => setOpcion(i, { reemplazar: e.target.checked })} />
                            <span>Reemplazar medio de esta opción</span>
                          </label>
                        )}
                        <input id={`opcion-fotos-${i}`} type="file" multiple accept="image/*"
                               onChange={(e) => onFotosOpcion(i, e.target.files)} />
                        {opcion.fotos.length > 0 && <p className="contador">{opcion.fotos.length}/3 fotos seleccionadas</p>}
                      </div>
                    )}
                    {opcion.medio === 'VIDEO' && (
                      <div className="campo">
                        <label htmlFor={`opcion-video-${i}`}>Video (opcional, hasta 20 MB)</label>
                        {modo === 'editar' && (
                          <label className="reemplazar-fotos">
                            <input type="checkbox" checked={opcion.reemplazar}
                                   onChange={(e) => setOpcion(i, { reemplazar: e.target.checked })} />
                            <span>Reemplazar medio de esta opción</span>
                          </label>
                        )}
                        <input id={`opcion-video-${i}`} type="file" accept="video/*"
                               onChange={(e) => onVideoOpcion(i, e.target.files?.[0] ?? null)} />
                      </div>
                    )}
                    <label className="reemplazar-fotos">
                      <input type="checkbox" checked={opcion.activo} onChange={(e) => setOpcion(i, { activo: e.target.checked })} />
                      <span>Activa</span>
                    </label>
                    {!opcion.activo && <p className="contador">Desactivada</p>}
                    <button type="button" className="btn btn-outline btn-small" onClick={() => quitarOpcion(i)}>
                      Quitar opción
                    </button>
                  </div>
                ))}
                <button type="button" className="btn btn-outline btn-small"
                        onClick={() => setOpciones((prev) => [...prev, opcionVacia(prev.length)])}>
                  Agregar opción
                </button>
              </fieldset>
            )}

            {tipo === 'COMUN' && (
              <>
                <fieldset className="campo">
                  <legend>Medio del servicio</legend>
                  <label className="opcion-tipo">
                    <input type="radio" name="medio-servicio" checked={medio === 'FOTOS'}
                           onChange={() => cambiarMedio('FOTOS')} />
                    Fotos
                  </label>
                  <label className="opcion-tipo">
                    <input type="radio" name="medio-servicio" checked={medio === 'VIDEO'}
                           onChange={() => cambiarMedio('VIDEO')} />
                    Video
                  </label>
                </fieldset>
                {medio === 'FOTOS' && (
                  <div className="campo">
                    <label htmlFor="servicio-fotos">Fotos (opcional, hasta 10)</label>
                    {modo === 'editar' && (
                      <label className="reemplazar-fotos">
                        <input type="checkbox" checked={reemplazarFotos} onChange={(e) => setReemplazarFotos(e.target.checked)} />
                        <span>Reemplazar fotos actuales al guardar</span>
                      </label>
                    )}
                    <input id="servicio-fotos" type="file" multiple accept="image/*" onChange={(e) => onFotos(e.target.files)} />
                    {fotos.length > 0 && <p className="contador">{fotos.length}/10 fotos seleccionadas</p>}
                  </div>
                )}
                {medio === 'VIDEO' && (
                  <div className="campo">
                    <label htmlFor="servicio-video">Video (opcional)</label>
                    <input id="servicio-video" type="file" accept="video/*" onChange={(e) => onVideo(e.target.files?.[0] ?? null)} />
                  </div>
                )}
              </>
            )}

            {(localError || error) && <p className="error-box" role="alert">{localError || error}</p>}
            <div className="acciones-formulario">
              <button type="submit" className="btn btn-primary" disabled={guardando}>
                {guardando ? 'Guardando…' : (modo === 'crear' ? 'Crear servicio' : 'Guardar cambios')}
              </button>
              <button type="button" className="btn btn-outline" onClick={onCerrar}>Cancelar</button>
            </div>
          </form>
        </div>
      </section>
    </div>
  );
}
