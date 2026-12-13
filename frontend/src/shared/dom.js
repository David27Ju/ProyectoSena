/**
 * Utilidades seguras de manipulación dinámica del DOM (sin librerías externas).
 */
export function qs(selector, scope = document) {
  return scope.querySelector(selector);
}

export function createEl(tag, options = {}) {
  const element = document.createElement(tag);
  if (options.className) {
    element.className = options.className;
  }
  if (options.text !== undefined) {
    element.textContent = options.text;
  }
  if (options.attrs) {
    Object.entries(options.attrs).forEach(([key, value]) => {
      if (value !== null && value !== undefined) {
        element.setAttribute(key, String(value));
      }
    });
  }
  return element;
}

export function clearChildren(element) {
  while (element.firstChild) {
    element.removeChild(element.firstChild);
  }
}

export function setFieldError(inputEl, errorEl, message = '') {
  if (!inputEl || !errorEl) return;
  if (message) {
    inputEl.classList.add('is-invalid');
    inputEl.setAttribute('aria-invalid', 'true');
    errorEl.textContent = message;
  } else {
    inputEl.classList.remove('is-invalid');
    inputEl.removeAttribute('aria-invalid');
    errorEl.textContent = '';
  }
}
