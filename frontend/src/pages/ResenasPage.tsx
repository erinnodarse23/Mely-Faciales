import { useCallback, useEffect, useState } from 'react';
import { getCatalogo, getResenas } from '../api/client';
import type { Catalogo, Resena } from '../api/types';
import { ErrorBloque } from '../components/ErrorBloque';
import { Resenas } from '../components/Resenas';

export function ResenasPage() {
  const [resenas, setResenas] = useState<Resena[] | null>(null);
  const [catalogo, setCatalogo] = useState<Catalogo | null>(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const cargar = useCallback(() => {
    setCargando(true);
    setError(null);
    Promise.all([getResenas(), getCatalogo()])
      .then(([lista, datos]) => {
        setResenas(lista);
        setCatalogo(datos);
      })
      .catch((err: Error) => {
        setResenas(null);
        setCatalogo(null);
        setError(err.message);
      })
      .finally(() => setCargando(false));
  }, []);

  useEffect(() => { cargar(); }, [cargar]);

  return (
    <>
      {cargando && (
        <div className="section">
          <p role="status">Cargando reseñas…</p>
          <div className="skeleton" aria-hidden="true" />
        </div>
      )}
      {error && <div className="section"><ErrorBloque mensaje={error} onReintentar={cargar} /></div>}
      {!cargando && !error && resenas && catalogo && (
        <Resenas items={resenas} servicios={catalogo.servicios} onPublicada={cargar} />
      )}
    </>
  );
}
