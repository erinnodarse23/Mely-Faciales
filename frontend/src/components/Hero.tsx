import { whatsappUrl } from '../config';

export function Hero() {
  return (
    <section className="hero" id="inicio">
      <div className="hero-copy">
        <p className="eyebrow">Rituales de belleza para ti</p>
        <h1>Tu piel, tu momento Mely</h1>
        <p className="hero-lead">Tratamientos faciales personalizados en un espacio pensado para relajarte, cuidarte y volver a brillar.</p>
        <a className="btn btn-primary" href={whatsappUrl('Hola Mely, quiero agendar un facial.')} target="_blank" rel="noreferrer">
          Agendar por WhatsApp
        </a>
      </div>
      <div className="hero-art" aria-hidden="true">
        <div className="hero-circle">M</div>
        <span className="hero-sparkle sparkle-one">✦</span>
        <span className="hero-sparkle sparkle-two">✧</span>
      </div>
    </section>
  );
}
