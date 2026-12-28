import { useEffect, useRef, useState } from 'react';
import type { FormEvent } from 'react';
import type { ResultadoCaso } from '../api/types';
import type { ResultadoPayload } from '../api/client';

const MAX_SESIONES = 10;

interface SesionForm {
  id?: string;
  fotoUrl?: string;
  descripcion: string;
  archivo: File | null;
  reemplazar: boolean;
}

interface Props {
  abierto: boolean;
  modo: 'crear' | 'editar';
  inicial?: ResultadoCaso | null;
  guardando: boolean;
  error: string | null;
  campos: Record<string, string>;
  onCerrar: () => void;
  onGuardar: (payload: ResultadoPayload) => Promise<void>;
}

const sesionNueva = (): SesionForm => ({
  descripcion: '',
  archivo: null,
  reemplazar: true,
});

function sesionesDesde(caso?: ResultadoCaso | null): SesionForm[] {
  if (!caso?.sesiones?.length) return [];
  return [...caso.sesiones]
    .sort((a, b) => a.orden - b.orden)
    .map((s) => ({
      id: s.id,
      fotoUrl: s.fotoUrl,
      descripcion: s.descripcion,
      archivo: null,
      reemplazar: false,
    }));
}

export function ResultadoFormModal({
  abierto, modo, inicial, guardando, error, campos, onCerrar, onGuardar,
}: Props) {
  const [titulo, setTitulo] = useState('');
  const [comentarioAntes, setComentarioAntes] = useState('');
  const [fotoAntesArchivo, setFotoAntesArchivo] = useState<File | null>(null);
  const [previewAntes, setPreviewAntes] = useState<string | null>(null);
  const [reemplazarFotoAntes, setReemplazarFotoAntes] = useState(false);
  const [sesiones, setSesiones] = useState<SesionForm[]>([]);
  const [localError, setLocalError] = useState<string | null>(null);
  const cerrarRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    if (!abierto) return;
    setTitulo(inicial?.titulo ?? '');
    setComentarioAntes(inicial?.comentarioAntes ?? '');
    setFotoAntesArchivo(null);
    setReemplazarFotoAntes(false);
    setSesiones(sesionesDesde(inicial));
    setLocalError(null);
    cerrarRef.current?.focus();
  }, [abierto, inicial]);

  useEffect(() => {
    if (!abierto || !fotoAntesArchivo) {
      setPreviewAntes(null);
      return;
    }
    const url = URL.createObjectURL(fotoAntesArchivo);
    setPreviewAntes(url);
    return () => URL.revokeObjectURL(url);
  }, [abierto, fotoAntesArchivo]);

  useEffect(() => {
    if (!abierto) return;
    const onKey = (event: KeyboardEvent) => { if (event.key === 'Escape' && !guardando) onCerrar(); };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [abierto, guardando, onCerrar]);

  if (!abierto) return null;

  const setSesion = (i: number, cambio: Partial<SesionForm>) => {
    setSesiones((prev) => prev.map((s, idx) => (idx === i ? { ...s, ...cambio } : s)));
    setLocalError(null);
  };

  const moverSesion = (i: number, delta: number) => {
    setSesiones((prev) => {
      const destino = i + delta;
      if (destino < 0 || destino >= prev.length) return prev;
      const copia = [...prev];
      [copia[i], copia[destino]] = [copia[destino], copia[i]];
      return copia;
    });
  };

  const enviar = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    if (!comentarioAntes.trim()) {
      setLocalError('El comentario de antes es obligatorio.');
      return;
    }
    if ((modo === 'crear' || reemplazarFotoAntes) && !fotoAntesArchivo) {
      setLocalError('La foto de antes es obligatoria.');
      return;
    }
    if (sesiones.length > MAX_SESIONES) {
      setLocalError('Máximo 10 sesiones por caso.');
      return;
    }
    for (let i = 0; i < sesiones.length; i++) {
      const sesion = sesiones[i];
      if (!sesion.descripcion.trim()) {
        setLocalError(`La descripción de la sesión ${i + 1} es obligatoria.`);
        return;
      }
      if ((!sesion.id || sesion.reemplazar) && !sesion.archivo) {
        setLocalError(`La foto de la sesión ${i + 1} es obligatoria.`);
        return;
      }
    }
    setLocalError(null);
    await onGuardar({
      titulo: titulo.trim() || null,
      comentarioAntes: comentarioAntes.trim(),
      orden: inicial?.orden ?? 0,
      activo: inicial?.activo ?? true,
      sesiones: sesiones.map((s) => ({
        id: s.id ?? null,
        descripcion: s.descripcion.trim(),
        nuevaFoto: !s.id || s.reemplazar,
      })),
      fotoAntes: fotoAntesArchivo,
      fotosSesiones: sesiones
        .filter((s) => !s.id || s.reemplazar)
        .map((s) => s.archivo as File),
    });
  };

  const fotoAntesActual = previewAntes || (modo === 'editar' && !reemplazarFotoAntes ? inicial?.fotoAntesUrl : null);

  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={(e) => { if (e.target === e.currentTarget && !guardando) onCerrar(); }}>
      <section className="modal modal-formulario" role="dialog" aria-modal="true" aria-labelledby="resultado-form-titulo">
        <button ref={cerrarRef} type="button" className="btn modal-close" onClick={onCerrar} disabled={guardando} aria-label="Cerrar formulario">×</button>
        <div className="formulario-resena">
          <h3 id="resultado-form-titulo">{modo === 'crear' ? 'Agregar caso de resultados' : 'Editar caso de resultados'}</h3>
          <form onSubmit={(e) => void enviar(e)} noValidate>
            <div className="campo">
              <label htmlFor="resultado-titulo">Título (opcional)</label>
              <input id="resultado-titulo" value={titulo} maxLength={120}
                     onChange={(e) => setTitulo(e.target.value)}
                     placeholder="Ej.: Acné activo" />
              {campos.titulo && <p className="campo-error" role="alert">{campos.titulo}</p>}
            </div>
            <div className="campo">
              <label htmlFor="resultado-comentario-antes">Comentario de antes</label>
              <textarea id="resultado-comentario-antes" rows={3} value={comentarioAntes}
                        onChange={(e) => { setComentarioAntes(e.target.value); setLocalError(null); }}
                        aria-invalid={Boolean(localError?.includes('comentario'))} required />
              {campos.comentarioAntes && <p className="campo-error" role="alert">{campos.comentarioAntes}</p>}
            </div>
            <div className="campo">
              <label htmlFor="resultado-foto-antes">Foto de antes</label>
              {modo === 'editar' && (
                <label className="reemplazar-fotos">
                  <input type="checkbox" checked={reemplazarFotoAntes}
                         onChange={(e) => {
                           setReemplazarFotoAntes(e.target.checked);
                           if (!e.target.checked) setFotoAntesArchivo(null);
                         }} />
                  <span>Reemplazar foto de antes</span>
                </label>
              )}
              <input id="resultado-foto-antes" type="file" accept="image/*"
                     onChange={(e) => setFotoAntesArchivo(e.target.files?.[0] ?? null)} />
              {fotoAntesActual && <img className="resultado-preview" src={fotoAntesActual} alt="Vista previa de antes" />}
              {campos.fotoAntes && <p className="campo-error" role="alert">{campos.fotoAntes}</p>}
            </div>

            <fieldset className="campo">
              <legend>Sesiones ({sesiones.length}/{MAX_SESIONES})</legend>
              {sesiones.map((sesion, i) => (
                <div className="opcion-admin" key={sesion.id ?? `nueva-${i}`}>
                  <p className="eyebrow">Sesión {i + 1}</p>
                  <div className="campo">
                    <label htmlFor={`resultado-sesion-descripcion-${i}`}>Explicación de la sesión {i + 1}</label>
                    <textarea id={`resultado-sesion-descripcion-${i}`} rows={2} value={sesion.descripcion}
                              onChange={(e) => setSesion(i, { descripcion: e.target.value })} required />
                  </div>
                  {sesion.id && (
                    <label className="reemplazar-fotos">
                      <input type="checkbox" checked={sesion.reemplazar}
                             onChange={(e) => setSesion(i, {
                               reemplazar: e.target.checked,
                               archivo: e.target.checked ? sesion.archivo : null,
                             })} />
                      <span>Reemplazar foto de la sesión {i + 1}</span>
                    </label>
                  )}
                  <div className="campo">
                    <label htmlFor={`resultado-sesion-foto-${i}`}>
                      {sesion.id && !sesion.reemplazar ? 'Foto conservada' : `Foto de la sesión ${i + 1}`}
                    </label>
                    {sesion.id && !sesion.reemplazar && sesion.fotoUrl && (
                      <img className="resultado-preview" src={sesion.fotoUrl} alt={`Foto conservada de la sesión ${i + 1}`} />
                    )}
                    {(!sesion.id || sesion.reemplazar) && (
                      <input id={`resultado-sesion-foto-${i}`} type="file" accept="image/*"
                             onChange={(e) => setSesion(i, { archivo: e.target.files?.[0] ?? null })} />
                    )}
                  </div>
                  <div className="resultado-controles-sesion">
                    <button type="button" className="btn btn-outline btn-small" disabled={i === 0}
                            onClick={() => moverSesion(i, -1)} aria-label={`Subir sesión ${i + 1}`}>Subir</button>
                    <button type="button" className="btn btn-outline btn-small" disabled={i === sesiones.length - 1}
                            onClick={() => moverSesion(i, 1)} aria-label={`Bajar sesión ${i + 1}`}>Bajar</button>
                    <button type="button" className="btn btn-outline btn-small btn-peligro"
                            onClick={() => setSesiones((prev) => prev.filter((_, idx) => idx !== i))}>
                      Quitar sesión
                    </button>
                  </div>
                </div>
              ))}
              <button type="button" className="btn btn-outline btn-small"
                      disabled={sesiones.length >= MAX_SESIONES}
                      onClick={() => setSesiones((prev) => [...prev, sesionNueva()])}>
                Agregar sesión
              </button>
              {sesiones.length >= MAX_SESIONES && <p className="contador">Máximo 10 sesiones por caso.</p>}
            </fieldset>

            {(localError || error) && <p className="error-box" role="alert">{localError || error}</p>}
            <div className="acciones-formulario">
              <button type="submit" className="btn btn-primary" disabled={guardando}>
                {guardando ? 'Guardando…' : (modo === 'crear' ? 'Crear caso' : 'Guardar cambios')}
              </button>
              <button type="button" className="btn btn-outline" onClick={onCerrar} disabled={guardando}>Cancelar</button>
            </div>
          </form>
        </div>
      </section>
    </div>
  );
}
