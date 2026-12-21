import { beforeEach, describe, expect, it, vi } from 'vitest';
import {
  ApiError,
  actualizarServicio,
  cerrarSesion,
  crearResena,
  crearServicio,
  getServicios,
} from '../api/client';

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

  it('envía CSRF al cerrar sesión y maneja 204', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'abc123' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(null, { status: 204 }));
    vi.stubGlobal('fetch', fetchMock);

    await expect(cerrarSesion()).resolves.toBeUndefined();
    expect(fetchMock.mock.calls[0][0]).toBe('/api/csrf');
    expect(fetchMock.mock.calls[1][0]).toBe('/salir');
    expect(fetchMock.mock.calls[1][1]).toMatchObject({
      method: 'POST',
      credentials: 'same-origin',
      headers: { 'X-XSRF-TOKEN': 'abc123' },
    });
  });

  it('envía servicios admin como multipart con CSRF', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'abc123' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ id: 'serv-1' }), { status: 201 }));
    vi.stubGlobal('fetch', fetchMock);
    const foto = new File(['x'], 'foto.jpg', { type: 'image/jpeg' });

    await crearServicio({
      nombre: 'Facial nuevo',
      precio: 30,
      orden: 1,
      activo: true,
      opciones: [{ nombre: 'Manual', activo: true }],
      fotos: [foto],
    });

    expect(fetchMock.mock.calls[0][0]).toBe('/api/csrf');
    expect(fetchMock.mock.calls[1][0]).toBe('/api/servicios');
    expect(fetchMock.mock.calls[1][1]).toMatchObject({
      method: 'POST',
      credentials: 'same-origin',
      headers: { 'X-XSRF-TOKEN': 'abc123' },
    });
    const cuerpo = fetchMock.mock.calls[1][1].body as FormData;
    expect(cuerpo.getAll('fotos')).toHaveLength(1);
    const datos = JSON.parse(await (cuerpo.get('datos') as Blob).text());
    expect(datos).toMatchObject({ nombre: 'Facial nuevo', opciones: [{ nombre: 'Manual' }] });
  });

  it('envía el id de las opciones existentes al crear y al actualizar', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'abc123' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ id: 'serv-1' }), { status: 201 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'abc123' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ id: 'serv-1' }), { status: 200 }));
    vi.stubGlobal('fetch', fetchMock);

    await crearServicio({
      nombre: 'Facial con opciones',
      precio: null,
      orden: 0,
      activo: true,
      opciones: [{ id: 'op-1', nombre: 'Manual', activo: true }],
    });
    await actualizarServicio('serv-1', {
      nombre: 'Facial con opciones',
      precio: null,
      orden: 0,
      activo: true,
      opciones: [
        { id: 'op-1', nombre: 'Manual editado', activo: false },
        { nombre: 'Nueva', activo: true },
      ],
    });

    const crearDatos = JSON.parse(
      await ((fetchMock.mock.calls[1][1].body as FormData).get('datos') as Blob).text(),
    );
    const editarDatos = JSON.parse(
      await ((fetchMock.mock.calls[3][1].body as FormData).get('datos') as Blob).text(),
    );
    expect(crearDatos.opciones).toEqual([{ id: 'op-1', nombre: 'Manual', activo: true }]);
    expect(editarDatos.opciones).toEqual([
      { id: 'op-1', nombre: 'Manual editado', activo: false },
      { nombre: 'Nueva', activo: true },
    ]);
  });
});
