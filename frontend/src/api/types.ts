export interface SobreMi {
  direccion: string;
  frase: string;
  fotoUrl: string | null;
}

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
}

export interface ServicioResumen {
  id: string;
  nombre: string;
  descripcion: string | null;
  incluye: string | null;
  precio: number | string | null;
  imagenUrl: string | null;
  videoUrl: string | null;
  orden: number;
  activo: boolean;
  opciones: ServicioOpcion[];
}

export interface ServicioDetalle extends ServicioResumen {
  publicaciones: Publicacion[];
}

export interface Catalogo {
  sobreMi: SobreMi | null;
  servicios: ServicioResumen[];
}

export interface Resena {
  id: string;
  nombreClienta: string;
  valoracion: number;
  comentario: string;
  fotoUrl: string | null;
  fecha: string;
  nombreServicio: string;
}

export interface ApiErrorBody {
  mensaje?: string;
  campos?: Record<string, string>;
}
