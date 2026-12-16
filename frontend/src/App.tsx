import { useCallback, useEffect, useRef, useState } from 'react';
import { getCatalogo, getResenas, getServicio } from './api/client';
import type { Catalogo, Resena, ServicioDetalle } from './api/types';
import { Carrusel } from './components/Carrusel';
import { DetalleServicio } from './components/DetalleServicio';
import { Header } from './components/Header';
import { Hero } from './components/Hero';
import { Resenas } from './components/Resenas';
import { Servicios } from './components/Servicios';
import { SobreMi } from './components/SobreMi';
import { WHATSAPP_NUMBER, whatsappUrl } from './config';

interface EstadoCarga<T> {
  datos: T | null;
  cargando: boolean;
  error: string | null;
}

const inicial: EstadoCarga<Catalogo> = { datos: null, cargando: true, error: null };
const inicialResenas: EstadoCarga<Resena[]> = { datos: null, cargando: true, error: null };

const parametroTratamiento = (): string | null => new URLSearchParams(window.location.search).get('tratamiento');

function ErrorBloque({ mensaje, onReintentar }: { mensaje: string; onReintentar: () => void }) {
  return (
    <div className="error-box" role="alert">
      <p>{mensaje}</p>
      <button type="button" className="btn btn-outline btn-small" onClick={onReintentar}>Reintentar</button>
    </div>
  );
}

export default function App() {
  const [catalogo, setCatalogo] = useState<EstadoCarga<Catalogo>>(inicial);
  const [resenas, setResenas] = useState<EstadoCarga<Resena[]>>(inicialResenas);
  const [tratamientoId, setTratamientoId] = useState<string | null>(parametroTratamiento);
  const [servicioId, setServicioId] = useState<string | null>(null);
  const [detalle, setDetalle] = useState<EstadoCarga<ServicioDetalle>>({ datos: null, cargando: false, error: null });
  const carruselRef = useRef<HTMLDivElement>(null);

  const cargarCatalogo = useCallback(() => {
    setCatalogo((estado) => ({ ...estado, cargando: true, error: null }));
    getCatalogo()
      .then((datos) => {
        setCatalogo({ datos, cargando: false, error: null });
        const actual = parametroTratamiento();
        if (actual && datos.tratamientos.some((item) => item.id === actual)) setTratamientoId(actual);
      })
      .catch((error: Error) => setCatalogo({ datos: null, cargando: false, error: error.message }));
  }, []);

  const cargarResenas = useCallback(() => {
    setResenas((estado) => ({ ...estado, cargando: true, error: null }));
    getResenas()
      .then((datos) => setResenas({ datos, cargando: false, error: null }))
      .catch((error: Error) => setResenas({ datos: null, cargando: false, error: error.message }));
  }, []);

  useEffect(() => { cargarCatalogo(); cargarResenas(); }, [cargarCatalogo, cargarResenas]);

  useEffect(() => {
    const onPopState = () => setTratamientoId(parametroTratamiento());
    window.addEventListener('popstate', onPopState);
    return () => window.removeEventListener('popstate', onPopState);
  }, []);

  const seleccionarTratamiento = useCallback((id: string, actualizarUrl = true) => {
    setTratamientoId(id);
    if (actualizarUrl) {
      const url = new URL(window.location.href);
      url.searchParams.set('tratamiento', id);
      window.history.pushState({}, '', url);
    }
  }, []);

  const abrirServicio = useCallback((id: string) => {
    setServicioId(id);
    setDetalle({ datos: null, cargando: true, error: null });
    getServicio(id)
      .then((datos) => setDetalle({ datos, cargando: false, error: null }))
      .catch((error: Error) => setDetalle({ datos: null, cargando: false, error: error.message }));
  }, []);

  const cerrarServicio = useCallback(() => {
    setServicioId(null);
    setDetalle({ datos: null, cargando: false, error: null });
  }, []);

  const irATratamiento = useCallback((id: string) => {
    cerrarServicio();
    seleccionarTratamiento(id);
    window.requestAnimationFrame(() => carruselRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' }));
  }, [cerrarServicio, seleccionarTratamiento]);

  const tratamientos = catalogo.datos?.tratamientos ?? [];
  const servicios = catalogo.datos?.servicios ?? [];

  return (
    <>
      <a href="#contenido" className="skip-link">Ir al contenido</a>
      <Header />
      <main id="contenido">
        <Hero />
        {catalogo.cargando && <div className="section"><p role="status">Cargando contenido…</p><div className="skeleton" aria-hidden="true" /></div>}
        {catalogo.error && <div className="section"><ErrorBloque mensaje={catalogo.error} onReintentar={cargarCatalogo} /></div>}
        {catalogo.datos && !catalogo.cargando && (
          <>
            <SobreMi sobreMi={catalogo.datos.sobreMi} />
            <section className="section" aria-labelledby="carrusel-titulo">
              <div className="section-heading">
                <p className="eyebrow">Un recorrido por el cuidado facial</p>
                <h2 id="carrusel-titulo">Tratamientos</h2>
                <p>Desliza o usa las flechas para conocer cada paso.</p>
              </div>
              <Carrusel items={tratamientos} activoId={tratamientoId} onSeleccionar={(id) => seleccionarTratamiento(id)} contenedorRef={carruselRef} />
            </section>
            <Servicios items={servicios} onAbrir={abrirServicio} />
          </>
        )}

        <section className="section" aria-labelledby="resenas-titulo">
          {resenas.cargando && <p role="status">Cargando reseñas…</p>}
          {resenas.error && <ErrorBloque mensaje={resenas.error} onReintentar={cargarResenas} />}
          {resenas.datos && !resenas.cargando && <Resenas items={resenas.datos} servicios={servicios} onPublicada={cargarResenas} />}
        </section>

        <DetalleServicio
          servicio={detalle.datos}
          cargando={detalle.cargando}
          error={detalle.error}
          onCerrar={cerrarServicio}
          onReintentar={() => servicioId && abrirServicio(servicioId)}
          onTratamiento={irATratamiento}
        />
      </main>
      <footer className="site-footer">
        <p>© {new Date().getFullYear()} Mely Faciales · Hecho con cuidado</p>
        <p>Escríbeme al <a href={`tel:+${WHATSAPP_NUMBER}`}>+{WHATSAPP_NUMBER}</a></p>
      </footer>
      <a className="whatsapp-flotante" href={whatsappUrl('Hola Mely, quisiera hacer una consulta.')} target="_blank" rel="noreferrer" aria-label="Abrir WhatsApp con Mely Faciales">
        <span aria-hidden="true">💬</span>
        <span className="whatsapp-texto">Escríbeme</span>
      </a>
    </>
  );
}
