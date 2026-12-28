import type { ResultadoCaso } from '../api/types';

interface Props {
  items: ResultadoCaso[];
  esAdmin?: boolean;
  onAbrir: (id: string) => void;
  onCrear?: () => void;
  onEditar?: (id: string) => void;
  onDesactivar?: (id: string) => void;
}

export function Resultados({ items, esAdmin = false, onAbrir, onCrear, onEditar, onDesactivar }: Props) {
  const casos = [...items].sort((a, b) => a.orden - b.orden);

  return (
    <section className="section" id="resultados" aria-labelledby="resultados-titulo">
      <div className="servicios-hero">
        <p className="eyebrow">Evoluciones reales</p>
        <h2 id="resultados-titulo">Resultados</h2>
        <p className="servicios-hero-lead">Conoce el antes y cada sesión, contados por Mely.</p>
        {esAdmin && (
          <div className="servicios-admin-barra">
            <button type="button" className="btn btn-primary btn-small" onClick={onCrear}>Agregar caso</button>
          </div>
        )}
      </div>
      {casos.length === 0 ? (
        <p className="empty-state">Las historias de resultados aparecerán aquí en cuanto estén disponibles.</p>
      ) : (
        <div className="grid-resultados">
          {casos.map((caso) => (
            <article className="resultado-card" key={caso.id}>
              {caso.titulo && <h3 className="resultado-titulo">{caso.titulo}</h3>}
              <div className="resultado-bloque">
                <p className="eyebrow">Antes</p>
                <img className="resultado-foto" src={caso.fotoAntesUrl} alt="Foto de antes" />
                <p className="resultado-comentario">{caso.comentarioAntes}</p>
              </div>
              <p className="resultado-resumen">
                {caso.sesiones.length} {caso.sesiones.length === 1 ? 'sesión' : 'sesiones'}
              </p>
              <div className="servicio-accion">
                <button
                  type="button"
                  className="btn btn-outline btn-small"
                  onClick={() => onAbrir(caso.id)}
                >
                  Ver evolución
                </button>
                {esAdmin && (
                  <>
                    <button type="button" className="btn btn-outline btn-small" onClick={() => onEditar?.(caso.id)}>
                      Editar
                    </button>
                    <button type="button" className="btn btn-outline btn-small btn-peligro" onClick={() => onDesactivar?.(caso.id)}>
                      Desactivar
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
