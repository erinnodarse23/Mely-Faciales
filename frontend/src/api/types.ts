export interface SobreMi {
  direccion: string;
  frase: string;
  fotoUrl: string | null;
}

export interface MicroServicio {
  id: string;
  nombre: string;
  descripcion: string | null;
  videoUrl: string | null;
  orden: number;
  activo: boolean;
}

export interface Publicacion {
  id: string;
  tipo: 'ANTES_DESPUES' | 'GALERIA' | 'VIDEO' | string;
  url: string;
  descripcion: string | null;
}

export interface ServicioResumen {
  id: string;
  nombre: string;
  descripcion: string | null;
  imagenUrl: string | null;
  precio: number | string | null;
  activo: boolean;
}

export interface ServicioDetalle extends ServicioResumen {
  videoUrl: string | null;
  tratamientos: MicroServicio[];
  publicaciones: Publicacion[];
}

export interface Catalogo {
  sobreMi: SobreMi | null;
  servicios: ServicioResumen[];
  tratamientos: MicroServicio[];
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
