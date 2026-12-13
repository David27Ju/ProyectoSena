import { isRequired, isValidDocumentNumber } from '../../shared/index.js';

/**
 * Validación estricta del formulario de inicio de sesión (RF-25).
 */
export function validateLoginForm({ idTipoDocumento, numeroDocumento, contrasena }) {
  const errors = {};

  if (!isRequired(idTipoDocumento)) {
    errors.idTipoDocumento = 'Seleccione un tipo de documento.';
  }

  if (!isRequired(numeroDocumento)) {
    errors.numeroDocumento = 'Ingrese su número de documento.';
  } else if (!isValidDocumentNumber(numeroDocumento)) {
    errors.numeroDocumento = 'Use entre 4 y 30 caracteres alfanuméricos o guiones.';
  }

  if (!isRequired(contrasena)) {
    errors.contrasena = 'Ingrese su contraseña.';
  }

  return {
    isValid: Object.keys(errors).length === 0,
    errors,
  };
}
