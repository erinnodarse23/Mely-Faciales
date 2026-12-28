import { useCallback, useEffect, useState } from 'react';
import { useAdminSesion } from '../admin/AdminSesion';
import {
  actualizarServicio,
  crearServicio,
  eliminarServicio,
  getAdminServicio,
  getAdminServicios,
  getServicio,
  getServicios,
} from '../api/client';
import type { ServicioPayload } from '../api/client';
import type { ServicioDetalle, ServicioResumen } from '../api/types';
import { DetalleServicio } from '../components/DetalleServicio';
import { ErrorBloque } from '../components/ErrorBloque';
import { ServicioFormModal } from '../components/ServicioFormModal';
import { Servicios } from '../components/Servicios';

export function ServiciosPage() {
  const { esAdmin } = useAdminSesion();
  const [servicios, setServicios] = useState<ServicioResumen[] | null>(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [servicioId, setServicioId] = useState<string | null>(null);
  const [detalle, setDetalle] = useState<ServicioDetalle | null>(null);
  const [detalleCargando, setDetalleCargando] = useState(false);
  const [detalleError, setDetalleError] = useState<string | null>(null);

  const [formAbierto, setFormAbierto] = useState(false);
  const [formModo, setFormModo] = useState<'crear' | 'editar'>('crear');
  const [formInicial, setFormInicial] = useState<ServicioDetalle | null>(null);
  const [guardando, setGuardando] = useState(false);
  const [formError, setFormError] = useState<string | null>(null);
  const [formCampos, setFormCampos] = useState<Record<string, string>>({});

  const cargarServicios = useCallback(() => {
    setCargando(true);
    setError(null);
    const consulta = esAdmin ? getAdminServicios() : getServicios();
    consulta
      .then((datos) => setServicios(datos))
      .catch((err: Error) => {
        setServicios(null);
        setError(err.message);
      })
      .finally(() => setCargando(false));
  }, [esAdmin]);

  useEffect(() => { cargarServicios(); }, [cargarServicios]);

  const abrirServicio = useCallback((id: string) => {
    setServicioId(id);
    setDetalle(null);
    setDetalleError(null);
    setDetalleCargando(true);
    const consulta = esAdmin ? getAdminServicio(id) : getServicio(id);
    consulta
      .then((datos) => setDetalle(datos))
      .catch((err: Error) => setDetalleError(err.message))
      .finally(() => setDetalleCargando(false));
  }, [esAdmin]);

  const cerrarServicio = useCallback(() => {
    setServicioId(null);
    setDetalle(null);
    setDetalleError(null);
    setDetalleCargando(false);
  }, []);

  const abrirCrear = () => {
    setFormModo('crear');
    setFormInicial(null);
    setFormError(null);
    setFormCampos({});
    setFormAbierto(true);
  };

  const abrirEditar = async (id: string) => {
    setFormError(null);
    setFormCampos({});
    try {
      const servicio = await getAdminServicio(id);
      setFormModo('editar');
      setFormInicial(servicio);
      setFormAbierto(true);
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const guardar = async (payload: ServicioPayload) => {
    setGuardando(true);
    setFormError(null);
    setFormCampos({});
    try {
      if (formModo === 'crear') {
        await crearServicio(payload);
      } else if (formInicial) {
        await actualizarServicio(formInicial.id, payload);
      }
      setFormAbierto(false);
      setFormInicial(null);
      cargarServicios();
      if (servicioId) abrirServicio(servicioId);
    } catch (err) {
      const e = err as { message?: string; campos?: Record<string, string> };
      setFormError(e.message ?? 'No se pudo guardar el servicio.');
      setFormCampos(e.campos ?? {});
    } finally {
      setGuardando(false);
    }
  };

  const eliminar = async (id: string) => {
    if (!window.confirm('¿Eliminar este servicio de forma definitiva? Se borrarán el servicio, sus opciones, fotos, publicaciones y reseñas asociadas; las personas que lo reseñaron no podrán volver a reseñar.')) return;
    try {
      await eliminarServicio(id);
      if (servicioId === id) cerrarServicio();
      cargarServicios();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <>
      {cargando && (
        <div className="section">
          <p role="status">Cargando servicios…</p>
          <div className="skeleton" aria-hidden="true" />
        </div>
      )}
      {error && <div className="section"><ErrorBloque mensaje={error} onReintentar={cargarServicios} /></div>}

      {servicios && !cargando && (
        <Servicios
          items={servicios}
          esAdmin={esAdmin}
          onAbrir={abrirServicio}
          onCrear={abrirCrear}
          onEditar={(id) => void abrirEditar(id)}
          onEliminar={(id) => void eliminar(id)}
        />
      )}

      <DetalleServicio
        servicio={detalle}
        cargando={detalleCargando}
        error={detalleError}
        esAdmin={esAdmin}
        onCerrar={cerrarServicio}
        onReintentar={() => { if (servicioId) abrirServicio(servicioId); }}
        onEditar={(id) => void abrirEditar(id)}
        onEliminar={(id) => void eliminar(id)}
      />

      <ServicioFormModal
        abierto={formAbierto}
        modo={formModo}
        inicial={formInicial}
        guardando={guardando}
        error={formError}
        campos={formCampos}
        onCerrar={() => { if (!guardando) setFormAbierto(false); }}
        onGuardar={guardar}
      />
    </>
  );
}
