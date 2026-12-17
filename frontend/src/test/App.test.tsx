import { beforeEach, describe, expect, it, vi } from 'vitest';
import { cleanup, fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { MemoryRouter, useLocation } from 'react-router-dom';
import App from '../App';
import { crearResena, getCatalogo, getResenas, getServicio } from '../api/client';
import type { Catalogo, Resena, ServicioDetalle } from '../api/types';

vi.mock('../api/client', () => ({
  getCatalogo: vi.fn(),
  getResenas: vi.fn(),
  getServicio: vi.fn(),
  crearResena: vi.fn(),
}));

const catalogoVacio: Catalogo = { sobreMi: null, servicios: [] };

const servicioCompleto = {
  id: 'serv-1',
  nombre: 'Facial completo',
  descripcion: 'Ritual completo',
  incluye: 'Limpieza\nHidratación\nMascarilla',
  precio: 25,
  imagenUrl: null,
  videoUrl: 'videos/facial.mp4',
  orden: 2,
  activo: true,
  opciones: [
    {
      id: 'op-1',
      nombre: 'Manual',
      descripcion: 'Masaje manual',
      incluye: 'Limpieza\nMascarilla',
      orden: 1,
      activo: true,
    },
    {
      id: 'op-2',
      nombre: 'Alta frecuencia',
      descripcion: 'Equipo de alta frecuencia',
      incluye: null,
      orden: 2,
      activo: true,
    },
  ],
};

const servicioSinPrecio = {
  ...servicioCompleto,
  id: 'serv-2',
  nombre: 'Masajes faciales',
  descripcion: 'Relajación facial',
  incluye: null,
  precio: null,
  videoUrl: null,
  orden: 1,
  opciones: [],
};

const catalogoConDatos: Catalogo = {
  sobreMi: { direccion: 'La Habana', frase: 'Cuido tu piel con cariño', fotoUrl: null },
  servicios: [servicioCompleto, servicioSinPrecio],
};

const detalle: ServicioDetalle = {
  ...servicioCompleto,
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
  URL.createObjectURL = vi.fn(() => 'blob:foto');
  vi.mocked(getCatalogo).mockResolvedValue(catalogoVacio);
  vi.mocked(getResenas).mockResolvedValue([]);
  vi.mocked(getServicio).mockResolvedValue(detalle);
  vi.mocked(crearResena).mockResolvedValue(resena);
});

describe('SPA pública de Mely Faciales', () => {
  it('en / muestra Sobre mí fijo sin depender del catálogo', async () => {
    vi.mocked(getCatalogo).mockRejectedValue(new Error('no debe consultarse'));
    renderEn('/');

    expect(await screen.findByRole('heading', { name: 'Sobre mí' })).toBeInTheDocument();
    expect(screen.getByText(/¡Hola! Soy Melissa/)).toBeInTheDocument();
    expect(screen.getByText('Santa Cruz del Norte, Mayabeque')).toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Servicios' })).not.toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Reseñas' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Ver detalle' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Agregar reseña' })).not.toBeInTheDocument();
    expect(getCatalogo).not.toHaveBeenCalled();
    expect(getResenas).not.toHaveBeenCalled();
  });

  it('el menú tiene solo tres enlaces y Contáctame queda fuera de él', () => {
    renderEn('/');
    const menu = screen.getByRole('navigation', { name: 'Navegación principal' });
    const enlaces = within(menu).getAllByRole('link');
    const contacto = screen.getByRole('link', { name: /Contáctame/ });

    expect(enlaces.map((enlace) => enlace.textContent)).toEqual(['Sobre mí', 'Servicios', 'Reseñas']);
    expect(enlaces[0]).toHaveAttribute('aria-current', 'page');
    expect(within(menu).queryByRole('link', { name: /Instagram/ })).not.toBeInTheDocument();
    expect(within(menu).queryByRole('link', { name: /Contáctame/ })).not.toBeInTheDocument();
    expect(contacto).toHaveTextContent('Contáctame');
    expect(screen.getByRole('link', { name: 'Instagram de Mely Faciales' })).toBeInTheDocument();
    expect(screen.getAllByRole('link', { name: /WhatsApp/ })).toHaveLength(1);
  });

  it('en /servicios muestra tarjetas ordenadas con video, incluye, opciones y precio presente', async () => {
    vi.mocked(getCatalogo).mockResolvedValue(catalogoConDatos);
    renderEn('/');

    fireEvent.click(screen.getByRole('link', { name: 'Servicios' }));
    expect(screen.getByTestId('ubicacion')).toHaveTextContent('/servicios');
    expect(await screen.findByRole('heading', { name: 'Servicios' })).toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Procedimientos' })).not.toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Tratamientos' })).not.toBeInTheDocument();

    const tarjetas = screen.getAllByRole('article');
    expect(tarjetas).toHaveLength(2);
    expect(within(tarjetas[0]).getByRole('heading', { name: 'Masajes faciales' })).toBeInTheDocument();
    expect(within(tarjetas[1]).getByRole('heading', { name: 'Facial completo' })).toBeInTheDocument();

    const facial = tarjetas[1];
    expect(within(facial).getByRole('button', { name: 'Ver detalle de Facial completo' })).toBeInTheDocument();
    expect(within(facial).getByText(/25/)).toBeInTheDocument();
    expect(within(facial).getAllByRole('heading', { name: 'Incluye' })).toHaveLength(2);
    expect(within(facial).getAllByText('Limpieza')).toHaveLength(2);
    expect(within(facial).getByText('Hidratación')).toBeInTheDocument();
    expect(within(facial).getAllByText('Mascarilla')).toHaveLength(2);
    expect(within(facial).getByLabelText('Video de Facial completo')).toHaveAttribute('src', 'videos/facial.mp4');
    expect(within(facial).getByRole('heading', { name: 'Opciones' })).toBeInTheDocument();
    expect(within(facial).getByRole('heading', { name: 'Manual' })).toBeInTheDocument();
    expect(within(facial).getByText('Masaje manual')).toBeInTheDocument();
    expect(within(facial).getByRole('heading', { name: 'Alta frecuencia' })).toBeInTheDocument();

    const menu = screen.getByRole('navigation', { name: 'Navegación principal' });
    expect(within(menu).getByRole('link', { name: 'Servicios' })).toHaveAttribute('aria-current', 'page');
  });

  it('no muestra precio cuando es null', async () => {
    vi.mocked(getCatalogo).mockResolvedValue(catalogoConDatos);
    renderEn('/servicios');
    const titulo = await screen.findByRole('heading', { name: 'Servicios' });
    expect(titulo).toBeInTheDocument();
    const masajes = screen.getAllByRole('article')[0];
    expect(within(masajes).queryByText(/25/)).not.toBeInTheDocument();
    expect(within(masajes).queryByText('Consultar precio')).not.toBeInTheDocument();
    expect(within(masajes).queryByLabelText(/Video/)).not.toBeInTheDocument();
    expect(within(masajes).queryByRole('heading', { name: 'Incluye' })).not.toBeInTheDocument();
  });

  it('el detalle de servicio muestra su contenido y mantiene un solo CTA contextual', async () => {
    vi.mocked(getCatalogo).mockResolvedValue(catalogoConDatos);
    renderEn('/servicios');

    fireEvent.click(await screen.findByRole('button', { name: 'Ver detalle de Facial completo' }));
    const dialog = await screen.findByRole('dialog');
    expect(within(dialog).getByRole('heading', { name: 'Facial completo' })).toBeInTheDocument();
    expect(within(dialog).getByLabelText('Video de Facial completo')).toBeInTheDocument();
    expect(within(dialog).getByRole('heading', { name: 'Opciones' })).toBeInTheDocument();
    expect(within(dialog).getByRole('heading', { name: 'Manual' })).toBeInTheDocument();
    expect(screen.getAllByRole('link', { name: /WhatsApp/ })).toHaveLength(2);
    expect(screen.getAllByRole('link', { name: /Contáctame/ })).toHaveLength(1);
    expect(screen.getByTestId('ubicacion')).toHaveTextContent('/servicios');

    fireEvent.keyDown(window, { key: 'Escape' });
    await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument());
  });

  it('ignora el deep link ?tratamiento y no muestra carrusel', async () => {
    vi.mocked(getCatalogo).mockResolvedValue(catalogoConDatos);
    renderEn('/servicios?tratamiento=trat-2');

    expect(await screen.findByRole('heading', { name: 'Servicios' })).toBeInTheDocument();
    expect(screen.queryByRole('region', { name: 'Procedimientos' })).not.toBeInTheDocument();
    expect(screen.queryByText('2 / 2')).not.toBeInTheDocument();
  });

  it('en /resenas el formulario aparece solo tras hacer clic en Agregar reseña', async () => {
    vi.mocked(getResenas).mockResolvedValue([resena]);
    renderEn('/resenas');

    expect(await screen.findByRole('heading', { name: 'Reseñas' })).toBeInTheDocument();
    expect(screen.getByText('Muy buena experiencia')).toBeInTheDocument();
    expect(screen.queryByLabelText('Nombre')).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Publicar reseña' })).not.toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: 'Agregar reseña' }));
    expect(await screen.findByLabelText('Nombre')).toBeInTheDocument();
    expect(screen.getByLabelText('Servicio')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Déjame tu reseña' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Publicar reseña' })).toBeInTheDocument();
    expect(screen.getAllByRole('link', { name: /Contáctame/ })).toHaveLength(1);
  });

  it('tras publicar una reseña muestra éxito y vuelve a ocultar el formulario', async () => {
    vi.mocked(getResenas).mockResolvedValue([resena]);
    vi.mocked(getCatalogo).mockResolvedValue(catalogoConDatos);
    renderEn('/resenas');

    fireEvent.click(await screen.findByRole('button', { name: 'Agregar reseña' }));
    fireEvent.change(screen.getByLabelText('Nombre'), { target: { value: 'Ana' } });
    fireEvent.change(screen.getByLabelText('Servicio'), { target: { value: 'serv-1' } });
    fireEvent.change(screen.getByLabelText('Comentario'), { target: { value: 'Excelente' } });
    fireEvent.change(screen.getByLabelText('Foto'), { target: { files: [new File(['x'], 'foto.jpg', { type: 'image/jpeg' })] } });
    fireEvent.click(screen.getByRole('button', { name: 'Publicar reseña' }));

    expect(await screen.findByText('¡Gracias! Tu reseña quedó pendiente de publicación.')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Publicar reseña' })).not.toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Agregar reseña' })).toBeInTheDocument();
    expect(crearResena).toHaveBeenCalledTimes(1);
  });
});
