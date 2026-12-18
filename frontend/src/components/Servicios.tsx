import type { ServicioResumen } from '../api/types';
import { ContenidoServicio } from './ContenidoServicio';

interface Props {
  items: ServicioResumen[];
  onAbrir: (id: string) => void;
}

export function Servicios({ items, onAbrir }: Props) {
  const servicios = [...items].sort((a, b) => a.orden - b.orden);

  return (
    <section className="section" id="servicios" aria-labelledby="servicios-titulo">
      <div className="servicios-hero">
        <div className="servicios-hero-copy">
          <p className="eyebrow">Lo que puedo hacer por ti</p>
          <h2 id="servicios-titulo">Servicios</h2>
          <p className="servicios-hero-lead">Conoce cada servicio, su video y lo que incluye.</p>
        </div>
        <div className="servicios-hero-media">
          <img className="servicios-hero-image" src="/local.jpg" alt="Espacio de Mely Faciales" loading="lazy" />
        </div>
      </div>
      {servicios.length === 0 ? (
        <p className="empty-state">Los servicios aparecerán aquí en cuanto estén disponibles.</p>
      ) : (
        <div className="grid-servicios">
          {servicios.map((servicio) => (
            <article className="servicio-card" key={servicio.id}>
              <h3 className="servicio-titulo">{servicio.nombre}</h3>
              <ContenidoServicio servicio={servicio} idBase={`servicio-${servicio.id}`} mostrarImagen />
              <div className="servicio-accion">
                <button
                  type="button"
                  className="btn btn-outline btn-small"
                  onClick={() => onAbrir(servicio.id)}
                  aria-label={`Ver detalle de ${servicio.nombre}`}
                >
                  Ver detalle
                </button>
              </div>
            </article>
          ))}
        </div>
      )}
    </section>
  );
}
