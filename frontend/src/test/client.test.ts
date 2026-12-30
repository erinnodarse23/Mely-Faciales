import { beforeEach, describe, expect, it, vi } from 'vitest';
import {
  ApiError,
  actualizarResultado,
  actualizarServicio,
  cerrarSesion,
  crearResena,
  crearResultado,
  crearServicio,
  eliminarResultado,
  getAdminResultado,
  getAdminResultados,
  getResultado,
  getResultados,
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

  it('envía servicios admin como multipart con CSRF y media general solo en servicios comunes', async () => {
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
      opciones: [],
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
    expect(cuerpo.getAll('fotos')).toEqual([foto]);
    const datos = JSON.parse(await (cuerpo.get('datos') as Blob).text());
    expect(datos).toMatchObject({ nombre: 'Facial nuevo', opciones: [] });
  });

  it('envía fotos y video por opción indexados según datos.opciones', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'abc123' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ id: 'serv-1' }), { status: 201 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'abc123' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ id: 'serv-1' }), { status: 200 }));
    vi.stubGlobal('fetch', fetchMock);
    const f1 = new File(['1'], '1.jpg', { type: 'image/jpeg' });
    const f2 = new File(['2'], '2.jpg', { type: 'image/jpeg' });
    const video = new File(['v'], 'manual.mp4', { type: 'video/mp4' });

    await crearServicio({
      nombre: 'Facial con opciones',
      precio: null,
      orden: 0,
      activo: true,
      opciones: [
        { nombre: 'Manual', activo: true, fotos: [f1, f2] },
        { nombre: 'Alta frecuencia', activo: true, video },
      ],
      video: new File(['x'], 'general.mp4', { type: 'video/mp4' }),
    });
    await actualizarServicio('serv-1', {
      nombre: 'Facial con opciones',
      precio: null,
      orden: 0,
      activo: true,
      opciones: [
        { id: 'op-1', nombre: 'Manual', activo: true, video, reemplazar: true },
      ],
    });

    const crear = fetchMock.mock.calls[1][1].body as FormData;
    expect(crear.getAll('opcion-0-fotos')).toEqual([f1, f2]);
    expect(crear.get('opcion-1-video')).toBe(video);
    expect(crear.get('video')).toBeNull();
    expect(crear.get('fotos')).toBeNull();
    expect(JSON.parse(await (crear.get('datos') as Blob).text()).opciones).toEqual([
      { nombre: 'Manual', activo: true },
      { nombre: 'Alta frecuencia', activo: true },
    ]);

    const editar = fetchMock.mock.calls[3][1].body as FormData;
    expect(editar.get('opcion-0-video')).toBe(video);
    expect(editar.get('opcion-0-reemplazar')).toBe('true');
    expect(JSON.parse(await (editar.get('datos') as Blob).text()).opciones).toEqual([
      { id: 'op-1', nombre: 'Manual', activo: true },
    ]);
  });

  it('envía reemplazar solo en servicios comunes cuando reemplazarFotos es true', async () => {
    const fetchMock = vi.fn().mockImplementation(() =>
      Promise.resolve(new Response(JSON.stringify({ id: 'serv-1' }), { status: 200 })));
    vi.stubGlobal('fetch', fetchMock);
    const base = { nombre: 'Facial común', precio: null, orden: 0, activo: true, opciones: [] };

    await actualizarServicio('serv-1', { ...base, fotos: [], reemplazarFotos: true });
    await actualizarServicio('serv-1', { ...base, fotos: [], reemplazarFotos: false });
    await actualizarServicio('serv-1', {
      ...base,
      opciones: [{ id: 'op-1', nombre: 'Manual', activo: true, reemplazar: true }],
      reemplazarFotos: true,
    });

    const conReemplazar = fetchMock.mock.calls[1][1].body as FormData;
    expect(conReemplazar.get('reemplazar')).toBe('true');
    expect(conReemplazar.getAll('fotos')).toEqual([]);

    const sinReemplazar = fetchMock.mock.calls[3][1].body as FormData;
    expect(sinReemplazar.get('reemplazar')).toBeNull();

    const conOpciones = fetchMock.mock.calls[5][1].body as FormData;
    expect(conOpciones.get('reemplazar')).toBeNull();
    expect(conOpciones.get('opcion-0-reemplazar')).toBe('true');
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

  it('consulta resultados públicos y admin en las rutas esperadas', async () => {
    const fetchMock = vi.fn().mockImplementation(() =>
      Promise.resolve(new Response(JSON.stringify([]), { status: 200 })));
    vi.stubGlobal('fetch', fetchMock);

    await getResultados();
    await getResultado('caso-1');
    await getAdminResultados();
    await getAdminResultado('caso-1');

    expect(fetchMock.mock.calls.map((c) => c[0])).toEqual([
      '/api/resultados',
      '/api/resultados/caso-1',
      '/api/admin/resultados',
      '/api/admin/resultados/caso-1',
    ]);
    expect(fetchMock.mock.calls[2][1]).toMatchObject({ credentials: 'same-origin' });
  });

  it('envía casos de resultados como multipart con CSRF y fotos repetidas', async () => {
    const fetchMock = vi.fn()
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'abc123' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ id: 'caso-1' }), { status: 201 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'abc123' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ id: 'caso-1' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify({ token: 'abc123' }), { status: 200 }))
      .mockResolvedValueOnce(new Response(null, { status: 204 }));
    vi.stubGlobal('fetch', fetchMock);
    const antes = new File(['a'], 'antes.jpg', { type: 'image/jpeg' });
    const s1 = new File(['1'], 's1.jpg', { type: 'image/jpeg' });
    const s2 = new File(['2'], 's2.jpg', { type: 'image/jpeg' });

    await crearResultado({
      titulo: null,
      comentarioAntes: 'Llegó con brotes',
      orden: 0,
      activo: true,
      sesiones: [
        { id: null, descripcion: 'Limpieza', nuevaFoto: true },
        { id: null, descripcion: 'Calmante', nuevaFoto: true },
      ],
      fotoAntes: antes,
      fotosSesiones: [s1, s2],
    });

    expect(fetchMock.mock.calls[1][0]).toBe('/api/resultados');
    expect(fetchMock.mock.calls[1][1]).toMatchObject({
      method: 'POST',
      credentials: 'same-origin',
      headers: { 'X-XSRF-TOKEN': 'abc123' },
    });
    const crearCuerpo = fetchMock.mock.calls[1][1].body as FormData;
    expect(crearCuerpo.get('fotoAntes')).toBe(antes);
    expect(crearCuerpo.getAll('fotosSesiones')).toEqual([s1, s2]);
    expect(JSON.parse(await (crearCuerpo.get('datos') as Blob).text())).toMatchObject({
      titulo: null,
      comentarioAntes: 'Llegó con brotes',
      sesiones: [
        { id: null, descripcion: 'Limpieza', nuevaFoto: true },
        { id: null, descripcion: 'Calmante', nuevaFoto: true },
      ],
    });

    await actualizarResultado('caso-1', {
      titulo: 'Evolución',
      comentarioAntes: 'Llegó con brotes',
      sesiones: [
        { id: 'ses-2', descripcion: 'Calmante', nuevaFoto: false },
        { id: 'ses-1', descripcion: 'Limpieza', nuevaFoto: true },
      ],
      fotosSesiones: [s1],
    });

    expect(fetchMock.mock.calls[3][0]).toBe('/api/resultados/caso-1');
    expect(fetchMock.mock.calls[3][1]).toMatchObject({
      method: 'PUT',
      headers: { 'X-XSRF-TOKEN': 'abc123' },
    });
    const editarCuerpo = fetchMock.mock.calls[3][1].body as FormData;
    expect(editarCuerpo.get('fotoAntes')).toBeNull();
    expect(editarCuerpo.getAll('fotosSesiones')).toEqual([s1]);
    expect(JSON.parse(await (editarCuerpo.get('datos') as Blob).text()).sesiones).toEqual([
      { id: 'ses-2', descripcion: 'Calmante', nuevaFoto: false },
      { id: 'ses-1', descripcion: 'Limpieza', nuevaFoto: true },
    ]);

    await eliminarResultado('caso-1');
    expect(fetchMock.mock.calls[5][0]).toBe('/api/resultados/caso-1');
    expect(fetchMock.mock.calls[5][1]).toMatchObject({
      method: 'DELETE',
      credentials: 'same-origin',
      headers: { 'X-XSRF-TOKEN': 'abc123' },
    });
  });
});
