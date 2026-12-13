import { APP_CONFIG } from './config.js';
import { apiRequest } from './apiClient.js';
import { clearSession, getLastActivity, saveSession, touchActivity } from './storage.js';

const ACTIVITY_EVENTS = ['mousemove', 'mousedown', 'keydown', 'scroll', 'touchstart'];

/**
 * Monitor de sesión activa e inactividad de 15 minutos (RNF-03).
 * Refresca el token JWT de forma espaciada mientras haya interacción real.
 */
export function startSessionMonitor({ onTick, onWarning, onTimeout, onRefreshError }) {
  let lastRefreshTs = Date.now();
  let warningSent = false;
  let stopped = false;

  const handleUserActivity = () => {
    if (stopped) return;
    touchActivity();
    warningSent = false;
  };

  ACTIVITY_EVENTS.forEach((evt) => {
    window.addEventListener(evt, handleUserActivity, { passive: true });
  });

  const intervalId = setInterval(async () => {
    if (stopped) return;

    const now = Date.now();
    const elapsedSeconds = Math.floor((now - getLastActivity()) / 1000);
    const remainingSeconds = Math.max(0, APP_CONFIG.INACTIVITY_LIMIT_SECONDS - elapsedSeconds);

    if (typeof onTick === 'function') {
      onTick(remainingSeconds, elapsedSeconds);
    }

    if (remainingSeconds === 0) {
      stop();
      clearSession();
      if (typeof onTimeout === 'function') {
        onTimeout();
      }
      return;
    }

    if (remainingSeconds <= APP_CONFIG.INACTIVITY_WARNING_SECONDS && !warningSent) {
      warningSent = true;
      if (typeof onWarning === 'function') {
        onWarning(remainingSeconds);
      }
    }

    // Si hubo actividad reciente y han pasado >= 5 minutos, renueva el JWT en segundo plano
    const secondsSinceRefresh = Math.floor((now - lastRefreshTs) / 1000);
    if (
      elapsedSeconds < APP_CONFIG.TOKEN_REFRESH_INTERVAL_SECONDS &&
      secondsSinceRefresh >= APP_CONFIG.TOKEN_REFRESH_INTERVAL_SECONDS
    ) {
      lastRefreshTs = now;
      try {
        const refreshed = await apiRequest('/auth/refresh', { method: 'POST' });
        saveSession(refreshed);
      } catch (err) {
        if (typeof onRefreshError === 'function') {
          onRefreshError(err);
        }
      }
    }
  }, 1000);

  function stop() {
    if (stopped) return;
    stopped = true;
    clearInterval(intervalId);
    ACTIVITY_EVENTS.forEach((evt) => {
      window.removeEventListener(evt, handleUserActivity);
    });
  }

  return { stop };
}

/**
 * Formatea segundos en mm:ss para el indicador de sesión del sidebar.
 */
export function formatCountdown(totalSeconds) {
  const mins = Math.floor(totalSeconds / 60);
  const secs = totalSeconds % 60;
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
}
