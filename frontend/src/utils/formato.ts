export const formatoPrecio = (valor: number | string | null | undefined): string => {
  if (valor === null || valor === undefined || valor === '') return 'Consultar precio';
  const numero = typeof valor === 'number' ? valor : Number(valor);
  if (!Number.isFinite(numero)) return 'Consultar precio';
  return new Intl.NumberFormat('es-CU', { style: 'currency', currency: 'CUP', maximumFractionDigits: 2 }).format(numero);
};

export const formatoFecha = (iso: string): string => {
  const fecha = new Date(iso);
  return Number.isNaN(fecha.getTime())
    ? ''
    : new Intl.DateTimeFormat('es-ES', { day: '2-digit', month: 'short', year: 'numeric' }).format(fecha);
};
