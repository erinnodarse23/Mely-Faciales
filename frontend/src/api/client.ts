import type {
  ApiErrorBody,
  Resena,
  ResenaCreada,
  ResultadoCaso,
  SesionAdmin,
  ServicioDetalle,
  ServicioResumen,
} from './types';

export class ApiError extends Error {
  status: number;
  campos?: Record<string, string>;

  constructor(status: number, mensaje: string, campos?: Record<string, string>) {
    super(mensaje);
    this.name = 'ApiError';
    this.status = status;
    this.campos = campos;
  }
}

async function parseJson<T>(response: Response): Promise<T> {
  const text = await response.text();
  if (!text) {
    if (!response.ok) throw new ApiError(response.status, 'Ocurrió un error inesperado.');
    return undefined as T;
  }
  try {
    return JSON.parse(text) as T;
  } catch {
    if (!response.ok) throw new ApiError(response.status, 'Ocurrió un error inesperado.');
    throw new ApiError(response.status, 'La respuesta del servidor no es válida.');
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  let response: Response;
  try {
    response = await fetch(path, {
      headers: { Accept: 'application/json', ...(init?.headers ?? {}) },
      ...init,
    });
  } catch {
    throw new ApiError(0, 'No se pudo conectar con el servidor. Revisa tu conexión e inténtalo de nuevo.');
  }
  if (!response.ok) {
    const body = (await parseJson<ApiErrorBody>(response).catch(() => ({}))) as ApiErrorBody;
    throw new ApiError(response.status, body.mensaje || 'Ocurrió un error inesperado.', body.campos);
  }
  if (response.status === 204) return undefined as T;
  return parseJson<T>(response);
}

export const getServicios = (): Promise<ServicioResumen[]> => request<ServicioResumen[]>('/api/servicios');

export const getServicio = (id: string): Promise<ServicioDetalle> =>
  request<ServicioDetalle>(`/api/servicios/${encodeURIComponent(id)}`);

export const getResenas = (): Promise<Resena[]> => request<Resena[]>('/api/resenas');

function readCookie(name: string): string | null {
  const match = document.cookie.match(new RegExp(`(?:^|; )${name}=([^;]*)`));
  return match ? decodeURIComponent(match[1]) : null;
}

async function csrfToken(): Promise<string> {
  const data = await request<{ token: string }>('/api/csrf', { credentials: 'same-origin' });
  return data.token || readCookie('XSRF-TOKEN') || '';
}

export interface CrearResenaPayload {
  nombreClienta: string;
  apellidoCliente: string;
  servicioIds: string[];
  opcionIds: string[];
  valoracion: number;
  comentario: string;
  honeypot: string;
  fotos: File[];
}

export async function crearResena(payload: CrearResenaPayload): Promise<ResenaCreada> {
  const token = await csrfToken();
  const form = new FormData();
  const datos = {
    nombreClienta: payload.nombreClienta,
    apellidoCliente: payload.apellidoCliente,
    servicioIds: payload.servicioIds,
    opcionIds: payload.opcionIds,
    valoracion: payload.valoracion,
    comentario: payload.comentario,
    honeypot: payload.honeypot,
  };
  form.append('datos', new Blob([JSON.stringify(datos)], { type: 'application/json' }));
  payload.fotos.forEach((foto) => form.append('fotos', foto));

  return request<ResenaCreada>('/api/resenas', {
    method: 'POST',
    credentials: 'same-origin',
    headers: { 'X-XSRF-TOKEN': token },
    body: form,
  });
}

export interface EditarResenaPayload extends Omit<CrearResenaPayload, 'honeypot'> {
  id: string;
  tokenEdicion: string;
  reemplazarFotos: boolean;
}

export async function editarResena(payload: EditarResenaPayload): Promise<Resena> {
  const token = await csrfToken();
  const form = new FormData();
  const datos = {
    nombreClienta: payload.nombreClienta,
    apellidoCliente: payload.apellidoCliente,
    servicioIds: payload.servicioIds,
    opcionIds: payload.opcionIds,
    valoracion: payload.valoracion,
    comentario: payload.comentario,
    tokenEdicion: payload.tokenEdicion,
    reemplazarFotos: payload.reemplazarFotos,
  };
  form.append('datos', new Blob([JSON.stringify(datos)], { type: 'application/json' }));
  payload.fotos.forEach((foto) => form.append('fotos', foto));

  return request<Resena>(`/api/resenas/${encodeURIComponent(payload.id)}`, {
    method: 'PUT',
    credentials: 'same-origin',
    headers: { 'X-XSRF-TOKEN': token },
    body: form,
  });
}

export async function eliminarResena(id: string): Promise<void> {
  const token = await csrfToken();
  await request<void>(`/api/resenas/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    credentials: 'same-origin',
    headers: { 'X-XSRF-TOKEN': token },
  });
}

export const getAdminServicios = (): Promise<ServicioResumen[]> =>
  request<ServicioResumen[]>('/api/admin/servicios', { credentials: 'same-origin' });

export const getAdminServicio = (id: string): Promise<ServicioDetalle> =>
  request<ServicioDetalle>(`/api/admin/servicios/${encodeURIComponent(id)}`, { credentials: 'same-origin' });

export interface ServicioOpcionPayload {
  id?: string;
  nombre: string;
  descripcion?: string | null;
  incluye?: string | null;
  orden?: number;
  activo: boolean;
  fotos?: File[];
  video?: File | null;
  reemplazar?: boolean;
}

export interface ServicioPayload {
  nombre: string;
  descripcion?: string | null;
  incluye?: string | null;
  precio: number | null;
  orden: number;
  activo: boolean;
  opciones: ServicioOpcionPayload[];
  imagen?: File | null;
  video?: File | null;
  fotos?: File[];
  reemplazarFotos?: boolean;
}

function appendServicioForm(form: FormData, payload: ServicioPayload): void {
  const datos = {
    nombre: payload.nombre,
    descripcion: payload.descripcion ?? null,
    incluye: payload.incluye ?? null,
    precio: payload.precio,
    orden: payload.orden,
    activo: payload.activo,
    opciones: payload.opciones.map(({ fotos: _fotos, video: _video, reemplazar: _reemplazar, ...rest }) => rest),
  };
  form.append('datos', new Blob([JSON.stringify(datos)], { type: 'application/json' }));
  const conOpciones = payload.opciones.some((o) => o.activo);
  if (!conOpciones) {
    if (payload.imagen) form.append('imagen', payload.imagen);
    if (payload.video) form.append('video', payload.video);
    if (payload.fotos?.length) {
      payload.fotos.forEach((foto) => form.append('fotos', foto));
    }
    if (payload.reemplazarFotos === true) form.append('reemplazar', 'true');
    return;
  }
  payload.opciones.forEach((opcion, i) => {
    const prefijo = `opcion-${i}-`;
    opcion.fotos?.forEach((foto) => form.append(`${prefijo}fotos`, foto));
    if (opcion.video) form.append(`${prefijo}video`, opcion.video);
    if (opcion.reemplazar) form.append(`${prefijo}reemplazar`, 'true');
  });
}

export async function crearServicio(payload: ServicioPayload): Promise<ServicioDetalle> {
  const token = await csrfToken();
  const form = new FormData();
  appendServicioForm(form, payload);
  return request<ServicioDetalle>('/api/servicios', {
    method: 'POST',
    credentials: 'same-origin',
    headers: { 'X-XSRF-TOKEN': token },
    body: form,
  });
}

export async function actualizarServicio(id: string, payload: ServicioPayload): Promise<ServicioDetalle> {
  const token = await csrfToken();
  const form = new FormData();
  appendServicioForm(form, payload);
  return request<ServicioDetalle>(`/api/servicios/${encodeURIComponent(id)}`, {
    method: 'PUT',
    credentials: 'same-origin',
    headers: { 'X-XSRF-TOKEN': token },
    body: form,
  });
}

export async function eliminarServicio(id: string): Promise<void> {
  const token = await csrfToken();
  await request<void>(`/api/servicios/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    credentials: 'same-origin',
    headers: { 'X-XSRF-TOKEN': token },
  });
}

export const getResultados = (): Promise<ResultadoCaso[]> => request<ResultadoCaso[]>('/api/resultados');

export const getResultado = (id: string): Promise<ResultadoCaso> =>
  request<ResultadoCaso>(`/api/resultados/${encodeURIComponent(id)}`);

export const getAdminResultados = (): Promise<ResultadoCaso[]> =>
  request<ResultadoCaso[]>('/api/admin/resultados', { credentials: 'same-origin' });

export const getAdminResultado = (id: string): Promise<ResultadoCaso> =>
  request<ResultadoCaso>(`/api/admin/resultados/${encodeURIComponent(id)}`, { credentials: 'same-origin' });

export interface ResultadoSesionPayload {
  id: string | null;
  descripcion: string;
  nuevaFoto: boolean;
}

export interface ResultadoPayload {
  titulo: string | null;
  comentarioAntes: string;
  orden?: number;
  activo?: boolean;
  sesiones: ResultadoSesionPayload[];
  fotoAntes?: File | null;
  fotosSesiones?: File[];
}

function appendResultadoForm(form: FormData, payload: ResultadoPayload): void {
  const datos = {
    titulo: payload.titulo ?? null,
    comentarioAntes: payload.comentarioAntes,
    orden: payload.orden ?? 0,
    activo: payload.activo ?? true,
    sesiones: payload.sesiones,
  };
  form.append('datos', new Blob([JSON.stringify(datos)], { type: 'application/json' }));
  if (payload.fotoAntes) form.append('fotoAntes', payload.fotoAntes);
  if (payload.fotosSesiones?.length) {
    payload.fotosSesiones.forEach((foto) => form.append('fotosSesiones', foto));
  }
}

export async function crearResultado(payload: ResultadoPayload): Promise<ResultadoCaso> {
  const token = await csrfToken();
  const form = new FormData();
  appendResultadoForm(form, payload);
  return request<ResultadoCaso>('/api/resultados', {
    method: 'POST',
    credentials: 'same-origin',
    headers: { 'X-XSRF-TOKEN': token },
    body: form,
  });
}

export async function actualizarResultado(id: string, payload: ResultadoPayload): Promise<ResultadoCaso> {
  const token = await csrfToken();
  const form = new FormData();
  appendResultadoForm(form, payload);
  return request<ResultadoCaso>(`/api/resultados/${encodeURIComponent(id)}`, {
    method: 'PUT',
    credentials: 'same-origin',
    headers: { 'X-XSRF-TOKEN': token },
    body: form,
  });
}

export async function eliminarResultado(id: string): Promise<void> {
  const token = await csrfToken();
  await request<void>(`/api/resultados/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    credentials: 'same-origin',
    headers: { 'X-XSRF-TOKEN': token },
  });
}

export async function getAdminSesion(): Promise<SesionAdmin> {
  return request<SesionAdmin>('/api/admin/sesion', { credentials: 'same-origin' });
}

export async function cerrarSesion(): Promise<void> {
  const token = await csrfToken();
  await request<void>('/salir', {
    method: 'POST',
    credentials: 'same-origin',
    headers: { 'X-XSRF-TOKEN': token },
  });
}
