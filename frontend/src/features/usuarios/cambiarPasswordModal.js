import { clearSession } from '../../core/index.js';
import { createEl, setFieldError, showToast } from '../../shared/index.js';
import { cambiarContrasenaPropia } from './usuariosApi.js';
import { validateCambioContrasena } from './usuariosValidation.js';

/**
 * Abre el modal de cambio de contraseña propia (RF-26, RNF-05).
 * Al guardar exitosamente cierra la sesión actual y redirige al Login.
 */
export function openCambiarPasswordModal(onSessionClosed) {
  const backdrop = createEl('div', {
    className: 'modal-backdrop',
    attrs: { role: 'dialog', 'aria-modal': 'true' },
  });
  const modal = createEl('form', {
    className: 'modal-card',
    attrs: { novalidate: 'novalidate' },
  });

  const head = createEl('div', { className: 'modal-header' });
  const title = createEl('h3', { text: 'Cambiar Contraseña (RF-26)' });
  const closeX = createEl('button', {
    className: 'modal-close-btn',
    text: '×',
    attrs: { type: 'button', 'aria-label': 'Cerrar' },
  });
  head.append(title, closeX);

  const modalAlert = createEl('div', {
    className: 'alert alert-danger hidden',
    attrs: { role: 'alert' },
  });

  const fields = {
    contrasenaActual: buildPwdField('pwdActual', 'Contraseña Actual *'),
    nuevaContrasena: buildPwdField('pwdNueva', 'Nueva Contraseña *'),
    confirmarNuevaContrasena: buildPwdField('pwdConfirm', 'Confirmar Nueva Contraseña *'),
  };

  const hint = createEl('p', {
    className: 'form-footer-hint',
    text: 'Requisitos (RNF-05): mínimo 8 caracteres, mayúscula, minúscula, número y carácter especial.',
  });

  const actions = createEl('div', { className: 'form-footer-actions' });
  const cancelBtn = createEl('button', {
    className: 'btn btn-outline',
    text: 'Cancelar',
    attrs: { type: 'button' },
  });
  const submitBtn = createEl('button', {
    className: 'btn btn-primary',
    text: 'Actualizar Contraseña',
    attrs: { type: 'submit' },
  });
  actions.append(cancelBtn, submitBtn);

  modal.append(
    head,
    modalAlert,
    fields.contrasenaActual.group,
    fields.nuevaContrasena.group,
    fields.confirmarNuevaContrasena.group,
    hint,
    actions
  );
  backdrop.appendChild(modal);
  document.body.appendChild(backdrop);

  const close = () => backdrop.remove();
  closeX.addEventListener('click', close);
  cancelBtn.addEventListener('click', close);

  modal.addEventListener('submit', async (e) => {
    e.preventDefault();
    modalAlert.classList.add('hidden');

    const payload = {
      contrasenaActual: fields.contrasenaActual.input.value,
      nuevaContrasena: fields.nuevaContrasena.input.value,
      confirmarNuevaContrasena: fields.confirmarNuevaContrasena.input.value,
    };

    const validation = validateCambioContrasena(payload);
    Object.entries(fields).forEach(([k, f]) => {
      setFieldError(f.input, f.error, validation.errors[k] || '');
    });
    if (!validation.isValid) return;

    submitBtn.disabled = true;
    try {
      await cambiarContrasenaPropia(payload);
      close();
      showToast('Contraseña actualizada. Redirigiendo al inicio de sesión...', 'success', 2000);
      if (typeof onSessionClosed === 'function') {
        onSessionClosed();
      }
      clearSession();
      setTimeout(() => {
        window.location.replace('./index.html?reason=passwordChanged');
      }, 600);
    } catch (err) {
      modalAlert.textContent = err.message;
      modalAlert.classList.remove('hidden');
      submitBtn.disabled = false;
    }
  });
}

function buildPwdField(id, labelText) {
  const group = createEl('div', { className: 'form-group' });
  const label = createEl('label', { className: 'form-label', text: labelText, attrs: { for: id } });
  const input = createEl('input', {
    className: 'form-control',
    attrs: { id, type: 'password', autocomplete: 'new-password' },
  });
  const error = createEl('span', {
    className: 'field-error field-error--danger',
    attrs: { 'aria-live': 'polite' },
  });
  group.append(label, input, error);
  return { group, input, error };
}
