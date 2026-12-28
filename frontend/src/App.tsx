import { Navigate, Route, Routes } from 'react-router-dom';
import { AdminSesionProvider } from './admin/AdminSesion';
import { Header } from './components/Header';
import { InicioPage } from './pages/InicioPage';
import { ResultadosPage } from './pages/ResultadosPage';
import { ResenasPage } from './pages/ResenasPage';
import { ServiciosPage } from './pages/ServiciosPage';

export default function App() {
  return (
    <AdminSesionProvider>
      <a href="#contenido" className="skip-link">Ir al contenido</a>
      <Header />
      <main id="contenido">
        <Routes>
          <Route path="/" element={<InicioPage />} />
          <Route path="/servicios" element={<ServiciosPage />} />
          <Route path="/resultados" element={<ResultadosPage />} />
          <Route path="/resenas" element={<ResenasPage />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
      <footer className="site-footer">
        <p>© {new Date().getFullYear()} <a href="/acceso" className="footer-acceso">Mely Faciales</a> · Hecho con cuidado</p>
      </footer>
    </AdminSesionProvider>
  );
}
