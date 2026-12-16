import { beforeEach, describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import App from '../App';
import { getCatalogo, getResenas, getServicio } from '../api/client';
import type { Catalogo, ServicioDetalle } from '../api/types';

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

beforeEach(() => {
  vi.clearAllMocks();
  window.history.replaceState({}, '', '/');
  Element.prototype.scrollIntoView = vi.fn();
  vi.mocked(getResenas).mockResolvedValue([]);
});

describe('landing pública de Mely Faciales', () => {
  it('muestra estados vacíos cuando el catálogo no tiene contenido', async () => {
    vi.mocked(getCatalogo).mockResolvedValue(catalogoVacio);
    render(<App />);
    expect(await screen.findByText('Pronto compartiré aquí mi historia y mi dirección.')).toBeInTheDocument();
    expect(screen.getByText('Los servicios aparecerán aquí en cuanto estén disponibles.')).toBeInTheDocument();
    expect(screen.getByText('Todavía no hay tratamientos publicados. ¡Vuelve pronto!')).toBeInTheDocument();
    expect(screen.getByText('Todavía no hay reseñas publicadas. ¡Puedes ser la primera!')).toBeInTheDocument();
  });

  it('salta desde el detalle del servicio al tratamiento por id y actualiza el deep link', async () => {
    vi.mocked(getCatalogo).mockResolvedValue(catalogoConDatos);
    vi.mocked(getServicio).mockResolvedValue(detalle);
    render(<App />);
    await screen.findByRole('heading', { name: 'Facial completo' });
    fireEvent.click(screen.getByRole('button', { name: 'Ver detalle' }));
    const dialog = await screen.findByRole('dialog');
    expect(dialog).toHaveTextContent('Hidratación');
    fireEvent.click(screen.getByRole('button', { name: /Hidratación/ }));
    await waitFor(() => expect(new URL(window.location.href).searchParams.get('tratamiento')).toBe('trat-2'));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
    expect(screen.getByText('2 / 2')).toBeInTheDocument();
  });

  it('abre el tratamiento indicado en el query param al cargar', async () => {
    window.history.replaceState({}, '', '/?tratamiento=trat-2');
    vi.mocked(getCatalogo).mockResolvedValue(catalogoConDatos);
    render(<App />);
    await screen.findByText('2 / 2');
    const cards = screen.getAllByRole('article');
    expect(cards[1]).toHaveAttribute('data-activo', 'true');
  });
});
