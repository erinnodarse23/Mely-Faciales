import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiError, crearResena, getServicios } from '../api/client';

describe('cliente API', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    document.cookie = 'XSRF-TOKEN=; Max-Age=0';
  });

  it('parsea errores JSON con mensaje y campos', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(
      JSON.stringify({ mensaje: 'Datos inválidos', campos: { comentario: 'Muy corto' } }),
      { status: 400, headers: { 'Content-Type': 'application/json' } },
    )));
    await expect(getServicios()).rejects.toMatchObject({
      status: 400,
      message: 'Datos inválidos',
      campos: { comentario: 'Muy corto' },
    } satisfies Partial<ApiError>);
  });

  it('pide CSRF y envía la cabecera al publicar una reseña', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'abc123' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ id: 'r1' }), { status: 201 }));
    vi.stubGlobal('fetch', fetchMock);
    const foto = new File(['x'], 'foto.jpg', { type: 'image/jpeg' });
    await crearResena({
      nombreClienta: 'Ana',
      apellidoCliente: 'Ruiz',
      servicioIds: ['serv-1', 'serv-2'],
      opcionIds: ['op-1'],
      valoracion: 5,
      comentario: 'Excelente',
      honeypot: '',
      fotos: [foto],
    });
    expect(fetchMock).toHaveBeenCalledTimes(2);
    expect(fetchMock.mock.calls[0][0]).toBe('/api/csrf');
    expect(fetchMock.mock.calls[1][0]).toBe('/api/resenas');
    expect(fetchMock.mock.calls[1][1]).toMatchObject({ method: 'POST', headers: { 'X-XSRF-TOKEN': 'abc123' } });
    const cuerpo = fetchMock.mock.calls[1][1].body as FormData;
    expect(cuerpo.getAll('fotos')).toHaveLength(1);
    expect(cuerpo.getAll('foto')).toHaveLength(0);
    const datos = JSON.parse(await (cuerpo.get('datos') as Blob).text());
    expect(datos).toMatchObject({
      servicioIds: ['serv-1', 'serv-2'],
      opcionIds: ['op-1'],
    });
  });
});
