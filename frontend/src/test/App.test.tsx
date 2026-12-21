import { beforeEach, describe, expect, it, vi } from 'vitest';
import { cleanup, fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { MemoryRouter, useLocation } from 'react-router-dom';
import App from '../App';
import {
  crearResena,
  editarResena,
  eliminarResena,
  getAdminSesion,
  getResenas,
  getServicio,
  getServicios,
} from '../api/client';
import type { Resena, ResenaCreada, ServicioDetalle, ServicioResumen } from '../api/types';

vi.mock('../api/client', () => ({
  getServicios: vi.fn(),
  getResenas: vi.fn(),
  getServicio: vi.fn(),
  getAdminSesion: vi.fn(),
  crearResena: vi.fn(),
  editarResena: vi.fn(),
  eliminarResena: vi.fn(),
}));

const serviciosVacios: ServicioResumen[] = [];

const servicioCompleto = {
  id: 'serv-1',
  nombre: 'Facial completo',
  descripcion: 'Ritual completo',
  incluye: 'Limpieza\nHidratación\nMascarilla',
  precio: 25,
  imagenUrl: null,
  videoUrl: 'videos/facial.mp4',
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

const serviciosConDatos: ServicioResumen[] = [servicioCompleto, servicioSinPrecio];

const servicioConFotos: ServicioResumen = {
  ...servicioCompleto,
  id: 'serv-3',
  nombre: 'Facial con fotos',
  imagenUrl: '/media/fotos/1.png',
  videoUrl: null,
  fotoUrls: ['/media/fotos/1.png', '/media/fotos/2.png'],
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
  vi.mocked(crearResena).mockResolvedValue(resenaCreada);
  vi.mocked(editarResena).mockResolvedValue(resena);
  vi.mocked(eliminarResena).mockResolvedValue(undefined);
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

  it('muestra carrusel de fotos del servicio cuando no tiene video', async () => {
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

  it('muestra nombre y apellidos juntos y el carrusel avanza por tarjeta', async () => {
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

  it('no muestra controles de carrusel cuando la reseña tiene una sola foto', async () => {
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
});
