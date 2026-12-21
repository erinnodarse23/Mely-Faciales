import { useCallback, useEffect, useState } from 'react';
import { getAdminSesion, getResenas, getServicios } from '../api/client';
import type { Resena, ServicioResumen } from '../api/types';
import { ErrorBloque } from '../components/ErrorBloque';
import { Resenas } from '../components/Resenas';

type ModoCarga = 'inicial' | 'actualizar';

export function ResenasPage() {
  const [resenas, setResenas] = useState<Resena[] | null>(null);
  const [servicios, setServicios] = useState<ServicioResumen[] | null>(null);
  const [cargando, setCargando] = useState(true);
  const [actualizando, setActualizando] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [esAdmin, setEsAdmin] = useState(false);

  const cargar = useCallback((modo: ModoCarga = 'inicial') => {
    if (modo === 'inicial') setCargando(true);
    else setActualizando(true);
    setError(null);
    Promise.all([getResenas(), getServicios()])
      .then(([lista, datos]) => {
        setResenas(lista);
        setServicios(datos);
      })
      .catch((err: Error) => {
        if (modo === 'inicial') {
          setResenas(null);
          setServicios(null);
        }
        setError(err.message);
      })
      .finally(() => {
        setCargando(false);
        setActualizando(false);
      });
  }, []);

  useEffect(() => { cargar(); }, [cargar]);

  useEffect(() => {
    getAdminSesion()
      .then((sesion) => setEsAdmin(Boolean(sesion.autenticada)))
      .catch(() => setEsAdmin(false));
  }, []);

  const hayDatos = Boolean(resenas && servicios);

  return (
    <>
      {cargando && !hayDatos && (
        <div className="section">
          <p role="status">Cargando reseñas…</p>
          <div className="skeleton" aria-hidden="true" />
        </div>
      )}
      {error && (
        <div className="section">
          <ErrorBloque mensaje={error} onReintentar={() => cargar(hayDatos ? 'actualizar' : 'inicial')} />
        </div>
      )}
      {resenas && servicios && (
        <>
          {actualizando && <p className="sr-only" role="status">Actualizando reseñas…</p>}
          <Resenas
            items={resenas}
            servicios={servicios}
            esAdmin={esAdmin}
            onPublicada={() => cargar('actualizar')}
          />
        </>
      )}
    </>
  );
}
