import { createEl } from './dom.js';

let containerEl = null;

function ensureContainer() {
  if (!containerEl || !document.body.contains(containerEl)) {
    containerEl = createEl('div', {
      className: 'toast-container',
      attrs: { 'aria-live': 'polite', 'aria-atomic': 'true' },
    });
    document.body.appendChild(containerEl);
  }
  return containerEl;
}

/**
 * Muestra una notificación emergente no intrusiva.
 */
export function showToast(message, type = 'success', durationMs = 4500) {
  const container = ensureContainer();
  const variantClass =
    type === 'error' ? 'toast-error' : type === 'warning' ? 'toast-warning' : 'toast-success';

  const toast = createEl('div', { className: `toast ${variantClass}` });
  const textSpan = createEl('span', { text: message });
  const closeBtn = createEl('button', {
    text: '×',
    attrs: {
      type: 'button',
      'aria-label': 'Cerrar notificación',
      style: 'background:none;border:none;color:inherit;font-size:1.15rem;line-height:1;',
    },
  });

  const remove = () => {
    if (toast.parentNode) {
      toast.parentNode.removeChild(toast);
    }
  };

  closeBtn.addEventListener('click', remove);
  toast.append(textSpan, closeBtn);
  container.appendChild(toast);

  if (durationMs > 0) {
    setTimeout(remove, durationMs);
  }
}
