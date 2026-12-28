import { beforeEach, describe, expect, it, vi } from 'vitest';
import { cleanup, fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import App from '../App';
import {
  actualizarResultado,
  crearResultado,
  desactivarResultado,
  getAdminResultado,
  getAdminResultados,
  getAdminSesion,
  getResenas,
  getResultado,
  getResultados,
  getServicios,
} from '../api/client';
import type { ResultadoCaso } from '../api/types';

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
  desactivarServicio: vi.fn(),
  crearResena: vi.fn(),
  editarResena: vi.fn(),
  eliminarResena: vi.fn(),
  getResultados: vi.fn(),
  getResultado: vi.fn(),
  getAdminResultados: vi.fn(),
  getAdminResultado: vi.fn(),
  crearResultado: vi.fn(),
  actualizarResultado: vi.fn(),
  desactivarResultado: vi.fn(),
}));

const caso: ResultadoCaso = {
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

const renderEn = (ruta: string) => render(
  <MemoryRouter initialEntries={[ruta]}>
    <App />
  </MemoryRouter>,
);

const archivo = (nombre: string) => new File(['contenido'], nombre, { type: 'image/png' });

beforeEach(() => {
  cleanup();
  vi.clearAllMocks();
  Object.defineProperty(URL, 'createObjectURL', { value: vi.fn(() => 'blob:preview'), configurable: true });
  Object.defineProperty(URL, 'revokeObjectURL', { value: vi.fn(), configurable: true });
  vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: false });
  vi.mocked(getServicios).mockResolvedValue([]);
  vi.mocked(getResenas).mockResolvedValue([]);
  vi.mocked(getResultados).mockResolvedValue([caso]);
  vi.mocked(getResultado).mockResolvedValue(caso);
  vi.mocked(getAdminResultados).mockResolvedValue([caso]);
  vi.mocked(getAdminResultado).mockResolvedValue(caso);
  vi.mocked(crearResultado).mockResolvedValue(caso);
  vi.mocked(actualizarResultado).mockResolvedValue(caso);
  vi.mocked(desactivarResultado).mockResolvedValue(undefined);
});

describe('sección pública de Resultados', () => {
  it('navega desde el menú, carga casos activos y no muestra acciones de administración', async () => {
    renderEn('/');

    const menu = screen.getByRole('navigation', { name: 'Navegación principal' });
    fireEvent.click(within(menu).getByRole('link', { name: 'Resultados' }));

    expect(await screen.findByRole('heading', { name: 'Resultados' })).toBeInTheDocument();
    expect(within(menu).getByRole('link', { name: 'Resultados' })).toHaveAttribute('aria-current', 'page');
    expect(getResultados).toHaveBeenCalledTimes(1);
    expect(getAdminResultados).not.toHaveBeenCalled();
    expect(await screen.findByText('Llegó con brotes inflamados')).toBeInTheDocument();
    expect(screen.getByText('2 sesiones')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Agregar caso' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Desactivar' })).not.toBeInTheDocument();
    expect(screen.queryByText(/Ana|Ruiz/)).not.toBeInTheDocument();
  });

  it('muestra el detalle con Antes y cada sesión en orden, sin nombre de clienta', async () => {
    renderEn('/resultados');

    fireEvent.click(await screen.findByRole('button', { name: 'Ver evolución' }));
    const dialog = await screen.findByRole('dialog');
    expect(getResultado).toHaveBeenCalledWith('caso-1');
    expect(getAdminResultado).not.toHaveBeenCalled();
    expect(within(dialog).getByText('Antes')).toBeInTheDocument();
    expect(within(dialog).getByText('Llegó con brotes inflamados')).toBeInTheDocument();
    expect(within(dialog).getByText('Sesión 1')).toBeInTheDocument();
    expect(within(dialog).getByText('Limpieza profunda y calmante')).toBeInTheDocument();
    expect(within(dialog).getByText('Sesión 2')).toBeInTheDocument();
    expect(within(dialog).getByText('Mascarilla calmante')).toBeInTheDocument();
    expect(within(dialog).getByAltText('Foto de antes')).toHaveAttribute('src', '/media/fotos/antes.png');
    expect(within(dialog).queryByRole('button', { name: 'Editar' })).not.toBeInTheDocument();
  });

  it('muestra estado vacío y oculta títulos personales cuando la historia no tiene título', async () => {
    vi.mocked(getResultados).mockResolvedValue([{ ...caso, titulo: null, sesiones: [] }]);
    renderEn('/resultados');

    await screen.findByText('Llegó con brotes inflamados');
    expect(screen.queryByText('Acné activo')).not.toBeInTheDocument();
    expect(screen.getByText('0 sesiones')).toBeInTheDocument();
    expect(screen.queryByText('Evolución')).not.toBeInTheDocument();

    vi.mocked(getResultados).mockResolvedValue([]);
    cleanup();
    renderEn('/resultados');
    expect(await screen.findByText(/Las historias de resultados aparecerán aquí/)).toBeInTheDocument();
  });

  it('muestra error y permite reintentar la carga', async () => {
    vi.mocked(getResultados)
      .mockRejectedValueOnce(new Error('No se pudieron cargar los resultados'))
      .mockResolvedValueOnce([caso]);
    renderEn('/resultados');

    expect(await screen.findByText('No se pudieron cargar los resultados')).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'Reintentar' }));
    expect(await screen.findByText('Llegó con brotes inflamados')).toBeInTheDocument();
  });
});

describe('gestión admin de Resultados', () => {
  beforeEach(() => {
    vi.mocked(getAdminSesion).mockResolvedValue({ autenticada: true });
  });

  it('muestra barra de administración y usa el listado admin', async () => {
    renderEn('/resultados');

    expect(await screen.findByRole('button', { name: 'Agregar caso' })).toBeInTheDocument();
    expect(getAdminResultados).toHaveBeenCalledTimes(1);
    expect(screen.getAllByRole('button', { name: 'Editar' })).toHaveLength(1);
    expect(screen.getAllByRole('button', { name: 'Desactivar' })).toHaveLength(1);
  });

  it('crea un caso con antes, dos sesiones y fotos en orden', async () => {
    renderEn('/resultados');
    fireEvent.click(await screen.findByRole('button', { name: 'Agregar caso' }));
    const dialog = await screen.findByRole('dialog');

    fireEvent.click(within(dialog).getByRole('button', { name: 'Crear caso' }));
    expect(within(dialog).getByText('El comentario de antes es obligatorio.')).toBeInTheDocument();

    fireEvent.change(within(dialog).getByLabelText('Título (opcional)'), { target: { value: 'Acné activo' } });
    fireEvent.change(within(dialog).getByLabelText('Comentario de antes'), {
      target: { value: 'Llegó con brotes inflamados' },
    });
    const antes = archivo('antes.png');
    fireEvent.change(within(dialog).getByLabelText('Foto de antes'), { target: { files: [antes] } });

    fireEvent.click(within(dialog).getByRole('button', { name: 'Agregar sesión' }));
    fireEvent.change(within(dialog).getByLabelText('Explicación de la sesión 1'), {
      target: { value: 'Limpieza profunda' },
    });
    const s1 = archivo('s1.png');
    fireEvent.change(within(dialog).getByLabelText('Foto de la sesión 1'), { target: { files: [s1] } });

    fireEvent.click(within(dialog).getByRole('button', { name: 'Agregar sesión' }));
    fireEvent.change(within(dialog).getByLabelText('Explicación de la sesión 2'), {
      target: { value: 'Mascarilla calmante' },
    });
    const s2 = archivo('s2.png');
    fireEvent.change(within(dialog).getByLabelText('Foto de la sesión 2'), { target: { files: [s2] } });

    fireEvent.click(within(dialog).getByRole('button', { name: 'Crear caso' }));
    await waitFor(() => expect(crearResultado).toHaveBeenCalledTimes(1));
    expect(crearResultado).toHaveBeenCalledWith(expect.objectContaining({
      titulo: 'Acné activo',
      comentarioAntes: 'Llegó con brotes inflamados',
      fotoAntes: antes,
      fotosSesiones: [s1, s2],
      sesiones: [
        { id: null, descripcion: 'Limpieza profunda', nuevaFoto: true },
        { id: null, descripcion: 'Mascarilla calmante', nuevaFoto: true },
      ],
    }));
  });

  it('limita el formulario a 10 sesiones', async () => {
    renderEn('/resultados');
    fireEvent.click(await screen.findByRole('button', { name: 'Agregar caso' }));
    const dialog = await screen.findByRole('dialog');

    for (let i = 0; i < 10; i++) {
      fireEvent.click(within(dialog).getByRole('button', { name: 'Agregar sesión' }));
    }
    expect(within(dialog).getByText('Sesión 10')).toBeInTheDocument();
    expect(within(dialog).getByRole('button', { name: 'Agregar sesión' })).toBeDisabled();
    expect(within(dialog).getByText('Máximo 10 sesiones por caso.')).toBeInTheDocument();
  });

  it('edita conservando fotos, reordenando, quitando y reemplazando según corresponda', async () => {
    renderEn('/resultados');
    fireEvent.click((await screen.findAllByRole('button', { name: 'Editar' }))[0]);
    const dialog = await screen.findByRole('dialog');
    await within(dialog).findByText('Sesión 1');
    expect(getAdminResultado).toHaveBeenCalledWith('caso-1');

    fireEvent.click(within(dialog).getByRole('button', { name: 'Bajar sesión 1' }));
    expect(within(dialog).getAllByText(/^Sesión \d/).map((n) => n.textContent)).toEqual(['Sesión 1', 'Sesión 2']);
    expect((within(dialog).getByLabelText('Explicación de la sesión 1') as HTMLTextAreaElement).value)
      .toBe('Mascarilla calmante');

    fireEvent.click(within(dialog).getAllByRole('button', { name: 'Quitar sesión' })[1]);
    expect(within(dialog).queryByText('Sesión 2')).not.toBeInTheDocument();

    fireEvent.click(within(dialog).getByLabelText('Reemplazar foto de la sesión 1'));
    const nueva = archivo('nueva-s2.png');
    fireEvent.change(within(dialog).getByLabelText('Foto de la sesión 1'), { target: { files: [nueva] } });

    fireEvent.click(within(dialog).getByRole('button', { name: 'Guardar cambios' }));
    await waitFor(() => expect(actualizarResultado).toHaveBeenCalledTimes(1));
    expect(actualizarResultado).toHaveBeenCalledWith('caso-1', expect.objectContaining({
      fotoAntes: null,
      fotosSesiones: [nueva],
      sesiones: [{ id: 'ses-2', descripcion: 'Mascarilla calmante', nuevaFoto: true }],
    }));
  });

  it('desactiva un caso solo al confirmar', async () => {
    const confirmar = vi.spyOn(window, 'confirm').mockReturnValue(false);
    renderEn('/resultados');
    fireEvent.click((await screen.findAllByRole('button', { name: 'Desactivar' }))[0]);
    expect(confirmar).toHaveBeenCalledTimes(1);
    expect(desactivarResultado).not.toHaveBeenCalled();

    confirmar.mockReturnValue(true);
    fireEvent.click(screen.getByRole('button', { name: 'Desactivar' }));
    await waitFor(() => expect(desactivarResultado).toHaveBeenCalledWith('caso-1'));
    confirmar.mockRestore();
  });
});
