import type { ServicioResumen } from '../api/types';
import { formatoPrecio } from '../utils/formato';

interface Props {
  items: ServicioResumen[];
  onAbrir: (id: string) => void;
}

export function Servicios({ items, onAbrir }: Props) {
  return (
    <section className="section" id="servicios" aria-labelledby="servicios-titulo">
      <div className="section-heading">
        <p className="eyebrow">Lo que puedo hacer por ti</p>
        <h2 id="servicios-titulo">Servicios</h2>
        <p>Elige un servicio para ver sus procedimientos incluidos.</p>
      </div>
      {items.length === 0 ? (
        <p className="empty-state">Los servicios aparecerán aquí en cuanto estén disponibles.</p>
      ) : (
        <div className="grid-servicios">
          {items.map((servicio) => (
            <article className="servicio-card" key={servicio.id}>
              {servicio.imagenUrl && <img src={servicio.imagenUrl} alt="" className="servicio-imagen" />}
              <div className="servicio-body">
                <h3>{servicio.nombre}</h3>
                <p className="precio">{formatoPrecio(servicio.precio)}</p>
                {servicio.descripcion && <p className="servicio-descripcion">{servicio.descripcion}</p>}
                <button type="button" className="btn btn-primary btn-small" onClick={() => onAbrir(servicio.id)}>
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
