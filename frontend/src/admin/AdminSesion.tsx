import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import type { ReactNode } from 'react';
import { getAdminSesion } from '../api/client';

interface AdminSesionContexto {
  esAdmin: boolean;
  cargando: boolean;
  refrescar: () => Promise<void>;
  marcarCerrada: () => void;
}

const AdminSesionContext = createContext<AdminSesionContexto | null>(null);

export function AdminSesionProvider({ children }: { children: ReactNode }) {
  const [esAdmin, setEsAdmin] = useState(false);
  const [cargando, setCargando] = useState(true);

  const refrescar = useCallback(async () => {
    setCargando(true);
    try {
      const sesion = await getAdminSesion();
      setEsAdmin(Boolean(sesion.autenticada));
    } catch {
      setEsAdmin(false);
    } finally {
      setCargando(false);
    }
  }, []);

  const marcarCerrada = useCallback(() => {
    setEsAdmin(false);
  }, []);

  useEffect(() => {
    void refrescar();
  }, [refrescar]);

  const valor = useMemo(
    () => ({ esAdmin, cargando, refrescar, marcarCerrada }),
    [esAdmin, cargando, refrescar, marcarCerrada],
  );

  return <AdminSesionContext.Provider value={valor}>{children}</AdminSesionContext.Provider>;
}

export function useAdminSesion(): AdminSesionContexto {
  const contexto = useContext(AdminSesionContext);
  if (!contexto) {
    throw new Error('useAdminSesion debe usarse dentro de AdminSesionProvider');
  }
  return contexto;
}
