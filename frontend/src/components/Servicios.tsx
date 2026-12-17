import type { ServicioResumen } from '../api/types';
import { iconoServicio } from '../utils/iconoServicio';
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
        <img className="servicios-hero-img" src="/local.jpg" alt="Espacio de Mely Faciales" />
        <div className="servicios-hero-overlay">
          <p className="eyebrow">Lo que puedo hacer por ti</p>
          <h2 id="servicios-titulo">Servicios</h2>
          <p>Conoce cada servicio, su video y lo que incluye.</p>
        </div>
      </div>
      {servicios.length === 0 ? (
        <p className="empty-state">Los servicios aparecerán aquí en cuanto estén disponibles.</p>
      ) : (
        <div className="grid-servicios">
          {servicios.map((servicio) => (
            <article className="servicio-card" key={servicio.id}>
              <h3 className="servicio-titulo">
                <span className="servicio-icono" aria-hidden="true">{iconoServicio(servicio.nombre)}</span>
                {servicio.nombre}
              </h3>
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
