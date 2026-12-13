/**
 * Configuración global del frontend de Mucraft.
 */
export const APP_CONFIG = Object.freeze({
  API_BASE_URL: 'http://localhost:8080/api',
  REQUEST_TIMEOUT_MS: 12000, // RNF-01: optimización rural (< 15s)
  INACTIVITY_LIMIT_SECONDS: 15 * 60, // RNF-03: cierre automático tras 15 min
  INACTIVITY_WARNING_SECONDS: 60,
  TOKEN_REFRESH_INTERVAL_SECONDS: 5 * 60,
  STORAGE_KEYS: Object.freeze({
    TOKEN: 'mucraft_access_token',
    USER: 'mucraft_user_session',
    MENU: 'mucraft_user_menu',
    THEME: 'mucraft_ui_theme',
    LAST_ACTIVITY: 'mucraft_last_activity_ts',
  }),
});
