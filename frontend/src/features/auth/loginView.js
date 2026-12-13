import { getToken, saveSession, clearSession, getTheme } from '../../core/index.js';
import { qs, createEl, clearChildren, setFieldError, showToast } from '../../shared/index.js';
import { fetchDocumentTypes, login, fetchCurrentSession } from './authApi.js';
import { validateLoginForm } from './authValidation.js';

const FALLBACK_DOCUMENT_TYPES = [
  { idTipoDocumento: 1, nombreTipoDocumento: 'Cédula de Ciudadanía' },
  { idTipoDocumento: 2, nombreTipoDocumento: 'Documento Extranjero' },
  { idTipoDocumento: 3, nombreTipoDocumento: 'Pasaporte' },
];

/**
 * Inicializa la vista de inicio de sesión (RF-25).
 */
export async function initLoginView() {
  applySavedTheme();

  if (getToken()) {
    try {
      const session = await fetchCurrentSession();
      saveSession(session);
      window.location.replace('./dashboard.html');
      return;
    } catch {
      clearSession();
    }
  }

  const form = qs('#loginForm');
  const tipoSelect = qs('#idTipoDocumento');
  const numeroInput = qs('#numeroDocumento');
  const passwordInput = qs('#contrasena');
  const togglePwdBtn = qs('#togglePasswordBtn');
  const submitBtn = qs('#loginSubmitBtn');
  const alertBox = qs('#authAlert');

  const tipoError = qs('#errorTipoDocumento');
  const numeroError = qs('#errorNumeroDocumento');
  const passwordError = qs('#errorContrasena');

  const recoverBtn = qs('#openRecoverModalBtn');
  const recoverModal = qs('#recoverModal');
  const closeRecoverBtn = qs('#closeRecoverModalBtn');
  const acceptRecoverBtn = qs('#acceptRecoverModalBtn');

  handleRedirectReason(alertBox);
  await populateDocumentTypes(tipoSelect);

  const clearFieldErrors = () => {
    setFieldError(tipoSelect, tipoError, '');
    setFieldError(numeroInput, numeroError, '');
    setFieldError(passwordInput, passwordError, '');
  };

  [tipoSelect, numeroInput, passwordInput].forEach((field) => {
    field.addEventListener('input', () => {
      clearFieldErrors();
      hideAlert(alertBox);
    });
  });

  togglePwdBtn.addEventListener('click', () => {
    const isPassword = passwordInput.type === 'password';
    passwordInput.type = isPassword ? 'text' : 'password';
    togglePwdBtn.setAttribute('aria-pressed', String(isPassword));
    togglePwdBtn.title = isPassword ? 'Ocultar contraseña' : 'Mostrar contraseña';
  });

  const openModal = () => recoverModal.classList.remove('hidden');
  const closeModal = () => recoverModal.classList.add('hidden');
  recoverBtn.addEventListener('click', openModal);
  closeRecoverBtn.addEventListener('click', closeModal);
  acceptRecoverBtn.addEventListener('click', closeModal);
  recoverModal.addEventListener('click', (e) => {
    if (e.target === recoverModal) closeModal();
  });

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    clearFieldErrors();
    hideAlert(alertBox);

    const payload = {
      idTipoDocumento: tipoSelect.value,
      numeroDocumento: numeroInput.value,
      contrasena: passwordInput.value,
    };

    const validation = validateLoginForm(payload);
    if (!validation.isValid) {
      setFieldError(tipoSelect, tipoError, validation.errors.idTipoDocumento || '');
      setFieldError(numeroInput, numeroError, validation.errors.numeroDocumento || '');
      setFieldError(passwordInput, passwordError, validation.errors.contrasena || '');
      return;
    }

    setSubmittingState(submitBtn, true);
    try {
      const sessionData = await login(payload);
      saveSession(sessionData);
      showToast(`Bienvenido, ${sessionData.usuario.nombreCompleto}`, 'success', 2000);
      window.location.replace('./dashboard.html');
    } catch (error) {
      if (error.fieldErrors) {
        setFieldError(tipoSelect, tipoError, error.fieldErrors.idTipoDocumento || '');
        setFieldError(numeroInput, numeroError, error.fieldErrors.numeroDocumento || '');
        setFieldError(passwordInput, passwordError, error.fieldErrors.contrasena || '');
      }
      showAlert(alertBox, error.message, error.status === 423 ? 'warning' : 'danger');
    } finally {
      setSubmittingState(submitBtn, false);
    }
  });
}

async function populateDocumentTypes(selectEl) {
  let items = [];
  try {
    items = await fetchDocumentTypes();
  } catch {
    items = FALLBACK_DOCUMENT_TYPES;
  }

  clearChildren(selectEl);
  const placeholder = createEl('option', {
    text: 'Seleccione tipo de documento...',
    attrs: { value: '' },
  });
  selectEl.appendChild(placeholder);

  items.forEach((item) => {
    const opt = createEl('option', {
      text: item.nombreTipoDocumento,
      attrs: { value: item.idTipoDocumento },
    });
    selectEl.appendChild(opt);
  });
}

function handleRedirectReason(alertBox) {
  const params = new URLSearchParams(window.location.search);
  const reason = params.get('reason');
  if (reason === 'inactivity') {
    showAlert(
      alertBox,
      'Su sesión expiró automáticamente tras 15 minutos de inactividad por seguridad.',
      'warning'
    );
  } else if (reason === 'expired') {
    showAlert(alertBox, 'Su sesión ha caducado. Inicie sesión nuevamente.', 'warning');
  } else if (reason === 'passwordChanged') {
    showAlert(
      alertBox,
      'Contraseña actualizada correctamente. Inicie sesión con su nueva contraseña.',
      'success'
    );
  }
}

function showAlert(alertBox, message, variant = 'danger') {
  alertBox.className = `alert alert-${variant}`;
  alertBox.textContent = message;
  alertBox.classList.remove('hidden');
}

function hideAlert(alertBox) {
  alertBox.classList.add('hidden');
  alertBox.textContent = '';
}

function setSubmittingState(button, isLoading) {
  button.disabled = isLoading;
  clearChildren(button);
  if (isLoading) {
    const spinner = createEl('span', { className: 'spinner', attrs: { 'aria-hidden': 'true' } });
    const label = createEl('span', { text: 'VERIFICANDO...' });
    button.append(spinner, label);
  } else {
    button.textContent = 'INGRESAR';
  }
}

function applySavedTheme() {
  const theme = getTheme();
  document.documentElement.setAttribute('data-theme', theme);
}
