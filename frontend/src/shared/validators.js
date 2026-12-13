/**
 * Validaciones estrictas compartidas en cliente (RF-01, RF-04, RF-25, RNF-05).
 */
export function isRequired(value) {
  return value !== null && value !== undefined && String(value).trim().length > 0;
}

export function isValidDocumentNumber(value) {
  const cleaned = String(value || '').trim();
  return /^[A-Za-z0-9-]{4,30}$/.test(cleaned);
}

export function isValidEmail(value) {
  const email = String(value || '').trim();
  return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email) && email.length <= 120;
}

export function isValidPhone(value) {
  const phone = String(value || '').trim();
  return /^[+\d\s()-]{7,20}$/.test(phone);
}

/**
 * Complejidad obligatoria RNF-05:
 * mínimo 8 caracteres, mayúscula, minúscula, número y carácter especial.
 */
export function isStrongPassword(value) {
  const pwd = String(value || '');
  return (
    pwd.length >= 8 &&
    /[A-Z]/.test(pwd) &&
    /[a-z]/.test(pwd) &&
    /\d/.test(pwd) &&
    /[^A-Za-z0-9]/.test(pwd)
  );
}
