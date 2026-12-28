import { useCallback, useEffect, useState } from 'react';
import { useAdminSesion } from '../admin/AdminSesion';
import {
  actualizarResultado,
  crearResultado,
  eliminarResultado,
  getAdminResultado,
  getAdminResultados,
  getResultado,
  getResultados,
} from '../api/client';
import type { ResultadoPayload } from '../api/client';
import type { ResultadoCaso } from '../api/types';
import { DetalleResultado } from '../components/DetalleResultado';
import { ErrorBloque } from '../components/ErrorBloque';
import { ResultadoFormModal } from '../components/ResultadoFormModal';
import { Resultados } from '../components/Resultados';

export function ResultadosPage() {
  const { esAdmin } = useAdminSesion();
  const [casos, setCasos] = useState<ResultadoCaso[] | null>(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [casoId, setCasoId] = useState<string | null>(null);
  const [detalle, setDetalle] = useState<ResultadoCaso | null>(null);
  const [detalleCargando, setDetalleCargando] = useState(false);
  const [detalleError, setDetalleError] = useState<string | null>(null);

  const [formAbierto, setFormAbierto] = useState(false);
  const [formModo, setFormModo] = useState<'crear' | 'editar'>('crear');
  const [formInicial, setFormInicial] = useState<ResultadoCaso | null>(null);
  const [guardando, setGuardando] = useState(false);
  const [formError, setFormError] = useState<string | null>(null);
  const [formCampos, setFormCampos] = useState<Record<string, string>>({});

  const cargarCasos = useCallback(() => {
    setCargando(true);
    setError(null);
    const consulta = esAdmin ? getAdminResultados() : getResultados();
    consulta
      .then((datos) => setCasos(datos))
      .catch((err: Error) => {
        setCasos(null);
        setError(err.message);
      })
      .finally(() => setCargando(false));
  }, [esAdmin]);

  useEffect(() => { cargarCasos(); }, [cargarCasos]);

  const abrirCaso = useCallback((id: string) => {
    setCasoId(id);
    setDetalle(null);
    setDetalleError(null);
    setDetalleCargando(true);
    const consulta = esAdmin ? getAdminResultado(id) : getResultado(id);
    consulta
      .then((datos) => setDetalle(datos))
      .catch((err: Error) => setDetalleError(err.message))
      .finally(() => setDetalleCargando(false));
  }, [esAdmin]);

  const cerrarCaso = useCallback(() => {
    setCasoId(null);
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
    cerrarCaso();
    setFormError(null);
    setFormCampos({});
    try {
      const caso = await getAdminResultado(id);
      setFormModo('editar');
      setFormInicial(caso);
      setFormAbierto(true);
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const guardar = async (payload: ResultadoPayload) => {
    setGuardando(true);
    setFormError(null);
    setFormCampos({});
    try {
      if (formModo === 'crear') {
        await crearResultado(payload);
      } else if (formInicial) {
        await actualizarResultado(formInicial.id, payload);
      }
      setFormAbierto(false);
      setFormInicial(null);
      cargarCasos();
      if (casoId) abrirCaso(casoId);
    } catch (err) {
      const e = err as { message?: string; campos?: Record<string, string> };
      setFormError(e.message ?? 'No se pudo guardar el caso de resultados.');
      setFormCampos(e.campos ?? {});
    } finally {
      setGuardando(false);
    }
  };

  const eliminar = async (id: string) => {
    if (!window.confirm('¿Eliminar este caso de forma definitiva? Se borrarán el caso, sus sesiones y las fotos asociadas.')) return;
    try {
      await eliminarResultado(id);
      if (casoId === id) cerrarCaso();
      cargarCasos();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <>
      {cargando && (
        <div className="section">
          <p role="status">Cargando resultados…</p>
          <div className="skeleton" aria-hidden="true" />
        </div>
      )}
      {error && <div className="section"><ErrorBloque mensaje={error} onReintentar={cargarCasos} /></div>}

      {casos && !cargando && (
        <Resultados
          items={casos}
          esAdmin={esAdmin}
          onAbrir={abrirCaso}
          onCrear={abrirCrear}
          onEditar={(id) => void abrirEditar(id)}
          onEliminar={(id) => void eliminar(id)}
        />
      )}

      <DetalleResultado
        caso={detalle}
        cargando={detalleCargando}
        error={detalleError}
        esAdmin={esAdmin}
        onCerrar={cerrarCaso}
        onReintentar={() => { if (casoId) abrirCaso(casoId); }}
        onEditar={(id) => void abrirEditar(id)}
        onEliminar={(id) => void eliminar(id)}
      />

      <ResultadoFormModal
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
