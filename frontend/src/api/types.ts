export interface Publicacion {
  id: string;
  tipo: 'ANTES_DESPUES' | 'GALERIA' | 'VIDEO' | string;
  url: string;
  descripcion: string | null;
}

export interface ServicioOpcion {
  id: string;
  nombre: string;
  descripcion: string | null;
  incluye: string | null;
  orden: number;
  activo: boolean;
  videoUrl: string | null;
  fotoUrls: string[];
}

export interface ServicioResumen {
  id: string;
  nombre: string;
  descripcion: string | null;
  incluye: string | null;
  precio: number | string | null;
  imagenUrl: string | null;
  videoUrl: string | null;
  fotoUrls: string[];
  orden: number;
  activo: boolean;
  opciones: ServicioOpcion[];
}

export interface ServicioDetalle extends ServicioResumen {
  publicaciones: Publicacion[];
}

export interface Resena {
  id: string;
  nombreClienta: string;
  apellidoCliente: string;
  valoracion: number;
  comentario: string;
  fotoUrls: string[];
  fecha: string;
  nombreServicio: string;
  servicios: string[];
  opciones: string[];
}

export interface ResenaCreada extends Resena {
  edicionToken: string;
  editableHasta: string;
}

export interface ResultadoSesion {
  id: string;
  descripcion: string;
  fotoUrl: string;
  orden: number;
}

export interface ResultadoCaso {
  id: string;
  titulo: string | null;
  comentarioAntes: string;
  fotoAntesUrl: string;
  orden: number;
  activo: boolean;
  sesiones: ResultadoSesion[];
}

export interface SesionAdmin {
  autenticada: boolean;
}

export interface ApiErrorBody {
  mensaje?: string;
  campos?: Record<string, string>;
}
