const ICONOS: Record<string, string> = {
  'limpieza facial profunda': '🫧',
  'tratamiento antiacne': '🌿',
  'tratamientos extra': '✨',
  'masajes faciales': '💆🏻‍♀️',
  'hidratacion labial y de ojeras': '💧',
};

function normalizar(nombre: string): string {
  return nombre
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .trim();
}

export function iconoServicio(nombre: string): string {
  return ICONOS[normalizar(nombre)] ?? '✦';
}
