import { apiRequest } from '../../core/index.js';

/**
 * Cliente API REST para el módulo de Usuarios y Perfil (RF-01..RF-07, RF-26).
 */
export async function fetchCatalogosUsuarios() {
  return apiRequest('/usuarios/catalogos', { method: 'GET' });
}

export async function buscarUsuarios(filtros = {}) {
  const params = new URLSearchParams();
  Object.entries(filtros).forEach(([key, value]) => {
    if (value !== null && value !== undefined && String(value).trim() !== '') {
      params.set(key, String(value).trim());
    }
  });
  const query = params.toString();
  return apiRequest(`/usuarios${query ? `?${query}` : ''}`, { method: 'GET' });
}

export async function obtenerDetalleUsuario(idTipoDocumento, numeroDocumento) {
  return apiRequest(
    `/usuarios/${encodeURIComponent(idTipoDocumento)}/${encodeURIComponent(numeroDocumento)}`,
    { method: 'GET' }
  );
}

export async function crearUsuario(payload) {
  return apiRequest('/usuarios', {
    method: 'POST',
    body: payload,
  });
}

export async function actualizarDatosUsuario(idTipoDocumento, numeroDocumento, payload) {
  return apiRequest(
    `/usuarios/${encodeURIComponent(idTipoDocumento)}/${encodeURIComponent(numeroDocumento)}`,
    {
      method: 'PUT',
      body: payload,
    }
  );
}

export async function cambiarEstadoUsuario(idTipoDocumento, numeroDocumento, payload) {
  return apiRequest(
    `/usuarios/${encodeURIComponent(idTipoDocumento)}/${encodeURIComponent(numeroDocumento)}/estado`,
    {
      method: 'PATCH',
      body: payload,
    }
  );
}

export async function cambiarRolUsuario(idTipoDocumento, numeroDocumento, idRol) {
  return apiRequest(
    `/usuarios/${encodeURIComponent(idTipoDocumento)}/${encodeURIComponent(numeroDocumento)}/rol`,
    {
      method: 'PATCH',
      body: { idRol: Number(idRol) },
    }
  );
}

export async function cambiarContrasenaPropia(payload) {
  return apiRequest('/usuarios/perfil/contrasena', {
    method: 'PATCH',
    body: payload,
  });
}
