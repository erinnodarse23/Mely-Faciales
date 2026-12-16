import { useCallback, useEffect, useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { getCatalogo, getServicio } from '../api/client';
import type { Catalogo, ServicioDetalle } from '../api/types';
import { Carrusel } from '../components/Carrusel';
import { DetalleServicio } from '../components/DetalleServicio';
import { ErrorBloque } from '../components/ErrorBloque';
import { Servicios } from '../components/Servicios';

export function ServiciosPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const tratamientoId = searchParams.get('tratamiento');
  const carruselRef = useRef<HTMLDivElement>(null);
  const [catalogo, setCatalogo] = useState<Catalogo | null>(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [servicioId, setServicioId] = useState<string | null>(null);
  const [detalle, setDetalle] = useState<ServicioDetalle | null>(null);
  const [detalleCargando, setDetalleCargando] = useState(false);
  const [detalleError, setDetalleError] = useState<string | null>(null);

  const cargarCatalogo = useCallback(() => {
    setCargando(true);
    setError(null);
    getCatalogo()
      .then((datos) => setCatalogo(datos))
      .catch((err: Error) => {
        setCatalogo(null);
        setError(err.message);
      })
      .finally(() => setCargando(false));
  }, []);

  useEffect(() => { cargarCatalogo(); }, [cargarCatalogo]);

  const seleccionarTratamiento = useCallback((id: string) => {
    const params = new URLSearchParams(searchParams);
    params.set('tratamiento', id);
    setSearchParams(params);
  }, [searchParams, setSearchParams]);

  const abrirServicio = useCallback((id: string) => {
    setServicioId(id);
    setDetalle(null);
    setDetalleError(null);
    setDetalleCargando(true);
    getServicio(id)
      .then((datos) => setDetalle(datos))
      .catch((err: Error) => setDetalleError(err.message))
      .finally(() => setDetalleCargando(false));
  }, []);

  const cerrarServicio = useCallback(() => {
    setServicioId(null);
    setDetalle(null);
    setDetalleError(null);
    setDetalleCargando(false);
  }, []);

  const irATratamiento = useCallback((id: string) => {
    cerrarServicio();
    seleccionarTratamiento(id);
    window.requestAnimationFrame(() => {
      const destino = carruselRef.current?.querySelector<HTMLElement>('.carrusel-lista') ?? carruselRef.current;
      destino?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    });
  }, [cerrarServicio, seleccionarTratamiento]);

  const activoId = catalogo?.tratamientos.some((item) => item.id === tratamientoId) ? tratamientoId : null;

  return (
    <>
      {cargando && (
        <div className="section">
          <p role="status">Cargando servicios y procedimientos…</p>
          <div className="skeleton" aria-hidden="true" />
        </div>
      )}
      {error && <div className="section"><ErrorBloque mensaje={error} onReintentar={cargarCatalogo} /></div>}

      {catalogo && !cargando && (
        <>
          <Servicios items={catalogo.servicios} onAbrir={abrirServicio} />
          <section className="section" aria-labelledby="carrusel-titulo">
            <div className="section-heading">
              <p className="eyebrow">Los pasos que conforman cada servicio</p>
              <h2 id="carrusel-titulo">Procedimientos</h2>
              <p>Desliza o usa las flechas para conocer cada procedimiento.</p>
            </div>
            <Carrusel
              items={catalogo.tratamientos}
              activoId={activoId}
              onSeleccionar={seleccionarTratamiento}
              contenedorRef={carruselRef}
            />
          </section>
        </>
      )}

      <DetalleServicio
        servicio={detalle}
        cargando={detalleCargando}
        error={detalleError}
        onCerrar={cerrarServicio}
        onReintentar={() => { if (servicioId) abrirServicio(servicioId); }}
        onTratamiento={irATratamiento}
      />
    </>
  );
}
