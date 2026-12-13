import { apiRequest } from '../../core/index.js';

/**
 * Cliente API del módulo de Autenticación (RF-25).
 */
export async function fetchDocumentTypes() {
  return apiRequest('/auth/tipos-documento', { method: 'GET', auth: false });
}

export async function login({ idTipoDocumento, numeroDocumento, contrasena }) {
  return apiRequest('/auth/login', {
    method: 'POST',
    auth: false,
    body: {
      idTipoDocumento: Number(idTipoDocumento),
      numeroDocumento: String(numeroDocumento).trim(),
      contrasena,
    },
  });
}

export async function fetchCurrentSession() {
  return apiRequest('/auth/me', { method: 'GET' });
}

export async function logoutRequest() {
  return apiRequest('/auth/logout', { method: 'POST' });
}
