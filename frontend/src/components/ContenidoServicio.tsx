import { useState } from 'react';
import type { ServicioResumen } from '../api/types';
import { formatoPrecio } from '../utils/formato';

interface Props {
  servicio: ServicioResumen;
  idBase: string;
  mostrarImagen?: boolean;
}

function lineas(texto: string): string[] {
  return texto.split(/\r?\n/).map((linea) => linea.trim()).filter(Boolean);
}

export function Incluye({ texto, idBase }: { texto: string | null; idBase: string }) {
  const items = texto ? lineas(texto) : [];
  if (items.length === 0) return null;

  return (
    <div className="bloque-incluye">
      <h4 id={`${idBase}-incluye-titulo`}>Incluye</h4>
      <ul aria-labelledby={`${idBase}-incluye-titulo`}>
        {items.map((item, index) => <li key={`${idBase}-incluye-${index}`}>{item}</li>)}
      </ul>
    </div>
  );
}

function GaleriaFotos({ fotos, nombre, idBase }: { fotos: string[]; nombre: string; idBase: string }) {
  const [indiceFoto, setIndiceFoto] = useState(0);
  const indice = Math.min(indiceFoto, Math.max(fotos.length - 1, 0));
  if (fotos.length === 0) return null;

  if (fotos.length === 1) {
    return (
      <img src={fotos[0]} alt={`Foto 1 de 1 de ${nombre}`} className="servicio-imagen" />
    );
  }
  return (
    <div className="servicio-fotos" data-galeria={idBase}>
      <img
        src={fotos[indice]}
        alt={`Foto ${indice + 1} de ${fotos.length} de ${nombre}`}
        className="servicio-imagen"
      />
      <div className="servicio-controles">
        <button
          type="button"
          className="btn-round"
          aria-label="Foto anterior"
          onClick={() => setIndiceFoto((actual) => (actual + fotos.length - 1) % fotos.length)}
        >
          ‹
        </button>
        <span className="servicio-contador" aria-live="polite">{indice + 1}/{fotos.length}</span>
        <button
          type="button"
          className="btn-round"
          aria-label="Foto siguiente"
          onClick={() => setIndiceFoto((actual) => (actual + 1) % fotos.length)}
        >
          ›
        </button>
      </div>
    </div>
  );
}

export function ContenidoServicio({ servicio, idBase, mostrarImagen = false }: Props) {
  const precio = formatoPrecio(servicio.precio);
  const opciones = [...servicio.opciones].sort((a, b) => a.orden - b.orden);
  const fotos = mostrarImagen && opciones.length === 0
    ? (servicio.fotoUrls?.length ? servicio.fotoUrls : servicio.imagenUrl ? [servicio.imagenUrl] : [])
    : [];

  return (
    <>
      <GaleriaFotos fotos={fotos} nombre={servicio.nombre} idBase={idBase} />

      <div className="servicio-body">
        {precio !== null && <p className="precio">{precio}</p>}
        {servicio.descripcion && <p className="servicio-descripcion">{servicio.descripcion}</p>}

        {opciones.length === 0 && servicio.videoUrl && fotos.length === 0 && (
          <video
            className="servicio-video"
            src={servicio.videoUrl}
            controls
            playsInline
            preload="metadata"
            aria-label={`Video de ${servicio.nombre}`}
          />
        )}

        {servicio.incluye && opciones.length === 0 && (
          <Incluye texto={servicio.incluye} idBase={idBase} />
        )}

        {opciones.length > 0 && (
          <section className="opciones-servicio" aria-labelledby={`${idBase}-opciones-titulo`}>
            <h4 id={`${idBase}-opciones-titulo`}>Opciones</h4>
            <ul className="opciones-lista">
              {opciones.map((opcion) => {
                const opcionId = `${idBase}-opcion-${opcion.id}`;
                return (
                  <li className="opcion-card" key={opcion.id}>
                    <h5 id={opcionId}>{opcion.nombre}</h5>
                    {opcion.descripcion && <p className="opcion-descripcion">{opcion.descripcion}</p>}
                    <Incluye texto={opcion.incluye} idBase={opcionId} />
                    <GaleriaFotos fotos={opcion.fotoUrls ?? []} nombre={opcion.nombre} idBase={opcionId} />
                    {opcion.videoUrl && (
                      <video
                        className="servicio-video"
                        src={opcion.videoUrl}
                        controls
                        playsInline
                        preload="metadata"
                        aria-label={`Video de ${opcion.nombre}`}
                      />
                    )}
                  </li>
                );
              })}
            </ul>
          </section>
        )}
      </div>
    </>
  );
}
