const digits = (value: string | undefined): string => (value ?? '').replace(/\D/g, '');

export const WHATSAPP_NUMBER = digits(import.meta.env.VITE_WHATSAPP_NUMBER) || '5355795510';
export const INSTAGRAM_URL = (import.meta.env.VITE_INSTAGRAM_URL || 'https://instagram.com/melyfaciales_estetica').trim();

export const whatsappUrl = (message: string): string =>
  `https://wa.me/${WHATSAPP_NUMBER}?text=${encodeURIComponent(message)}`;
