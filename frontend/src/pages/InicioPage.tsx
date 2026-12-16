import { useCallback, useEffect, useState } from 'react';
import { getCatalogo } from '../api/client';
import type { Catalogo } from '../api/types';
import { ErrorBloque } from '../components/ErrorBloque';
import { Hero } from '../components/Hero';
import { SobreMi } from '../components/SobreMi';

export function InicioPage() {
  const [catalogo, setCatalogo] = useState<Catalogo | null>(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const cargar = useCallback(() => {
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

  useEffect(() => { cargar(); }, [cargar]);

  return (
    <>
      <Hero />
      {cargando && (
        <div className="section">
          <p role="status">Cargando contenido…</p>
          <div className="skeleton" aria-hidden="true" />
        </div>
      )}
      {error && <div className="section"><ErrorBloque mensaje={error} onReintentar={cargar} /></div>}
      {catalogo && !cargando && <SobreMi sobreMi={catalogo.sobreMi} />}
    </>
  );
}
