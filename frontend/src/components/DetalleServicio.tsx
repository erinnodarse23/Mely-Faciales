import { useEffect, useRef } from 'react';
import type { ServicioDetalle } from '../api/types';
import { whatsappUrl } from '../config';
import { iconoServicio } from '../utils/iconoServicio';
import { ContenidoServicio } from './ContenidoServicio';

interface Props {
  servicio: ServicioDetalle | null;
  cargando: boolean;
  error: string | null;
  onCerrar: () => void;
  onReintentar: () => void;
}

export function DetalleServicio({ servicio, cargando, error, onCerrar, onReintentar }: Props) {
  const cerrarRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    if (!servicio && !cargando && !error) return;
    cerrarRef.current?.focus();
    const onKey = (event: KeyboardEvent) => { if (event.key === 'Escape') onCerrar(); };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [servicio, cargando, error, onCerrar]);

  if (!servicio && !cargando && !error) return null;

  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) onCerrar(); }}>
      <section className="modal" role="dialog" aria-modal="true" aria-labelledby="detalle-titulo">
        <button ref={cerrarRef} type="button" className="btn modal-close" onClick={onCerrar} aria-label="Cerrar detalle">×</button>
        {cargando && <p role="status">Cargando detalle…</p>}
        {error && !cargando && (
          <div className="error-box" role="alert">
            <p>{error}</p>
            <button type="button" className="btn btn-outline btn-small" onClick={onReintentar}>Reintentar</button>
          </div>
        )}
        {servicio && !cargando && (
          <>
            <p className="eyebrow">Servicio</p>
            <h2 id="detalle-titulo">
              <span className="servicio-icono" aria-hidden="true">{iconoServicio(servicio.nombre)}</span>
              {servicio.nombre}
            </h2>
            <ContenidoServicio servicio={servicio} idBase={`detalle-${servicio.id}`} />
            <a className="btn btn-primary" href={whatsappUrl(servicio.nombre)} target="_blank" rel="noreferrer">
              Consultar por WhatsApp
            </a>
          </>
        )}
      </section>
    </div>
  );
}
