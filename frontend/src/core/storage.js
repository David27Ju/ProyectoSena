import { APP_CONFIG } from './config.js';

const { STORAGE_KEYS } = APP_CONFIG;

/**
 * Almacena la sesión autenticada (token JWT, perfil y menú dinámico).
 */
export function saveSession({ token, usuario, menu }) {
  sessionStorage.setItem(STORAGE_KEYS.TOKEN, token);
  sessionStorage.setItem(STORAGE_KEYS.USER, JSON.stringify(usuario));
  sessionStorage.setItem(STORAGE_KEYS.MENU, JSON.stringify(menu || []));
  touchActivity();
}

export function getToken() {
  return sessionStorage.getItem(STORAGE_KEYS.TOKEN);
}

export function getUserSession() {
  const raw = sessionStorage.getItem(STORAGE_KEYS.USER);
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export function getMenuSession() {
  const raw = sessionStorage.getItem(STORAGE_KEYS.MENU);
  if (!raw) return [];
  try {
    return JSON.parse(raw);
  } catch {
    return [];
  }
}

export function touchActivity() {
  sessionStorage.setItem(STORAGE_KEYS.LAST_ACTIVITY, String(Date.now()));
}

export function getLastActivity() {
  const raw = sessionStorage.getItem(STORAGE_KEYS.LAST_ACTIVITY);
  const ts = Number(raw);
  return Number.isFinite(ts) && ts > 0 ? ts : Date.now();
}

export function clearSession() {
  sessionStorage.removeItem(STORAGE_KEYS.TOKEN);
  sessionStorage.removeItem(STORAGE_KEYS.USER);
  sessionStorage.removeItem(STORAGE_KEYS.MENU);
  sessionStorage.removeItem(STORAGE_KEYS.LAST_ACTIVITY);
}

export function getTheme() {
  return localStorage.getItem(STORAGE_KEYS.THEME) || 'light';
}

export function setTheme(theme) {
  localStorage.setItem(STORAGE_KEYS.THEME, theme);
}
