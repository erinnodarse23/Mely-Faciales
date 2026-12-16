import { useEffect, useRef } from 'react';
import type { ServicioDetalle } from '../api/types';
import { whatsappUrl } from '../config';
import { formatoPrecio } from '../utils/formato';

interface Props {
  servicio: ServicioDetalle | null;
  cargando: boolean;
  error: string | null;
  onCerrar: () => void;
  onReintentar: () => void;
  onTratamiento: (id: string) => void;
}

export function DetalleServicio({ servicio, cargando, error, onCerrar, onReintentar, onTratamiento }: Props) {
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
            <h2 id="detalle-titulo">{servicio.nombre}</h2>
            <p className="precio">{formatoPrecio(servicio.precio)}</p>
            {servicio.descripcion && <p>{servicio.descripcion}</p>}
            <h3>Procedimientos incluidos</h3>
            {servicio.tratamientos.length === 0 ? (
              <p className="empty-state">Este servicio aún no lista procedimientos.</p>
            ) : (
              <ul className="detalle-tratamientos">
                {servicio.tratamientos.map((tratamiento) => (
                  <li key={tratamiento.id}>
                    <button type="button" className="link-button" onClick={() => onTratamiento(tratamiento.id)}>
                      <span aria-hidden="true">✦</span> {tratamiento.nombre}
                      <span className="sr-only">: ir al carrusel y seleccionar este procedimiento</span>
                    </button>
                    {tratamiento.descripcion && <p>{tratamiento.descripcion}</p>}
                  </li>
                ))}
              </ul>
            )}
            <a className="btn btn-primary" href={whatsappUrl(`Hola Mely, me interesa el servicio ${servicio.nombre}.`)} target="_blank" rel="noreferrer">
              Consultar por WhatsApp
            </a>
          </>
        )}
      </section>
    </div>
  );
}
