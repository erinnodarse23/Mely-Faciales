import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import type { ServicioDetalle, ServicioOpcion } from '../api/types';
import type { ServicioPayload } from '../api/client';

type TipoServicio = 'COMUN' | 'CON_OPCIONES';

interface OpcionForm {
  id?: string;
  nombre: string;
  descripcion: string;
  incluye: string;
  orden: string;
  activo: boolean;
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

const opcionVacia = (orden: number): OpcionForm => ({
  nombre: '',
  descripcion: '',
  incluye: '',
  orden: String(orden),
  activo: true,
});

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
    }));
}

export function ServicioFormModal({ abierto, modo, inicial, guardando, error, campos, onCerrar, onGuardar }: Props) {
  const [tipo, setTipo] = useState<TipoServicio>('COMUN');
  const [nombre, setNombre] = useState('');
  const [descripcion, setDescripcion] = useState('');
  const [incluye, setIncluye] = useState('');
  const [precio, setPrecio] = useState('');
  const [orden, setOrden] = useState('0');
  const [activo, setActivo] = useState(true);
  const [opciones, setOpciones] = useState<OpcionForm[]>([opcionVacia(0)]);
  const [imagen, setImagen] = useState<File | null>(null);
  const [video, setVideo] = useState<File | null>(null);
  const [fotos, setFotos] = useState<File[]>([]);
  const [reemplazarFotos, setReemplazarFotos] = useState(false);
  const [localError, setLocalError] = useState<string | null>(null);

  useEffect(() => {
    if (!abierto) return;
    setTipo(inicial?.opciones?.length ? 'CON_OPCIONES' : 'COMUN');
    setNombre(inicial?.nombre ?? '');
    setDescripcion(inicial?.descripcion ?? '');
    setIncluye(inicial?.incluye ?? '');
    setPrecio(inicial?.precio == null ? '' : String(inicial.precio));
    setOrden(String(inicial?.orden ?? 0));
    setActivo(inicial?.activo ?? true);
    setOpciones(opcionesDesde(inicial));
    setImagen(null);
    setVideo(null);
    setFotos([]);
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

  const validarMedia = (proximoVideo: File | null, proximasFotos: File[]): string | null => {
    if (proximoVideo && proximasFotos.length > 0) return 'El servicio puede tener video o fotos, no ambos.';
    if (proximasFotos.length > 3) return 'Máximo 3 fotos por servicio.';
    return null;
  };

  const onFotos = (lista: FileList | null) => {
    const proximas = Array.from(lista ?? []).slice(0, 3);
    setFotos(proximas);
    if (proximas.length > 0) setVideo(null);
    setLocalError(validarMedia(video && proximas.length > 0 ? null : video, proximas));
  };

  const onVideo = (archivo: File | null) => {
    setVideo(archivo);
    if (archivo) setFotos([]);
    setLocalError(validarMedia(archivo, archivo ? [] : fotos));
  };

  const enviar = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const errorMedia = validarMedia(video, fotos);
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
      .map((o, i) => ({
        ...(o.id ? { id: o.id } : {}),
        nombre: o.nombre.trim(),
        descripcion: o.descripcion.trim() || null,
        incluye: o.incluye.trim() || null,
        orden: o.orden.trim() === '' ? i : Number(o.orden),
        activo: o.activo,
      }));
    if (opcionesLimpias.some((o) => !o.nombre)) {
      setLocalError('Cada opción debe tener nombre.');
      return;
    }
    if (tipo === 'CON_OPCIONES' && !opcionesLimpias.some((o) => o.activo && o.nombre)) {
      setLocalError('Debe haber al menos una opción activa.');
      return;
    }
    setLocalError(null);
    await onGuardar({
      nombre: nombre.trim(),
      descripcion: descripcion.trim() || null,
      incluye: tipo === 'COMUN' ? incluye.trim() || null : null,
      precio: precioValor,
      orden: Number(orden || 0),
      activo,
      opciones: tipo === 'COMUN' ? [] : opcionesLimpias,
      imagen,
      video,
      fotos: modo === 'editar' && !reemplazarFotos ? [] : fotos,
      reemplazarFotos: modo === 'editar' ? reemplazarFotos : fotos.length > 0,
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
              <div className="campo">
                <label htmlFor="servicio-orden">Orden</label>
                <input id="servicio-orden" type="number" min="0" max="9999" value={orden} onChange={(e) => setOrden(e.target.value)} />
              </div>
            </div>
            <label className="reemplazar-fotos">
              <input type="checkbox" checked={activo} onChange={(e) => setActivo(e.target.checked)} />
              <span>Servicio activo</span>
            </label>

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
                    <div className="campo-grid">
                      <div className="campo">
                        <label htmlFor={`opcion-orden-${i}`}>Orden</label>
                        <input id={`opcion-orden-${i}`} type="number" min="0" max="9999" value={opcion.orden}
                               onChange={(e) => setOpcion(i, { orden: e.target.value })} />
                      </div>
                      <label className="reemplazar-fotos">
                        <input type="checkbox" checked={opcion.activo} onChange={(e) => setOpcion(i, { activo: e.target.checked })} />
                        <span>Activa</span>
                      </label>
                    </div>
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

            <div className="campo">
              <label htmlFor="servicio-video">Video (opcional)</label>
              <input id="servicio-video" type="file" accept="video/*" onChange={(e) => onVideo(e.target.files?.[0] ?? null)} />
            </div>
            <div className="campo">
              <label htmlFor="servicio-fotos">Fotos (opcional, hasta 3)</label>
              {modo === 'editar' && (
                <label className="reemplazar-fotos">
                  <input type="checkbox" checked={reemplazarFotos} onChange={(e) => setReemplazarFotos(e.target.checked)} />
                  <span>Reemplazar fotos actuales al guardar</span>
                </label>
              )}
              <input id="servicio-fotos" type="file" multiple accept="image/*" onChange={(e) => onFotos(e.target.files)} />
              {fotos.length > 0 && <p className="contador">{fotos.length}/3 fotos seleccionadas</p>}
            </div>
            <div className="campo">
              <label htmlFor="servicio-imagen">Imagen portada (opcional, compatibilidad)</label>
              <input id="servicio-imagen" type="file" accept="image/*" onChange={(e) => setImagen(e.target.files?.[0] ?? null)} />
            </div>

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
