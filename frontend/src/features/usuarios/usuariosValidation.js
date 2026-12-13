import {
  isRequired,
  isStrongPassword,
  isValidDocumentNumber,
  isValidEmail,
  isValidPhone,
} from '../../shared/index.js';

/**
 * Validaciones estrictas del lado cliente para RF-01, RF-04 y RF-26.
 */
export function validateUsuarioCreate(data) {
  const errors = validateEditableFields(data);

  if (!isRequired(data.idTipoDocumento)) {
    errors.idTipoDocumento = 'Seleccione un tipo de documento.';
  }
  if (!isRequired(data.numeroDocumento)) {
    errors.numeroDocumento = 'El número de documento es obligatorio.';
  } else if (!isValidDocumentNumber(data.numeroDocumento)) {
    errors.numeroDocumento = 'Debe tener entre 4 y 30 caracteres alfanuméricos o guiones.';
  }
  if (!isRequired(data.idRol)) {
    errors.idRol = 'Seleccione el rol del usuario.';
  }
  if (!isRequired(data.contrasena)) {
    errors.contrasena = 'La contraseña es obligatoria.';
  } else if (!isStrongPassword(data.contrasena)) {
    errors.contrasena = 'Mínimo 8 caracteres, mayúscula, minúscula, número y carácter especial.';
  }

  return { isValid: Object.keys(errors).length === 0, errors };
}

export function validateUsuarioUpdate(data) {
  const errors = validateEditableFields(data);
  return { isValid: Object.keys(errors).length === 0, errors };
}

export function validateCambioContrasena({ contrasenaActual, nuevaContrasena, confirmarNuevaContrasena }) {
  const errors = {};

  if (!isRequired(contrasenaActual)) {
    errors.contrasenaActual = 'Ingrese su contraseña actual.';
  }
  if (!isRequired(nuevaContrasena)) {
    errors.nuevaContrasena = 'Ingrese la nueva contraseña.';
  } else if (!isStrongPassword(nuevaContrasena)) {
    errors.nuevaContrasena = 'Mínimo 8 caracteres, mayúscula, minúscula, número y carácter especial.';
  }
  if (!isRequired(confirmarNuevaContrasena)) {
    errors.confirmarNuevaContrasena = 'Confirme la nueva contraseña.';
  } else if (nuevaContrasena !== confirmarNuevaContrasena) {
    errors.confirmarNuevaContrasena = 'Las contraseñas no coinciden.';
  }

  return { isValid: Object.keys(errors).length === 0, errors };
}

function validateEditableFields(data) {
  const errors = {};

  if (!isRequired(data.primerNombre)) {
    errors.primerNombre = 'El primer nombre es obligatorio.';
  }
  if (!isRequired(data.primerApellido)) {
    errors.primerApellido = 'El primer apellido es obligatorio.';
  }
  if (!isRequired(data.idGenero)) {
    errors.idGenero = 'Seleccione un género.';
  }
  if (!isRequired(data.correo)) {
    errors.correo = 'El correo electrónico es obligatorio.';
  } else if (!isValidEmail(data.correo)) {
    errors.correo = 'Ingrese un correo electrónico válido.';
  }
  if (!isRequired(data.telefono)) {
    errors.telefono = 'El número de teléfono es obligatorio.';
  } else if (!isValidPhone(data.telefono)) {
    errors.telefono = 'Ingrese un número de teléfono válido (7 a 20 caracteres).';
  }

  return errors;
}
