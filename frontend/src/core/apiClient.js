import { APP_CONFIG } from './config.js';
import { getToken } from './storage.js';

/**
 * Error tipado para respuestas HTTP fallidas de la API REST.
 */
export class ApiError extends Error {
  constructor(message, status, fieldErrors = null) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

/**
 * Cliente HTTP centralizado basado en Fetch API (async/await).
 */
export async function apiRequest(endpoint, options = {}) {
  const {
    method = 'GET',
    body = null,
    auth = true,
    headers = {},
  } = options;

  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), APP_CONFIG.REQUEST_TIMEOUT_MS);

  const finalHeaders = {
    Accept: 'application/json',
    ...headers,
  };

  if (body !== null) {
    finalHeaders['Content-Type'] = 'application/json';
  }

  if (auth) {
    const token = getToken();
    if (token) {
      finalHeaders.Authorization = `Bearer ${token}`;
    }
  }

  try {
    const response = await fetch(`${APP_CONFIG.API_BASE_URL}${endpoint}`, {
      method,
      headers: finalHeaders,
      body: body !== null ? JSON.stringify(body) : null,
      signal: controller.signal,
    });

    const contentType = response.headers.get('content-type') || '';
    const isJson = contentType.includes('application/json');
    const data = isJson ? await response.json() : null;

    if (!response.ok) {
      const errorMessage = data?.message || `Error del servidor (HTTP ${response.status})`;
      throw new ApiError(errorMessage, response.status, data?.fieldErrors || null);
    }

    return data;
  } catch (error) {
    if (error.name === 'AbortError') {
      throw new ApiError(
        'La conexión superó el tiempo de espera. Verifique su red e intente de nuevo.',
        408
      );
    }
    if (error instanceof ApiError) {
      throw error;
    }
    throw new ApiError(
      'No fue posible conectar con el servidor de Mucraft. Verifique que la API esté activa.',
      0
    );
  } finally {
    clearTimeout(timeoutId);
  }
}
