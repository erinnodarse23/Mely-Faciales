import { useCallback, useEffect, useState } from 'react';
import { getCatalogo, getServicio } from '../api/client';
import type { Catalogo, ServicioDetalle } from '../api/types';
import { DetalleServicio } from '../components/DetalleServicio';
import { ErrorBloque } from '../components/ErrorBloque';
import { Servicios } from '../components/Servicios';

export function ServiciosPage() {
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

  return (
    <>
      {cargando && (
        <div className="section">
          <p role="status">Cargando servicios…</p>
          <div className="skeleton" aria-hidden="true" />
        </div>
      )}
      {error && <div className="section"><ErrorBloque mensaje={error} onReintentar={cargarCatalogo} /></div>}

      {catalogo && !cargando && <Servicios items={catalogo.servicios} onAbrir={abrirServicio} />}

      <DetalleServicio
        servicio={detalle}
        cargando={detalleCargando}
        error={detalleError}
        onCerrar={cerrarServicio}
        onReintentar={() => { if (servicioId) abrirServicio(servicioId); }}
      />
    </>
  );
}
