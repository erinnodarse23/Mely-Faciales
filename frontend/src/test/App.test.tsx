import { beforeEach, describe, expect, it, vi } from 'vitest';
import { cleanup, fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { MemoryRouter, useLocation } from 'react-router-dom';
import App from '../App';
import {
  actualizarServicio,
  cerrarSesion,
  crearResena,
  crearServicio,
  eliminarServicio,
  editarResena,
  eliminarResena,
  getAdminServicio,
  getAdminServicios,
  getAdminSesion,
  getResenas,
  getResultado,
  getResultados,
  getServicio,
  getServicios,
  getAdminResultado,
  getAdminResultados,
  crearResultado,
  actualizarResultado,
  eliminarResultado,
} from '../api/client';
import type {
  Resena, ResenaCreada, ResultadoCaso, ServicioDetalle, ServicioResumen,
} from '../api/types';

vi.mock('../api/client', () => ({
  getServicios: vi.fn(),
  getResenas: vi.fn(),
  getServicio: vi.fn(),
  getAdminSesion: vi.fn(),
  cerrarSesion: vi.fn(),
  getAdminServicios: vi.fn(),
  getAdminServicio: vi.fn(),
  crearServicio: vi.fn(),
  actualizarServicio: vi.fn(),
  eliminarServicio: vi.fn(),
  crearResena: vi.fn(),
  editarResena: vi.fn(),
  eliminarResena: vi.fn(),
  getResultados: vi.fn(),
  getResultado: vi.fn(),
  getAdminResultados: vi.fn(),
  getAdminResultado: vi.fn(),
  crearResultado: vi.fn(),
  actualizarResultado: vi.fn(),
  eliminarResultado: vi.fn(),
}));

const serviciosVacios: ServicioResumen[] = [];

const servicioCompleto = {
  id: 'serv-1',
  nombre: 'Facial completo',
  descripcion: 'Ritual completo',
  incluye: null,
  precio: 25,
  imagenUrl: null,
  videoUrl: null,
  fotoUrls: [],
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
      videoUrl: 'videos/manual.mp4',
      fotoUrls: [],
    },
    {
      id: 'op-2',
      nombre: 'Alta frecuencia',
      descripcion: 'Equipo de alta frecuencia',
      incluye: null,
      orden: 2,
      activo: true,
      videoUrl: null,
      fotoUrls: [],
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

const serviciosConDatos: ServicioResumen[] = [servicioCompleto, servicioSinPrecio];

const servicioConFotos: ServicioResumen = {
  ...servicioCompleto,
  id: 'serv-3',
  nombre: 'Facial con fotos',
  opciones: [],
  imagenUrl: '/media/fotos/1.png',
  videoUrl: null,
  fotoUrls: ['/media/fotos/1.png', '/media/fotos/2.png'],
};

const servicioComunConVideo: ServicioResumen = {
  ...servicioCompleto,
  id: 'serv-4',
  nombre: 'Facial en video',
  incluye: 'Limpieza\nHidratación',
  opciones: [],
  imagenUrl: null,
  videoUrl: 'videos/comun.mp4',
  fotoUrls: [],
};

const servicioConMediaPorOpcion: ServicioResumen = {
  ...servicioCompleto,
  id: 'serv-5',
  nombre: 'Facial con medios por opción',
  imagenUrl: '/media/fotos/general.png',
  videoUrl: 'videos/general.mp4',
  fotoUrls: ['/media/fotos/general.png'],
  opciones: [
    {
      id: 'op-a',
      nombre: 'Manual',
      descripcion: 'Masaje manual',
      incluye: 'Limpieza',
      orden: 0,
      activo: true,
      videoUrl: null,
      fotoUrls: ['/media/fotos/m1.png', '/media/fotos/m2.png', '/media/fotos/m3.png'],
    },
    {
      id: 'op-b',
      nombre: 'Alta frecuencia',
      descripcion: 'Equipo de alta frecuencia',
      incluye: null,
      orden: 1,
      activo: true,
      videoUrl: 'videos/alta.mp4',
      fotoUrls: [],
    },
  ],
};

const detalle: ServicioDetalle = {
  ...servicioCompleto,
  publicaciones: [],
};

const resena: Resena = {
  id: 'r1',
  nombreClienta: 'Ana',
  apellidoCliente: 'Ruiz',
  valoracion: 5,
  comentario: 'Muy buena experiencia',
  fotoUrls: [],
  fecha: '2026-12-01T12:00:00Z',
  nombreServicio: 'Facial completo',
  servicios: ['Facial completo'],
  opciones: [],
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

const casoResultado: ResultadoCaso = {
  id: 'caso-1',
  titulo: 'Acné activo',
  comentarioAntes: 'Llegó con brotes inflamados',
  fotoAntesUrl: '/media/fotos/antes.png',
  orden: 0,
  activo: true,
  sesiones: [
    { id: 'ses-1', descripcion: 'Limpieza profunda y calmante', fotoUrl: '/media/fotos/s1.png', orden: 0 },
    { id: 'ses-2', descripcion: 'Mascarilla calmante', fotoUrl: '/media/fotos/s2.png', orden: 1 },
  ],
};

const resenaEditable: Resena = {
  ...resena,
  opciones: ['Manual'],
};

const resenaCreada: ResenaCreada = {
  ...resena,
  edicionToken: 'token-de-edicion',
  editableHasta: new Date(Date.now() + 5 * 60 * 1000).toISOString(),
};

beforeEach(() => {
  cleanup();
  vi.clearAllMocks();
  localStorage.clear();
  Element.prototype.scrollIntoView = vi.fn();
  URL.createObjectURL = vi.fn(() => 'blob:foto');
  URL.revokeObjectURL = vi.fn();
  vi.mocked(getServicios).mockResolvedValue(serviciosVacios);
  vi.mocked(getResenas).mockResolvedValue([]);
  vi.mocked(getServicio).mockResolvedValue(detalle);
  vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: false });
  vi.mocked(cerrarSesion).mockResolvedValue(undefined);
  vi.mocked(getAdminServicios).mockResolvedValue(serviciosConDatos);
  vi.mocked(getAdminServicio).mockResolvedValue(detalle);
  vi.mocked(crearServicio).mockResolvedValue(detalle);
  vi.mocked(actualizarServicio).mockResolvedValue(detalle);
  vi.mocked(eliminarServicio).mockResolvedValue(undefined);
  vi.mocked(crearResena).mockResolvedValue(resenaCreada);
  vi.mocked(editarResena).mockResolvedValue(resena);
  vi.mocked(eliminarResena).mockResolvedValue(undefined);
  vi.mocked(getResultados).mockResolvedValue([casoResultado]);
  vi.mocked(getResultado).mockResolvedValue(casoResultado);
  vi.mocked(getAdminResultados).mockResolvedValue([casoResultado]);
  vi.mocked(getAdminResultado).mockResolvedValue(casoResultado);
  vi.mocked(crearResultado).mockResolvedValue(casoResultado);
  vi.mocked(actualizarResultado).mockResolvedValue(casoResultado);
  vi.mocked(eliminarResultado).mockResolvedValue(undefined);
});

describe('SPA pública de Mely Faciales', () => {
  it('en / muestra Sobre mí fijo sin depender de la API', async () => {
    vi.mocked(getServicios).mockRejectedValue(new Error('no debe consultarse'));
    renderEn('/');

    expect(await screen.findByRole('heading', { name: 'Sobre mí' })).toBeInTheDocument();
    expect(screen.getByText(/¡Hola! Soy Melissa/)).toBeInTheDocument();
    expect(screen.getByText('Santa Cruz del Norte, Mayabeque')).toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Servicios' })).not.toBeInTheDocument();
    expect(screen.queryByRole('heading', { name: 'Reseñas' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /Ver más/ })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Agregar reseña' })).not.toBeInTheDocument();
    expect(getServicios).not.toHaveBeenCalled();
    expect(getResenas).not.toHaveBeenCalled();
  });

  it('el menú tiene los cuatro enlaces cerrados y Contáctame queda fuera de él', () => {
    renderEn('/');
    const menu = screen.getByRole('navigation', { name: 'Navegación principal' });
    const enlaces = within(menu).getAllByRole('link');
    const contacto = screen.getByRole('link', { name: /Contáctame/ });

    expect(enlaces.map((enlace) => enlace.textContent)).toEqual(['Inicio', 'Servicios', 'Resultados', 'Reseñas']);
    expect(enlaces[0]).toHaveAttribute('aria-current', 'page');
    expect(within(menu).queryByRole('link', { name: /Instagram/ })).not.toBeInTheDocument();
    expect(within(menu).queryByRole('link', { name: /Contáctame/ })).not.toBeInTheDocument();
    expect(contacto).toHaveTextContent('Contáctame');
    expect(screen.getByRole('link', { name: 'Instagram de Mely Faciales' })).toBeInTheDocument();
    expect(screen.getAllByRole('link', { name: /WhatsApp/ })).toHaveLength(1);
  });

  it('en /servicios muestra tarjetas ordenadas con video por opción, incluye, opciones y precio presente', async () => {
    vi.mocked(getServicios).mockResolvedValue(serviciosConDatos);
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
    expect(within(facial).getByRole('button', { name: 'Ver más de Facial completo' })).toBeInTheDocument();
    expect(within(facial).getByText(/25/)).toBeInTheDocument();
    expect(within(facial).getAllByRole('heading', { name: 'Incluye' })).toHaveLength(1);
    expect(within(facial).getAllByText('Limpieza')).toHaveLength(1);
    expect(within(facial).queryByText('Hidratación')).not.toBeInTheDocument();
    expect(within(facial).getByText('Mascarilla')).toBeInTheDocument();
    expect(within(facial).queryByLabelText('Video de Facial completo')).not.toBeInTheDocument();
    expect(within(facial).queryByRole('img', { name: /de Facial completo/ })).not.toBeInTheDocument();
    expect(within(facial).getByLabelText('Video de Manual')).toHaveAttribute('src', 'videos/manual.mp4');
    expect(within(facial).getByRole('heading', { name: 'Opciones' })).toBeInTheDocument();
    expect(within(facial).getByRole('heading', { name: 'Manual' })).toBeInTheDocument();
    expect(within(facial).getByText('Masaje manual')).toBeInTheDocument();
    expect(within(facial).getByRole('heading', { name: 'Alta frecuencia' })).toBeInTheDocument();

    const menu = screen.getByRole('navigation', { name: 'Navegación principal' });
    expect(within(menu).getByRole('link', { name: 'Servicios' })).toHaveAttribute('aria-current', 'page');
  });

  it('no muestra precio cuando es null', async () => {
    vi.mocked(getServicios).mockResolvedValue(serviciosConDatos);
    renderEn('/servicios');
    const titulo = await screen.findByRole('heading', { name: 'Servicios' });
    expect(titulo).toBeInTheDocument();
    const masajes = screen.getAllByRole('article')[0];
    expect(within(masajes).queryByText(/25/)).not.toBeInTheDocument();
    expect(within(masajes).queryByText('Consultar precio')).not.toBeInTheDocument();
    expect(within(masajes).queryByLabelText(/Video/)).not.toBeInTheDocument();
    expect(within(masajes).queryByRole('heading', { name: 'Incluye' })).not.toBeInTheDocument();
  });

  it('muestra galería de fotos del servicio cuando no tiene video', async () => {
    vi.mocked(getServicios).mockResolvedValue([servicioConFotos]);
    renderEn('/servicios');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    expect(within(tarjeta).getByRole('img', { name: 'Foto 1 de 2 de Facial con fotos' }))
      .toHaveAttribute('src', '/media/fotos/1.png');
    expect(within(tarjeta).getByText('1/2')).toBeInTheDocument();
    expect(within(tarjeta).queryByLabelText('Video de Facial con fotos')).not.toBeInTheDocument();

    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Foto siguiente' }));
    expect(within(tarjeta).getByRole('img', { name: 'Foto 2 de 2 de Facial con fotos' }))
      .toHaveAttribute('src', '/media/fotos/2.png');
    expect(within(tarjeta).getByText('2/2')).toBeInTheDocument();
  });

  it('el detalle de servicio muestra su contenido y mantiene un solo CTA contextual', async () => {
    vi.mocked(getServicios).mockResolvedValue(serviciosConDatos);
    renderEn('/servicios');

    fireEvent.click(await screen.findByRole('button', { name: 'Ver más de Facial completo' }));
    const dialog = await screen.findByRole('dialog');
    expect(within(dialog).getByRole('heading', { name: 'Facial completo' })).toBeInTheDocument();
    expect(within(dialog).getByLabelText('Video de Manual')).toBeInTheDocument();
    expect(within(dialog).queryByLabelText('Video de Facial completo')).not.toBeInTheDocument();
    expect(within(dialog).getByRole('heading', { name: 'Opciones' })).toBeInTheDocument();
    expect(within(dialog).getByRole('heading', { name: 'Manual' })).toBeInTheDocument();
    expect(screen.getAllByRole('link', { name: /WhatsApp/ })).toHaveLength(2);
    expect(screen.getAllByRole('link', { name: /Contáctame/ })).toHaveLength(1);
    expect(screen.getByTestId('ubicacion')).toHaveTextContent('/servicios');

    fireEvent.keyDown(window, { key: 'Escape' });
    await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument());
  });

  it('ignora el parámetro ?tratamiento heredado y no muestra bloque de procedimientos', async () => {
    vi.mocked(getServicios).mockResolvedValue(serviciosConDatos);
    renderEn('/servicios?tratamiento=trat-2');

    expect(await screen.findByRole('heading', { name: 'Servicios' })).toBeInTheDocument();
    expect(screen.queryByRole('region', { name: 'Procedimientos' })).not.toBeInTheDocument();
    expect(screen.queryByText('2 / 2')).not.toBeInTheDocument();
  });

  it('en /resenas el formulario aparece solo tras hacer clic en Agregar reseña', async () => {
    vi.mocked(getResenas).mockResolvedValue([resena]);
    vi.mocked(getServicios).mockResolvedValue(serviciosConDatos);
    renderEn('/resenas');

    expect(await screen.findByRole('heading', { name: 'Reseñas' })).toBeInTheDocument();
    expect(screen.getByText('Muy buena experiencia')).toBeInTheDocument();
    expect(screen.queryByLabelText('Nombre')).not.toBeInTheDocument();
    expect(screen.queryByLabelText('Apellidos')).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Publicar reseña' })).not.toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: 'Agregar reseña' }));
    expect(await screen.findByLabelText('Nombre')).toBeInTheDocument();
    expect(screen.getByLabelText('Apellidos')).toBeInTheDocument();
    expect(screen.getByLabelText(/Fotos/)).toBeInTheDocument();
    expect(screen.getByRole('checkbox', { name: 'Facial completo' })).toBeInTheDocument();
    expect(screen.getByRole('checkbox', { name: 'Masajes faciales' })).toBeInTheDocument();
    expect(screen.queryByRole('checkbox', { name: 'Manual' })).not.toBeInTheDocument();
    fireEvent.click(screen.getByRole('checkbox', { name: 'Facial completo' }));
    expect(screen.getByRole('checkbox', { name: 'Manual' })).toBeInTheDocument();
    expect(screen.getByRole('checkbox', { name: 'Alta frecuencia' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Déjame tu reseña' })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Publicar reseña' })).toBeInTheDocument();
    expect(screen.getAllByRole('link', { name: /Contáctame/ })).toHaveLength(1);
  });

  it('tras publicar una reseña sin fotos muestra éxito y vuelve a ocultar el formulario', async () => {
    vi.mocked(getResenas).mockResolvedValue([resena]);
    vi.mocked(getServicios).mockResolvedValue(serviciosConDatos);
    renderEn('/resenas');

    fireEvent.click(await screen.findByRole('button', { name: 'Agregar reseña' }));
    fireEvent.change(screen.getByLabelText('Nombre'), { target: { value: 'Ana' } });
    fireEvent.change(screen.getByLabelText('Apellidos'), { target: { value: 'Ruiz' } });
    fireEvent.click(screen.getByRole('checkbox', { name: 'Facial completo' }));
    fireEvent.click(screen.getByRole('checkbox', { name: 'Manual' }));
    fireEvent.change(screen.getByLabelText('Comentario'), { target: { value: 'Excelente' } });
    fireEvent.click(screen.getByRole('button', { name: 'Publicar reseña' }));

    expect(await screen.findByText('¡Gracias! Tu reseña ya está publicada.')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Publicar reseña' })).not.toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Agregar reseña' })).toBeInTheDocument();
    expect(crearResena).toHaveBeenCalledTimes(1);
    expect(crearResena).toHaveBeenCalledWith(expect.objectContaining({
      nombreClienta: 'Ana',
      apellidoCliente: 'Ruiz',
      servicioIds: ['serv-1'],
      opcionIds: ['op-1'],
      fotos: [],
    }));
  });

  it('muestra nombre y apellidos juntos y la galería de fotos avanza por tarjeta', async () => {
    vi.mocked(getResenas).mockResolvedValue([{
      ...resena,
      fotoUrls: ['/media/fotos/1.png', '/media/fotos/2.png', '/media/fotos/3.png'],
    }]);
    renderEn('/resenas');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    expect(within(tarjeta).getByRole('heading', { name: 'Ana Ruiz' })).toBeInTheDocument();
    expect(within(tarjeta).getByRole('img', { name: 'Foto 1 de 3 de la reseña de Ana Ruiz' })).toBeInTheDocument();
    expect(within(tarjeta).getByText('1/3')).toBeInTheDocument();

    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Foto siguiente' }));
    expect(within(tarjeta).getByRole('img', { name: 'Foto 2 de 3 de la reseña de Ana Ruiz' })).toBeInTheDocument();
    expect(within(tarjeta).getByText('2/3')).toBeInTheDocument();

    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Foto anterior' }));
    expect(within(tarjeta).getByText('1/3')).toBeInTheDocument();
  });

  it('no muestra controles de galería cuando la reseña tiene una sola foto', async () => {
    vi.mocked(getResenas).mockResolvedValue([{ ...resena, fotoUrls: ['/media/fotos/1.png'] }]);
    renderEn('/resenas');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    expect(within(tarjeta).getByRole('img', { name: 'Foto 1 de 1 de la reseña de Ana Ruiz' })).toBeInTheDocument();
    expect(within(tarjeta).queryByRole('button', { name: 'Foto anterior' })).not.toBeInTheDocument();
    expect(within(tarjeta).queryByRole('button', { name: 'Foto siguiente' })).not.toBeInTheDocument();
    expect(within(tarjeta).queryByText('1/1')).not.toBeInTheDocument();
  });

  it('rechaza en la interfaz más de tres fotos', async () => {
    vi.mocked(getResenas).mockResolvedValue([resena]);
    vi.mocked(getServicios).mockResolvedValue(serviciosConDatos);
    renderEn('/resenas');

    fireEvent.click(await screen.findByRole('button', { name: 'Agregar reseña' }));
    fireEvent.change(screen.getByLabelText('Nombre'), { target: { value: 'Ana' } });
    fireEvent.change(screen.getByLabelText('Apellidos'), { target: { value: 'Ruiz' } });
    fireEvent.click(screen.getByRole('checkbox', { name: 'Facial completo' }));
    fireEvent.click(screen.getByRole('checkbox', { name: 'Manual' }));
    fireEvent.change(screen.getByLabelText('Comentario'), { target: { value: 'Excelente' } });
    const archivos = Array.from({ length: 4 }, (_, i) =>
      new File(['x'], `foto${i}.jpg`, { type: 'image/jpeg' }));
    fireEvent.change(screen.getByLabelText(/Fotos/), { target: { files: archivos } });
    fireEvent.click(screen.getByRole('button', { name: 'Publicar reseña' }));

    expect(await screen.findByText('Máximo 3 fotos por reseña.')).toBeInTheDocument();
    expect(crearResena).not.toHaveBeenCalled();
  });

  it('muestra servicios y opciones en la reseña antes de la fecha', async () => {
    vi.mocked(getResenas).mockResolvedValue([{
      ...resena,
      servicios: ['Facial completo', 'Masajes faciales'],
      opciones: ['Manual', 'Alta frecuencia'],
    }]);
    renderEn('/resenas');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    expect(within(tarjeta).getByText(/Facial completo · Masajes faciales · Manual · Alta frecuencia ·/))
      .toBeInTheDocument();
  });

  it('admite varios servicios y exige opción para quien la requiere', async () => {
    vi.mocked(getResenas).mockResolvedValue([]);
    vi.mocked(getServicios).mockResolvedValue(serviciosConDatos);
    renderEn('/resenas');

    fireEvent.click(await screen.findByRole('button', { name: 'Agregar reseña' }));
    fireEvent.change(screen.getByLabelText('Nombre'), { target: { value: 'Ana' } });
    fireEvent.change(screen.getByLabelText('Apellidos'), { target: { value: 'Ruiz' } });
    fireEvent.click(screen.getByRole('checkbox', { name: 'Facial completo' }));
    fireEvent.click(screen.getByRole('checkbox', { name: 'Masajes faciales' }));
    fireEvent.change(screen.getByLabelText('Comentario'), { target: { value: 'Excelente' } });
    fireEvent.click(screen.getByRole('button', { name: 'Publicar reseña' }));

    expect(await screen.findByText('Selecciona una opción para cada servicio que la requiera.'))
      .toBeInTheDocument();
    expect(crearResena).not.toHaveBeenCalled();

    fireEvent.click(screen.getByRole('checkbox', { name: 'Manual' }));
    fireEvent.click(screen.getByRole('button', { name: 'Publicar reseña' }));

    await waitFor(() => expect(crearResena).toHaveBeenCalledTimes(1));
    expect(crearResena).toHaveBeenCalledWith(expect.objectContaining({
      servicioIds: ['serv-1', 'serv-2'],
      opcionIds: ['op-1'],
    }));
  });

  it('el acceso admin queda oculto tras el nombre del pie de página', () => {
    renderEn('/');
    const enlace = screen.getByRole('contentinfo').querySelector('.footer-acceso');
    expect(enlace).toHaveTextContent('Mely Faciales');
    expect(enlace).toHaveAttribute('href', '/acceso');
    expect(enlace).toHaveClass('footer-acceso');
    expect(screen.queryByText(/iniciar sesión|admin|login/i)).not.toBeInTheDocument();
  });

  it('solo muestra Eliminar cuando la sesión admin está activa', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    vi.mocked(getResenas).mockResolvedValue([resena]);
    renderEn('/resenas');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    const eliminarBoton = within(tarjeta).getByRole('button', { name: 'Eliminar' });
    const confirmar = vi.spyOn(window, 'confirm').mockReturnValue(true);
    fireEvent.click(eliminarBoton);

    await waitFor(() => expect(eliminarResena).toHaveBeenCalledWith('r1'));
    expect(confirmar).toHaveBeenCalledTimes(1);
    confirmar.mockRestore();
  });

  it('no elimina reseñas si se cancela la confirmación', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    vi.mocked(getResenas).mockResolvedValue([resena]);
    renderEn('/resenas');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    const confirmar = vi.spyOn(window, 'confirm').mockReturnValue(false);
    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Eliminar' }));

    expect(eliminarResena).not.toHaveBeenCalled();
    confirmar.mockRestore();
  });

  it('ofrece editar solo durante la ventana de cinco minutos y precarga todos los campos', async () => {
    vi.mocked(getResenas).mockResolvedValue([resenaEditable]);
    vi.mocked(getServicios).mockResolvedValue(serviciosConDatos);
    localStorage.setItem('mely.ediciones.resenas', JSON.stringify({
      r1: { token: 'token-de-edicion', editableHasta: Date.now() + 4 * 60 * 1000 },
    }));
    renderEn('/resenas');

    fireEvent.click(await screen.findByRole('button', { name: 'Agregar reseña' }));
    fireEvent.click(screen.getByRole('button', { name: 'Cancelar' }));
    await waitFor(() => expect(screen.getByRole('button', { name: /Editar reseña/ })).toBeInTheDocument());

    const tarjeta = screen.getAllByRole('article')[0];
    fireEvent.click(within(tarjeta).getByRole('button', { name: /Editar reseña/ }));
    expect(await screen.findByRole('heading', { name: 'Edita tu reseña' })).toBeInTheDocument();
    expect(screen.getByLabelText('Nombre')).toHaveValue('Ana');
    expect(screen.getByLabelText('Apellidos')).toHaveValue('Ruiz');
    expect(screen.getByLabelText('Comentario')).toHaveValue('Muy buena experiencia');
    expect(screen.getByRole('checkbox', { name: 'Facial completo' })).toBeChecked();

    fireEvent.change(screen.getByLabelText('Comentario'), { target: { value: 'Excelente, repetiré' } });
    fireEvent.click(screen.getByRole('button', { name: 'Guardar cambios' }));

    await waitFor(() => expect(editarResena).toHaveBeenCalledTimes(1));
    expect(editarResena).toHaveBeenCalledWith(expect.objectContaining({
      id: 'r1',
      tokenEdicion: 'token-de-edicion',
      nombreClienta: 'Ana',
      apellidoCliente: 'Ruiz',
      comentario: 'Excelente, repetiré',
      servicioIds: ['serv-1'],
      opcionIds: ['op-1'],
      reemplazarFotos: false,
    }));
  });

  it('retira la opción de editar cuando la ventana ya expiró', async () => {
    vi.mocked(getResenas).mockResolvedValue([resena]);
    localStorage.setItem('mely.ediciones.resenas', JSON.stringify({
      r1: { token: 'token-de-edicion', editableHasta: Date.now() - 1000 },
    }));
    renderEn('/resenas');

    fireEvent.click(await screen.findByRole('button', { name: 'Agregar reseña' }));
    fireEvent.click(screen.getByRole('button', { name: 'Cancelar' }));
    await waitFor(() => expect(screen.queryByRole('button', { name: /Editar reseña/ })).not.toBeInTheDocument());
  });

  it('descarta el token cuando el servidor lo rechaza', async () => {
    vi.mocked(getResenas).mockResolvedValue([resenaEditable]);
    vi.mocked(getServicios).mockResolvedValue(serviciosConDatos);
    const error = Object.assign(new Error('Token de edición inválido'), { status: 403 });
    vi.mocked(editarResena).mockRejectedValue(error);
    localStorage.setItem('mely.ediciones.resenas', JSON.stringify({
      r1: { token: 'token-invalido', editableHasta: Date.now() + 4 * 60 * 1000 },
    }));
    renderEn('/resenas');

    fireEvent.click(await screen.findByRole('button', { name: 'Agregar reseña' }));
    fireEvent.click(screen.getByRole('button', { name: 'Cancelar' }));
    fireEvent.click(await screen.findByRole('button', { name: /Editar reseña/ }));
    fireEvent.click(await screen.findByRole('button', { name: 'Guardar cambios' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Token de edición inválido');
    await waitFor(() => {
      expect(localStorage.getItem('mely.ediciones.resenas')).toBe('{}');
      expect(screen.queryByRole('button', { name: /Editar reseña/ })).not.toBeInTheDocument();
    });
  });

  it('muestra modo edición y cierra la sesión admin', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    renderEn('/resenas');

    expect(await screen.findByText('Modo edición')).toBeInTheDocument();
    const ubicacion = screen.getByTestId('ubicacion');
    fireEvent.click(screen.getByRole('button', { name: 'Cerrar sesión' }));

    await waitFor(() => expect(cerrarSesion).toHaveBeenCalledTimes(1));
    await waitFor(() => expect(ubicacion).toHaveTextContent('/'));
    expect(screen.queryByText('Modo edición')).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Cerrar sesión' })).not.toBeInTheDocument();
  });

  it('el admin puede agregar, editar y eliminar servicios', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    renderEn('/servicios');

    expect(await screen.findByRole('button', { name: 'Agregar servicio' })).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'Agregar servicio' }));
    const dialog = await screen.findByRole('dialog');
    fireEvent.change(within(dialog).getByLabelText('Nombre'), { target: { value: 'Facial nuevo' } });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Crear servicio' }));

    await waitFor(() => expect(crearServicio).toHaveBeenCalledTimes(1));
    expect(crearServicio).toHaveBeenCalledWith(expect.objectContaining({ nombre: 'Facial nuevo' }));
    await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument());

    const tarjeta = (await screen.findAllByRole('article'))[0];
    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Editar' }));
    await waitFor(() => expect(getAdminServicio).toHaveBeenCalledWith('serv-2'));
    expect(await screen.findByRole('dialog')).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'Cancelar' }));

    const confirmar = vi.spyOn(window, 'confirm').mockReturnValue(true);
    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Eliminar' }));
    await waitFor(() => expect(eliminarServicio).toHaveBeenCalledWith('serv-2'));
    confirmar.mockRestore();
  });

  it('el formulario admin distingue el incluye del servicio del de cada opción', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    vi.mocked(getAdminServicio).mockResolvedValue({
      ...detalle,
      incluye: 'Limpieza\nHidratación\nMascarilla',
    });
    const confirmar = vi.spyOn(window, 'confirm').mockReturnValue(true);
    renderEn('/servicios');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Editar' }));
    await waitFor(() => expect(getAdminServicio).toHaveBeenCalledWith('serv-2'));
    const dialog = await screen.findByRole('dialog');

    expect(await within(dialog).findByLabelText('Incluye de opción 1')).toHaveValue('Limpieza\nMascarilla');
    expect(within(dialog).queryByLabelText('Incluye del servicio')).not.toBeInTheDocument();

    fireEvent.click(within(dialog).getByRole('radio', { name: 'Servicio común' }));
    const incluyeServicio = within(dialog).getByLabelText('Incluye del servicio');
    expect(incluyeServicio).toHaveValue('Limpieza\nHidratación\nMascarilla');
    expect(within(dialog).queryByLabelText('Incluye de opción 1')).not.toBeInTheDocument();

    fireEvent.change(incluyeServicio, { target: { value: 'Incluye servicio nuevo' } });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Guardar cambios' }));

    await waitFor(() => expect(actualizarServicio).toHaveBeenCalledTimes(1));
    expect(actualizarServicio).toHaveBeenCalledWith('serv-1', expect.objectContaining({
      incluye: 'Incluye servicio nuevo',
      opciones: [],
    }));
    confirmar.mockRestore();
  });

  it('el selector de tipo decide qué incluye se edita al crear', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    renderEn('/servicios');

    fireEvent.click(await screen.findByRole('button', { name: 'Agregar servicio' }));
    const dialog = await screen.findByRole('dialog');

    expect(within(dialog).getByRole('radio', { name: 'Servicio común' })).toBeChecked();
    expect(within(dialog).getByLabelText('Incluye del servicio')).toBeInTheDocument();
    expect(within(dialog).queryByLabelText('Incluye de opción 1')).not.toBeInTheDocument();

    fireEvent.click(within(dialog).getByRole('radio', { name: 'Servicio con opciones' }));
    expect(within(dialog).queryByLabelText('Incluye del servicio')).not.toBeInTheDocument();
    expect(within(dialog).getByLabelText('Incluye de opción 1')).toBeInTheDocument();
    expect(within(dialog).queryByLabelText('Orden')).not.toBeInTheDocument();

    fireEvent.change(within(dialog).getByLabelText('Nombre'), { target: { value: 'Tratamientos extra' } });
    fireEvent.change(within(dialog).getByLabelText('Nombre de opción 1'), { target: { value: 'Manual' } });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Crear servicio' }));

    await waitFor(() => expect(crearServicio).toHaveBeenCalledTimes(1));
    expect(crearServicio).toHaveBeenCalledWith(expect.objectContaining({
      incluye: null,
      opciones: expect.arrayContaining([
        expect.objectContaining({ nombre: 'Manual', orden: expect.any(Number) }),
      ]),
    }));
  });

  it('conserva las opciones desactivadas y con id al cambiar el tipo al editar', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    const confirmar = vi.spyOn(window, 'confirm').mockReturnValue(true);
    renderEn('/servicios');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Editar' }));
    const dialog = await screen.findByRole('dialog');
    await within(dialog).findByLabelText('Incluye de opción 1');

    fireEvent.click(within(dialog).getByRole('radio', { name: 'Servicio común' }));
    expect(within(dialog).queryByLabelText('Incluye de opción 1')).not.toBeInTheDocument();

    fireEvent.click(within(dialog).getByRole('radio', { name: 'Servicio con opciones' }));
    expect(confirmar).toHaveBeenCalledTimes(2);
    expect(within(dialog).getAllByText('Desactivada')).toHaveLength(2);
    fireEvent.change(within(dialog).getByLabelText('Nombre de opción 3'), { target: { value: 'Nueva opción' } });

    fireEvent.click(within(dialog).getByRole('button', { name: 'Guardar cambios' }));

    await waitFor(() => expect(actualizarServicio).toHaveBeenCalledTimes(1));
    expect(actualizarServicio).toHaveBeenCalledWith('serv-1', expect.objectContaining({
      incluye: null,
      opciones: expect.arrayContaining([
        expect.objectContaining({ id: 'op-1', nombre: 'Manual', activo: false }),
        expect.objectContaining({ id: 'op-2', nombre: 'Alta frecuencia', activo: false }),
        expect.objectContaining({ nombre: 'Nueva opción', activo: true }),
      ]),
    }));
    confirmar.mockRestore();
  });

  it('no cambia el tipo al cancelar la confirmación', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    const confirmar = vi.spyOn(window, 'confirm').mockReturnValue(false);
    renderEn('/servicios');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Editar' }));
    const dialog = await screen.findByRole('dialog');
    await within(dialog).findByLabelText('Incluye de opción 1');

    fireEvent.click(within(dialog).getByRole('radio', { name: 'Servicio común' }));

    expect(confirmar).toHaveBeenCalledTimes(1);
    expect(within(dialog).getByRole('radio', { name: 'Servicio con opciones' })).toBeChecked();
    expect(within(dialog).getByLabelText('Incluye de opción 1')).toBeInTheDocument();
    confirmar.mockRestore();
  });

  it('quitar una opción existente la envía desactivada con su id', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    renderEn('/servicios');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Editar' }));
    const dialog = await screen.findByRole('dialog');

    const quitar = await within(dialog).findAllByRole('button', { name: 'Quitar opción' });
    fireEvent.click(quitar[0]);
    expect(within(dialog).getAllByText('Desactivada')).toHaveLength(1);

    fireEvent.click(within(dialog).getByRole('button', { name: 'Guardar cambios' }));

    await waitFor(() => expect(actualizarServicio).toHaveBeenCalledTimes(1));
    expect(actualizarServicio).toHaveBeenCalledWith('serv-1', expect.objectContaining({
      opciones: expect.arrayContaining([
        expect.objectContaining({ id: 'op-1', nombre: 'Manual', activo: false }),
        expect.objectContaining({ id: 'op-2', nombre: 'Alta frecuencia', activo: true }),
      ]),
    }));
  });

  it('exige al menos una opción activa en servicios con opciones', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    renderEn('/servicios');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Editar' }));
    const dialog = await screen.findByRole('dialog');

    (await within(dialog).findAllByRole('checkbox', { name: 'Activa' }))
      .forEach((casilla) => fireEvent.click(casilla));
    fireEvent.click(within(dialog).getByRole('button', { name: 'Guardar cambios' }));

    expect(await screen.findByText('Debe haber al menos una opción activa.')).toBeInTheDocument();
    expect(actualizarServicio).not.toHaveBeenCalled();
  });

  it('el formulario de servicios permite hasta 10 fotos sin orden ni portada', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    renderEn('/servicios');

    fireEvent.click(await screen.findByRole('button', { name: 'Agregar servicio' }));
    const dialog = await screen.findByRole('dialog');
    const inputFotos = within(dialog).getByLabelText('Fotos (opcional, hasta 10)');

    expect(within(dialog).queryByLabelText('Orden')).not.toBeInTheDocument();
    expect(within(dialog).queryByLabelText(/Imagen portada/)).not.toBeInTheDocument();
    expect(within(dialog).queryByLabelText('Video (opcional)')).not.toBeInTheDocument();

    const diez = Array.from({ length: 10 }, (_, i) =>
      new File(['x'], `foto${i}.jpg`, { type: 'image/jpeg' }));
    fireEvent.change(inputFotos, { target: { files: diez } });
    expect(within(dialog).queryByText('Máximo 10 fotos por servicio.')).not.toBeInTheDocument();
    expect(within(dialog).getByText('10/10 fotos seleccionadas')).toBeInTheDocument();

    const once = new File(['x'], 'foto11.jpg', { type: 'image/jpeg' });
    fireEvent.change(inputFotos, { target: { files: [...diez, once] } });
    expect(await within(dialog).findByText('Máximo 10 fotos por servicio.')).toBeInTheDocument();

    fireEvent.click(within(dialog).getByRole('button', { name: 'Crear servicio' }));
    expect(crearServicio).not.toHaveBeenCalled();

    fireEvent.change(inputFotos, { target: { files: diez } });
    expect(within(dialog).queryByText('Máximo 10 fotos por servicio.')).not.toBeInTheDocument();
    fireEvent.change(within(dialog).getByLabelText('Nombre'), { target: { value: 'Facial con fotos' } });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Crear servicio' }));

    await waitFor(() => expect(crearServicio).toHaveBeenCalledTimes(1));
    expect(crearServicio).toHaveBeenCalledWith(expect.objectContaining({
      nombre: 'Facial con fotos',
      orden: 0,
      fotos: diez,
    }));
    expect(vi.mocked(crearServicio).mock.calls[0][0]).not.toHaveProperty('imagen');
  });

  it('el selector de medio muestra solo fotos o solo video al crear', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    renderEn('/servicios');

    fireEvent.click(await screen.findByRole('button', { name: 'Agregar servicio' }));
    const dialog = await screen.findByRole('dialog');

    expect(within(dialog).getByRole('radio', { name: 'Fotos' })).toBeChecked();
    expect(within(dialog).getByLabelText('Fotos (opcional, hasta 10)')).toBeInTheDocument();
    expect(within(dialog).queryByLabelText('Video (opcional)')).not.toBeInTheDocument();

    fireEvent.click(within(dialog).getByRole('radio', { name: 'Video' }));
    expect(within(dialog).queryByLabelText('Fotos (opcional, hasta 10)')).not.toBeInTheDocument();
    expect(within(dialog).getByLabelText('Video (opcional)')).toBeInTheDocument();
    expect(within(dialog).queryByText('Reemplazar fotos actuales al guardar')).not.toBeInTheDocument();

    fireEvent.click(within(dialog).getByRole('radio', { name: 'Fotos' }));
    expect(within(dialog).queryByLabelText('Video (opcional)')).not.toBeInTheDocument();
    expect(within(dialog).getByLabelText('Fotos (opcional, hasta 10)')).toBeInTheDocument();

    fireEvent.click(within(dialog).getByRole('radio', { name: 'Video' }));
    const video = new File(['x'], 'demo.mp4', { type: 'video/mp4' });
    fireEvent.change(within(dialog).getByLabelText('Video (opcional)'), { target: { files: [video] } });
    fireEvent.change(within(dialog).getByLabelText('Nombre'), { target: { value: 'Facial en video' } });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Crear servicio' }));

    await waitFor(() => expect(crearServicio).toHaveBeenCalledTimes(1));
    expect(crearServicio).toHaveBeenCalledWith(expect.objectContaining({
      nombre: 'Facial en video',
      fotos: [],
      video,
    }));
  });

  it('en edición el medio inicial de la opción se deriva de su medio y pide confirmación al cambiarlo', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    const confirmar = vi.spyOn(window, 'confirm').mockReturnValue(true);
    renderEn('/servicios');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Editar' }));
    const dialog = await screen.findByRole('dialog');
    await within(dialog).findByLabelText('Incluye de opción 1');

    const opcion1 = dialog.querySelector('.opcion-admin') as HTMLElement;
    expect(within(dialog).queryByText('Medio del servicio')).not.toBeInTheDocument();
    expect(within(opcion1).getByRole('radio', { name: 'Video' })).toBeChecked();
    expect(within(opcion1).getByLabelText('Video (opcional, hasta 20 MB)')).toBeInTheDocument();
    expect(within(opcion1).queryByLabelText('Fotos (opcional, hasta 3)')).not.toBeInTheDocument();

    fireEvent.click(within(opcion1).getByLabelText('Fotos'));
    expect(confirmar).toHaveBeenCalledTimes(1);
    expect(within(opcion1).getByLabelText('Fotos (opcional, hasta 3)')).toBeInTheDocument();
    expect(within(opcion1).queryByLabelText('Video (opcional, hasta 20 MB)')).not.toBeInTheDocument();
    confirmar.mockRestore();
  });

  it('en la vista cada opción muestra su video o mini-galería de hasta 3 fotos sin media general', async () => {
    vi.mocked(getServicios).mockResolvedValue([servicioConMediaPorOpcion]);
    vi.mocked(getServicio).mockResolvedValue({ ...servicioConMediaPorOpcion, publicaciones: [] });
    renderEn('/servicios');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    expect(within(tarjeta).queryByRole('img', { name: /de Facial con medios por opción/ })).not.toBeInTheDocument();
    expect(within(tarjeta).queryByLabelText('Video de Facial con medios por opción')).not.toBeInTheDocument();

    const manual = within(tarjeta).getByRole('heading', { name: 'Manual' }).closest('.opcion-card') as HTMLElement;
    expect(within(manual).getByRole('img', { name: 'Foto 1 de 3 de Manual' }))
      .toHaveAttribute('src', '/media/fotos/m1.png');
    expect(within(manual).getByText('1/3')).toBeInTheDocument();
    fireEvent.click(within(manual).getByRole('button', { name: 'Foto siguiente' }));
    expect(within(manual).getByRole('img', { name: 'Foto 2 de 3 de Manual' }))
      .toHaveAttribute('src', '/media/fotos/m2.png');

    const alta = within(tarjeta).getByRole('heading', { name: 'Alta frecuencia' }).closest('.opcion-card') as HTMLElement;
    expect(within(alta).getByLabelText('Video de Alta frecuencia')).toHaveAttribute('src', 'videos/alta.mp4');
    expect(within(alta).queryByRole('img')).not.toBeInTheDocument();

    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Ver más de Facial con medios por opción' }));
    const dialog = await screen.findByRole('dialog');
    expect(within(dialog).getByLabelText('Video de Alta frecuencia')).toBeInTheDocument();
    expect(within(dialog).getByRole('img', { name: 'Foto 1 de 3 de Manual' })).toBeInTheDocument();
    expect(within(dialog).queryByLabelText('Video de Facial con medios por opción')).not.toBeInTheDocument();
  });

  it('el formulario admin permite hasta 3 fotos o un video por opción sin media general', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    renderEn('/servicios');

    fireEvent.click(await screen.findByRole('button', { name: 'Agregar servicio' }));
    const dialog = await screen.findByRole('dialog');
    fireEvent.click(within(dialog).getByRole('radio', { name: 'Servicio con opciones' }));
    fireEvent.change(within(dialog).getByLabelText('Nombre'), { target: { value: 'Facial con opciones' } });
    fireEvent.change(within(dialog).getByLabelText('Nombre de opción 1'), { target: { value: 'Manual' } });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Agregar opción' }));
    fireEvent.change(within(dialog).getByLabelText('Nombre de opción 2'), { target: { value: 'Alta frecuencia' } });
    const opcionesAdmin = dialog.querySelectorAll('.opcion-admin');
    const opcion1 = opcionesAdmin[0] as HTMLElement;
    const opcion2 = opcionesAdmin[1] as HTMLElement;

    expect(within(dialog).queryByLabelText('Fotos (opcional, hasta 10)')).not.toBeInTheDocument();
    expect(within(dialog).queryByText('Medio del servicio')).not.toBeInTheDocument();
    expect(within(opcion1).getByLabelText('Fotos (opcional, hasta 3)')).toBeInTheDocument();

    const cuatro = Array.from({ length: 4 }, (_, i) =>
      new File(['x'], `op${i}.jpg`, { type: 'image/jpeg' }));
    fireEvent.change(within(opcion1).getByLabelText('Fotos (opcional, hasta 3)'), { target: { files: cuatro } });
    expect(await within(dialog).findByText('Máximo 3 fotos por opción.')).toBeInTheDocument();
    fireEvent.click(within(dialog).getByRole('button', { name: 'Crear servicio' }));
    expect(crearServicio).not.toHaveBeenCalled();

    const tres = cuatro.slice(0, 3);
    fireEvent.change(within(opcion1).getByLabelText('Fotos (opcional, hasta 3)'), { target: { files: tres } });
    fireEvent.click(within(opcion2).getByLabelText('Video'));
    const video = new File(['x'], 'alta.mp4', { type: 'video/mp4' });
    fireEvent.change(within(opcion2).getByLabelText('Video (opcional, hasta 20 MB)'), { target: { files: [video] } });
    fireEvent.click(within(dialog).getByRole('button', { name: 'Crear servicio' }));

    await waitFor(() => expect(crearServicio).toHaveBeenCalledTimes(1));
    const payload = vi.mocked(crearServicio).mock.calls[0][0];
    expect(payload.fotos ?? []).toHaveLength(0);
    expect(payload.video ?? null).toBeNull();
    expect(payload.opciones[0].fotos).toEqual(tres);
    expect(payload.opciones[1].video).toBe(video);
  });

  it('marcar Reemplazar fotos actuales sin fotos nuevas borra las fotos del servicio común', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    vi.mocked(getAdminServicios).mockResolvedValue([servicioConFotos]);
    vi.mocked(getAdminServicio).mockResolvedValue({ ...servicioConFotos, publicaciones: [] });
    renderEn('/servicios');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Editar' }));
    const dialog = await screen.findByRole('dialog');
    await within(dialog).findByLabelText('Incluye del servicio');

    const reemplazar = within(dialog).getByLabelText('Reemplazar fotos actuales al guardar');
    expect(reemplazar).not.toBeChecked();
    fireEvent.click(reemplazar);
    expect(reemplazar).toBeChecked();
    fireEvent.click(within(dialog).getByRole('button', { name: 'Guardar cambios' }));

    await waitFor(() => expect(actualizarServicio).toHaveBeenCalledTimes(1));
    expect(vi.mocked(actualizarServicio).mock.calls[0][1]).toMatchObject({
      fotos: [],
      reemplazarFotos: true,
      opciones: [],
    });
  });

  it('al editar una opción el checkbox Reemplazar decide si se envía el nuevo medio', async () => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
    const confirmar = vi.spyOn(window, 'confirm').mockReturnValue(true);
    renderEn('/servicios');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    fireEvent.click(within(tarjeta).getByRole('button', { name: 'Editar' }));
    const dialog = await screen.findByRole('dialog');
    await within(dialog).findByLabelText('Incluye de opción 1');

    const opcion1 = dialog.querySelector('.opcion-admin') as HTMLElement;
    const fotosPrimera = [new File(['x'], 'nueva.png', { type: 'image/png' })];
    fireEvent.click(within(opcion1).getByLabelText('Fotos'));
    await waitFor(() => expect(within(opcion1).getByLabelText('Fotos')).toBeChecked());
    const reemplazar = within(opcion1).getByRole('checkbox', { name: 'Reemplazar medio de esta opción' });
    fireEvent.change(within(opcion1).getByLabelText('Fotos (opcional, hasta 3)'), { target: { files: fotosPrimera } });
    expect(within(opcion1).getByText('1/3 fotos seleccionadas')).toBeInTheDocument();
    expect(reemplazar).toBeChecked();
    fireEvent.click(reemplazar);
    expect(reemplazar).not.toBeChecked();
    fireEvent.click(within(dialog).getByRole('button', { name: 'Guardar cambios' }));

    await waitFor(() => expect(actualizarServicio).toHaveBeenCalledTimes(1));
    expect(vi.mocked(actualizarServicio).mock.calls[0][1].opciones[0]).toMatchObject({
      id: 'op-1',
      fotos: [],
      reemplazar: false,
    });

    await waitFor(() => expect(screen.queryByRole('dialog')).not.toBeInTheDocument());
    vi.mocked(actualizarServicio).mockClear();

    fireEvent.click(within((await screen.findAllByRole('article'))[0]).getByRole('button', { name: 'Editar' }));
    const dialog2 = await screen.findByRole('dialog');
    await within(dialog2).findByLabelText('Incluye de opción 1');
    const opcion1B = dialog2.querySelector('.opcion-admin') as HTMLElement;
    await waitFor(() => expect(within(opcion1B).getByLabelText('Video')).toBeChecked());
    fireEvent.click(within(opcion1B).getByLabelText('Fotos'));
    await waitFor(() => expect(within(opcion1B).getByLabelText('Fotos')).toBeChecked());
    const inputFotosB = within(opcion1B).getByLabelText('Fotos (opcional, hasta 3)');
    const reemplazarB = within(opcion1B).getByRole('checkbox', { name: 'Reemplazar medio de esta opción' });
    const fotosSegunda = [new File(['y'], 'segunda.png', { type: 'image/png' })];
    fireEvent.change(inputFotosB, { target: { files: fotosSegunda } });
    expect(within(opcion1B).getByText('1/3 fotos seleccionadas')).toBeInTheDocument();
    expect(reemplazarB).toBeChecked();
    fireEvent.click(within(dialog2).getByRole('button', { name: 'Guardar cambios' }));
    await waitFor(() => expect(actualizarServicio).toHaveBeenCalledTimes(1));
    expect(vi.mocked(actualizarServicio).mock.calls[0][1].opciones[0]).toMatchObject({
      id: 'op-1',
      fotos: fotosSegunda,
      video: null,
      reemplazar: true,
    });
    confirmar.mockRestore();
  });

  it('el servicio común conserva su video y su bloque Incluye', async () => {
    vi.mocked(getServicios).mockResolvedValue([servicioComunConVideo]);
    renderEn('/servicios');

    const tarjeta = (await screen.findAllByRole('article'))[0];
    expect(within(tarjeta).getByLabelText('Video de Facial en video'))
      .toHaveAttribute('src', 'videos/comun.mp4');
    expect(within(tarjeta).getByRole('heading', { name: 'Incluye' })).toBeInTheDocument();
    expect(within(tarjeta).getByText('Limpieza')).toBeInTheDocument();
    expect(within(tarjeta).queryByRole('heading', { name: 'Opciones' })).not.toBeInTheDocument();
  });
});
