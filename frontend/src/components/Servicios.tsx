import type { ServicioResumen } from '../api/types';
import { ContenidoServicio } from './ContenidoServicio';

interface Props {
  items: ServicioResumen[];
  esAdmin?: boolean;
  onAbrir: (id: string) => void;
  onCrear?: () => void;
  onEditar?: (id: string) => void;
  onEliminar?: (id: string) => void;
}

export function Servicios({ items, esAdmin = false, onAbrir, onCrear, onEditar, onEliminar }: Props) {
  const servicios = [...items].sort((a, b) => a.orden - b.orden);

  return (
    <section className="section" id="servicios" aria-labelledby="servicios-titulo">
      <div className="servicios-hero">
        <p className="eyebrow">Lo que puedo hacer por ti</p>
        <h2 id="servicios-titulo">Servicios</h2>
        <p className="servicios-hero-lead">Conoce cada servicio, su video y lo que incluye.</p>
        <div className="servicios-hero-decor" aria-hidden="true">
          <span>✦</span><span>✧</span><span>✦</span>
        </div>
        {esAdmin && (
          <div className="servicios-admin-barra">
            <button type="button" className="btn btn-primary btn-small" onClick={onCrear}>Agregar servicio</button>
          </div>
        )}
      </div>
      {servicios.length === 0 ? (
        <p className="empty-state">Los servicios aparecerán aquí en cuanto estén disponibles.</p>
      ) : (
        <div className="grid-servicios">
          {servicios.map((servicio) => (
            <article className="servicio-card" key={servicio.id}>
              <h3 className="servicio-titulo">{servicio.nombre}</h3>
              {esAdmin && !servicio.activo && <p className="servicio-oculto-aviso">Oculto del público</p>}
              <ContenidoServicio servicio={servicio} idBase={`servicio-${servicio.id}`} mostrarImagen />
              <div className="servicio-accion">
                <button
                  type="button"
                  className="btn btn-outline btn-small"
                  onClick={() => onAbrir(servicio.id)}
                  aria-label={`Ver más de ${servicio.nombre}`}
                >
                  Ver más
                </button>
                {esAdmin && (
                  <>
                    <button type="button" className="btn btn-outline btn-small" onClick={() => onEditar?.(servicio.id)}>
                      Editar
                    </button>
                    <button type="button" className="btn btn-outline btn-small btn-peligro" onClick={() => onEliminar?.(servicio.id)}>
                      Eliminar
                    </button>
                  </>
                )}
              </div>
            </article>
          ))}
        </div>
      )}
    </section>
  );
}
