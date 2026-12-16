import type { SobreMi as SobreMiData } from '../api/types';

interface Props {
  sobreMi: SobreMiData | null;
}

export function SobreMi({ sobreMi }: Props) {
  return (
    <section className="section section-soft" id="sobre-mi" aria-labelledby="sobre-mi-titulo">
      <div className="section-heading">
        <p className="eyebrow">Quién te atiende</p>
        <h2 id="sobre-mi-titulo">Sobre mí</h2>
      </div>
      {sobreMi ? (
        <div className="sobre-mi-card">
          {sobreMi.fotoUrl && <img src={sobreMi.fotoUrl} alt="Foto de Mely" className="sobre-mi-foto" />}
          <div>
            <p className="sobre-mi-frase">“{sobreMi.frase}”</p>
            <p className="sobre-mi-direccion">{sobreMi.direccion}</p>
          </div>
        </div>
      ) : (
        <p className="empty-state">Pronto compartiré aquí mi historia y mi dirección.</p>
      )}
    </section>
  );
}
