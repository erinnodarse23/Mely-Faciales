import { NavLink } from 'react-router-dom';
import { INSTAGRAM_URL, whatsappUrl } from '../config';

const enlaces = [
  { to: '/', etiqueta: 'Sobre mí', fin: true },
  { to: '/servicios', etiqueta: 'Servicios', fin: false },
  { to: '/resenas', etiqueta: 'Reseñas', fin: false },
];

export function Header() {
  return (
    <header className="site-header">
      <NavLink className="brand" to="/" aria-label="Mely Faciales, ir al inicio">
        <span className="brand-mark" aria-hidden="true">M</span>
        <span className="brand-text">Mely Faciales</span>
      </NavLink>

      <nav className="menu-principal" aria-label="Navegación principal">
        <ul>
          {enlaces.map(({ to, etiqueta, fin }) => (
            <li key={to}>
              <NavLink
                to={to}
                end={fin}
                className={({ isActive }) => `menu-enlace${isActive ? ' activo' : ''}`}
              >
                {etiqueta}
              </NavLink>
            </li>
          ))}
        </ul>
      </nav>

      <div className="header-contacto">
        <a
          className="icono-instagram"
          href={INSTAGRAM_URL}
          target="_blank"
          rel="noreferrer"
          aria-label="Instagram de Mely Faciales"
        >
          <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
            <rect x="3" y="3" width="18" height="18" rx="5" />
            <circle cx="12" cy="12" r="4" />
            <circle cx="17.5" cy="6.5" r="1" fill="currentColor" stroke="none" />
          </svg>
        </a>
        <a
          className="btn btn-primary btn-small"
          href={whatsappUrl('Hola Mely, quisiera información sobre sus faciales.')}
          target="_blank"
          rel="noreferrer"
          aria-label="Contactar por WhatsApp"
        >
          WhatsApp
        </a>
      </div>
    </header>
  );
}
