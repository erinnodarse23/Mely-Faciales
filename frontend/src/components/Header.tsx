import { useState } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { useAdminSesion } from '../admin/AdminSesion';
import { cerrarSesion } from '../api/client';
import { INSTAGRAM_URL, whatsappUrl } from '../config';

const enlaces = [
  { to: '/', etiqueta: 'Inicio', fin: true },
  { to: '/servicios', etiqueta: 'Servicios', fin: false },
  { to: '/resultados', etiqueta: 'Resultados', fin: false },
  { to: '/resenas', etiqueta: 'Reseñas', fin: false },
];

export function Header() {
  const navigate = useNavigate();
  const { esAdmin, marcarCerrada } = useAdminSesion();
  const [saliendo, setSaliendo] = useState(false);

  const salir = async () => {
    setSaliendo(true);
    try {
      await cerrarSesion();
    } catch {
      // Si la sesión ya no existe, igual limpiamos el estado local.
    } finally {
      marcarCerrada();
      setSaliendo(false);
      navigate('/');
    }
  };
  return (
    <header className="site-header">
      <NavLink className="brand" to="/" aria-label="Mely Faciales, ir al inicio">
        <img className="brand-mark" src="/logo.jpg" alt="" aria-hidden="true" />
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
        {esAdmin && (
          <div className="admin-barra" aria-label="Sesión de administración">
            <span className="admin-badge">Modo edición</span>
            <button type="button" className="btn btn-outline btn-small" onClick={() => void salir()} disabled={saliendo}>
              {saliendo ? 'Saliendo…' : 'Cerrar sesión'}
            </button>
          </div>
        )}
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
          className="btn btn-primary btn-small btn-contacto"
          href={whatsappUrl('Hola Mely, quisiera información sobre sus faciales.')}
          target="_blank"
          rel="noreferrer"
          aria-label="Contáctame por WhatsApp"
        >
          <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
            <path d="M12.04 2a9.9 9.9 0 0 0-8.5 14.96L2 22l5.16-1.5A9.94 9.94 0 1 0 12.04 2Zm0 18.1a8.1 8.1 0 0 1-4.13-1.13l-.3-.18-3.06.9.82-2.98-.2-.31a8.1 8.1 0 1 1 6.87 3.7Zm4.45-6.06c-.24-.12-1.45-.72-1.68-.8-.23-.08-.39-.12-.56.12-.16.24-.64.8-.78.96-.14.17-.29.19-.53.06-.24-.12-1.01-.37-1.92-1.19-.71-.63-1.19-1.41-1.33-1.65-.14-.24-.01-.37.11-.49.11-.11.24-.29.36-.43.12-.15.16-.24.24-.4.08-.16.04-.3-.02-.42-.06-.12-.56-1.34-.77-1.84-.2-.48-.4-.42-.56-.43h-.48c-.16 0-.42.06-.64.3-.22.24-.84.82-.84 2s.86 2.32.98 2.48c.12.16 1.69 2.58 4.1 3.62.57.25 1.02.4 1.37.51.58.18 1.1.16 1.51.1.46-.07 1.45-.59 1.66-1.17.2-.58.2-1.07.14-1.17-.06-.1-.22-.16-.46-.28Z" />
          </svg>
          <span>Contáctame</span>
        </a>
      </div>
    </header>
  );
}
