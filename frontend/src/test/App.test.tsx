import { beforeEach, describe, expect, it, vi } from 'vitest';
import { cleanup, fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { MemoryRouter, useLocation } from 'react-router-dom';
import App from '../App';
import { getCatalogo, getResenas, getServicio } from '../api/client';
import type { Catalogo, Resena, ServicioDetalle } from '../api/types';

vi.mock('../api/client', () => ({
  getCatalogo: vi.fn(),
  getResenas: vi.fn(),
  getServicio: vi.fn(),
  crearResena: vi.fn(),
}));

const catalogoVacio: Catalogo = { sobreMi: null, servicios: [], tratamientos: [] };

const catalogoConDatos: Catalogo = {
  sobreMi: { direccion: 'La Habana', frase: 'Cuido tu piel con cariño', fotoUrl: null },
  tratamientos: [
    { id: 'trat-1', nombre: 'Limpieza profunda', descripcion: 'Paso uno', videoUrl: null, orden: 1, activo: true },
    { id: 'trat-2', nombre: 'Hidratación', descripcion: 'Paso dos', videoUrl: null, orden: 2, activo: true },
  ],
  servicios: [
    { id: 'serv-1', nombre: 'Facial completo', descripcion: 'Ritual completo', imagenUrl: null, precio: 25, activo: true },
  ],
};

const detalle: ServicioDetalle = {
  ...catalogoConDatos.servicios[0],
  videoUrl: null,
  tratamientos: catalogoConDatos.tratamientos,
  publicaciones: [],
};

const resena: Resena = {
  id: 'r1',
  nombreClienta: 'Ana',
  valoracion: 5,
  comentario: 'Muy buena experiencia',
  fotoUrl: null,
  fecha: '2026-12-01T12:00:00Z',
  nombreServicio: 'Facial completo',
};

function Ubicacion() {
  const location = useLocation();
  return <span data-testid="ubicacion">{`${location.pathname}${location.search}`}</span>;
}

const renderEn = (ruta: string) => render(
  <MemoryRouter initialEntries={[ruta]}>
    <App />
    <Ubicacion />
  </MemoryRouter>,
);

beforeEach(() => {
  cleanup();
  vi.clearAllMocks();
  Element.prototype.scrollIntoView = vi.fn();
  vi.mocked(getCatalogo).mockResolvedValue(catalogoVacio);
  vi.mocked(getResenas).mockResolvedValue([]);
  vi.mocked(getServicio).mockResolvedValue(detalle);
});

describe('SPA pública de Mely Faciales', () => {
  it('en / muestra Sobre mí y no el listado completo de servicios ni reseñas', async () => {
    vi.mocked(getCatalogo).mockResolvedValue(catalogoConDatos);
    renderEn('/');

    expect(await screen.findByRole('heading', { name: 'Sobre mí' })).toBeInTheDocument();
    expect(screen.getByText(/Cuido tu piel con cariño/)).toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Tratamientos' })).not.toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Servicios' })).not.toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Reseñas' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Ver detalle' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Publicar reseña' })).not.toBeInTheDocument();
    expect(getResenas).not.toHaveBeenCalled();
  });

  it('el menú tiene solo tres enlaces y deja Instagram y WhatsApp fuera de él', () => {
    renderEn('/');
    const menu = screen.getByRole('navigation', { name: 'Navegación principal' });
    const enlaces = within(menu).getAllByRole('link');

    expect(enlaces.map((enlace) => enlace.textContent)).toEqual(['Sobre mí', 'Servicios', 'Reseñas']);
    expect(enlaces[0]).toHaveAttribute('aria-current', 'page');
    expect(within(menu).queryByRole('link', { name: /Instagram/ })).not.toBeInTheDocument();
    expect(within(menu).queryByRole('link', { name: /WhatsApp/ })).not.toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Instagram de Mely Faciales' })).toBeInTheDocument();
    expect(screen.getAllByRole('link', { name: /WhatsApp/ })).toHaveLength(1);
  });

  it('navega a /servicios y conserva el salto detalle → tratamiento con deep link', async () => {
    vi.mocked(getCatalogo).mockResolvedValue(catalogoConDatos);
    renderEn('/');

    fireEvent.click(screen.getByRole('link', { name: 'Servicios' }));
    expect(screen.getByTestId('ubicacion')).toHaveTextContent('/servicios');
    expect(await screen.findByRole('heading', { name: 'Tratamientos' })).toBeInTheDocument();
    expect(await screen.findByRole('heading', { name: 'Facial completo' })).toBeInTheDocument();
    const menu = screen.getByRole('navigation', { name: 'Navegación principal' });
    expect(within(menu).getByRole('link', { name: 'Servicios' })).toHaveAttribute('aria-current', 'page');

    fireEvent.click(screen.getByRole('button', { name: 'Ver detalle' }));
    const dialog = await screen.findByRole('dialog');
    expect(dialog).toHaveTextContent('Hidratación');
    expect(screen.getAllByRole('link', { name: /WhatsApp/ })).toHaveLength(2);

    fireEvent.click(within(dialog).getByRole('button', { name: /Hidratación/ }));
    await waitFor(() => expect(screen.getByTestId('ubicacion')).toHaveTextContent('/servicios?tratamiento=trat-2'));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(screen.getByText('2 / 2')).toBeInTheDocument();
    expect(screen.getAllByRole('article')[1]).toHaveAttribute('data-activo', 'true');
    expect(Element.prototype.scrollIntoView).toHaveBeenCalled();
  });

  it('selecciona el tratamiento indicado al entrar en /servicios con query param', async () => {
    vi.mocked(getCatalogo).mockResolvedValue(catalogoConDatos);
    renderEn('/servicios?tratamiento=trat-2');

    expect(await screen.findByText('2 / 2')).toBeInTheDocument();
    expect(screen.getAllByRole('article')[1]).toHaveAttribute('data-activo', 'true');
  });

  it('en /resenas muestra el muro y el formulario de publicar reseña', async () => {
    vi.mocked(getResenas).mockResolvedValue([resena]);
    renderEn('/resenas');

    expect(await screen.findByRole('heading', { name: 'Reseñas' })).toBeInTheDocument();
    expect(screen.getByText('Muy buena experiencia')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Déjame tu reseña' })).toBeInTheDocument();
    expect(screen.getByLabelText('Nombre')).toBeInTheDocument();
    expect(screen.getByLabelText('Servicio')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Publicar reseña' })).toBeInTheDocument();
    expect(screen.getAllByRole('link', { name: /WhatsApp/ })).toHaveLength(1);
  });
});
