import { useEffect, useRef } from 'react';
import type { ResultadoCaso } from '../api/types';

interface Props {
  caso: ResultadoCaso | null;
  cargando: boolean;
  error: string | null;
  esAdmin?: boolean;
  onCerrar: () => void;
  onReintentar: () => void;
  onEditar?: (id: string) => void;
  onDesactivar?: (id: string) => void;
}

export function DetalleResultado({
  caso, cargando, error, esAdmin = false, onCerrar, onReintentar, onEditar, onDesactivar,
}: Props) {
  const cerrarRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    if (!caso && !cargando && !error) return;
    cerrarRef.current?.focus();
    const onKey = (event: KeyboardEvent) => { if (event.key === 'Escape') onCerrar(); };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [caso, cargando, error, onCerrar]);

  if (!caso && !cargando && !error) return null;

  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) onCerrar(); }}>
      <section className="modal modal-resultado" role="dialog" aria-modal="true" aria-labelledby="detalle-resultado-titulo">
        <button ref={cerrarRef} type="button" className="btn modal-close" onClick={onCerrar} aria-label="Cerrar detalle">×</button>
        {cargando && <p role="status">Cargando resultado…</p>}
        {error && !cargando && (
          <div className="error-box" role="alert">
            <p>{error}</p>
            <button type="button" className="btn btn-outline btn-small" onClick={onReintentar}>Reintentar</button>
          </div>
        )}
        {caso && !cargando && (
          <>
            <p className="eyebrow">Resultados</p>
            <h2 id="detalle-resultado-titulo">{caso.titulo ?? 'Evolución'}</h2>
            <div className="resultado-bloque">
              <p className="eyebrow">Antes</p>
              <img className="resultado-foto" src={caso.fotoAntesUrl} alt="Foto de antes" />
              <p className="resultado-comentario">{caso.comentarioAntes}</p>
            </div>
            {caso.sesiones.map((sesion, i) => (
              <div className="resultado-bloque resultado-sesion" key={sesion.id}>
                <p className="eyebrow">Sesión {i + 1}</p>
                <img className="resultado-foto" src={sesion.fotoUrl} alt={`Foto de la sesión ${i + 1}`} />
                <p className="resultado-comentario">{sesion.descripcion}</p>
              </div>
            ))}
            {esAdmin && (
              <div className="servicio-accion">
                <button type="button" className="btn btn-outline btn-small" onClick={() => onEditar?.(caso.id)}>Editar</button>
                <button type="button" className="btn btn-outline btn-small btn-peligro" onClick={() => onDesactivar?.(caso.id)}>Desactivar</button>
              </div>
            )}
          </>
        )}
      </section>
    </div>
  );
}
