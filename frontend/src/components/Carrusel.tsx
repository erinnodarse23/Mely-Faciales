import { useEffect, useRef } from 'react';
import type { RefObject } from 'react';
import type { MicroServicio } from '../api/types';

interface Props {
  items: MicroServicio[];
  activoId: string | null;
  onSeleccionar: (id: string) => void;
  contenedorRef: RefObject<HTMLDivElement | null>;
}

export function Carrusel({ items, activoId, onSeleccionar, contenedorRef }: Props) {
  const listaRef = useRef<HTMLDivElement>(null);
  const touchStart = useRef<number | null>(null);
  const indice = Math.max(0, items.findIndex((item) => item.id === activoId));

  useEffect(() => {
    const elemento = listaRef.current?.querySelector<HTMLElement>('[data-activo="true"]');
    elemento?.scrollIntoView({ behavior: 'smooth', block: 'nearest', inline: 'center' });
  }, [activoId]);

  if (items.length === 0) {
    return <p className="empty-state">Todavía no hay procedimientos publicados. ¡Vuelve pronto!</p>;
  }

  const mover = (paso: number) => {
    const nuevo = (indice + paso + items.length) % items.length;
    onSeleccionar(items[nuevo].id);
  };

  return (
    <div className="carrusel" ref={contenedorRef} id="tratamientos" aria-roledescription="carrusel" aria-label="Procedimientos">
      <div className="carrusel-toolbar">
        <button type="button" className="btn btn-round" onClick={() => mover(-1)} aria-label="Procedimiento anterior">‹</button>
        <p className="carrusel-contador" aria-live="polite">{indice + 1} / {items.length}</p>
        <button type="button" className="btn btn-round" onClick={() => mover(1)} aria-label="Procedimiento siguiente">›</button>
      </div>
      <div
        className="carrusel-lista"
        ref={listaRef}
        tabIndex={0}
        aria-label="Lista de procedimientos. Usa las flechas del teclado para navegar."
        onKeyDown={(event) => {
          if (event.key === 'ArrowLeft') { event.preventDefault(); mover(-1); }
          if (event.key === 'ArrowRight') { event.preventDefault(); mover(1); }
        }}
        onTouchStart={(event) => { touchStart.current = event.touches[0].clientX; }}
        onTouchEnd={(event) => {
          if (touchStart.current === null) return;
          const delta = event.changedTouches[0].clientX - touchStart.current;
          touchStart.current = null;
          if (Math.abs(delta) > 40) mover(delta < 0 ? 1 : -1);
        }}
      >
        {items.map((item, index) => (
          <article
            key={item.id}
            className={`tratamiento-card ${item.id === activoId ? 'activo' : ''}`}
            data-activo={item.id === activoId}
            aria-current={item.id === activoId ? 'true' : undefined}
          >
            {item.videoUrl ? (
              <video src={item.videoUrl} controls playsInline preload="metadata" aria-label={`Video de ${item.nombre}`} />
            ) : (
              <div className="tratamiento-placeholder" aria-hidden="true">✦</div>
            )}
            <div className="tratamiento-body">
              <p className="eyebrow">Paso {index + 1}</p>
              <h3>{item.nombre}</h3>
              {item.descripcion && <p>{item.descripcion}</p>}
              <button type="button" className="btn btn-outline btn-small" onClick={() => onSeleccionar(item.id)}>
                Ver este procedimiento
              </button>
            </div>
          </article>
        ))}
      </div>
      <div className="carrusel-puntos" role="tablist" aria-label="Seleccionar procedimiento">
        {items.map((item, index) => (
          <button
            key={item.id}
            type="button"
            role="tab"
            aria-selected={item.id === activoId}
            aria-label={`Ir al procedimiento ${index + 1}: ${item.nombre}`}
            className={`punto ${item.id === activoId ? 'activo' : ''}`}
            onClick={() => onSeleccionar(item.id)}
          />
        ))}
      </div>
    </div>
  );
}
