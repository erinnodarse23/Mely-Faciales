import { useCallback, useEffect, useState } from 'react';
import { getCatalogo, getResenas } from '../api/client';
import type { Catalogo, Resena } from '../api/types';
import { ErrorBloque } from '../components/ErrorBloque';
import { Resenas } from '../components/Resenas';

type ModoCarga = 'inicial' | 'actualizar';

export function ResenasPage() {
  const [resenas, setResenas] = useState<Resena[] | null>(null);
  const [catalogo, setCatalogo] = useState<Catalogo | null>(null);
  const [cargando, setCargando] = useState(true);
  const [actualizando, setActualizando] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const cargar = useCallback((modo: ModoCarga = 'inicial') => {
    if (modo === 'inicial') setCargando(true);
    else setActualizando(true);
    setError(null);
    Promise.all([getResenas(), getCatalogo()])
      .then(([lista, datos]) => {
        setResenas(lista);
        setCatalogo(datos);
      })
      .catch((err: Error) => {
        if (modo === 'inicial') {
          setResenas(null);
          setCatalogo(null);
        }
        setError(err.message);
      })
      .finally(() => {
        setCargando(false);
        setActualizando(false);
      });
  }, []);

  useEffect(() => { cargar(); }, [cargar]);

  const hayDatos = Boolean(resenas && catalogo);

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
      {resenas && catalogo && (
        <>
          {actualizando && <p className="sr-only" role="status">Actualizando reseñas…</p>}
          <Resenas
            items={resenas}
            servicios={catalogo.servicios}
            onPublicada={() => cargar('actualizar')}
          />
        </>
      )}
    </>
  );
}
