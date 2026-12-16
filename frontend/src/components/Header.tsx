import { INSTAGRAM_URL, WHATSAPP_NUMBER, whatsappUrl } from '../config';

export function Header() {
  return (
    <header className="site-header">
      <a className="brand" href="#inicio" aria-label="Mely Faciales, ir al inicio">
        <span className="brand-mark" aria-hidden="true">M</span>
        <span className="brand-text">Mely Faciales</span>
      </a>
      <nav className="header-actions" aria-label="Enlaces principales">
        <a href="#servicios">Servicios</a>
        <a href="#resenas">Reseñas</a>
        <a href={INSTAGRAM_URL} target="_blank" rel="noreferrer">Instagram</a>
        <a className="btn btn-primary btn-small" href={whatsappUrl('Hola Mely, quisiera información sobre sus faciales.')} target="_blank" rel="noreferrer">
          WhatsApp
        </a>
      </nav>
      <span className="sr-only">WhatsApp: {WHATSAPP_NUMBER}</span>
    </header>
  );
}
