import { clearChildren, createEl, setFieldError, showToast } from '../../shared/index.js';
import { crearUsuario, fetchCatalogosUsuarios } from './usuariosApi.js';
import { validateUsuarioCreate } from './usuariosValidation.js';

/**
 * Vista de Alta / Registro de Usuario (RF-01 + Mockup 4).
 */
export async function renderUsuarioAltaView(container) {
  clearChildren(container);

  const header = createEl('section', { className: 'page-header' });
  const headerText = createEl('div');
  headerText.append(
    createEl('h1', { className: 'page-header__title', text: 'Registro Usuario' }),
    createEl('p', {
      className: 'page-header__subtitle',
      text: 'Registra nuevos empleados y asigna su rol de acceso en Mucraft (RF-01).',
    })
  );
  header.appendChild(headerText);

  const alertBox = createEl('div', {
    className: 'alert alert-danger hidden',
    attrs: { role: 'alert' },
  });

  const formCard = createEl('form', {
    className: 'form-card',
    attrs: { novalidate: 'novalidate' },
  });

  let catalogos;
  try {
    catalogos = await fetchCatalogosUsuarios();
  } catch (err) {
    alertBox.textContent = err.message;
    alertBox.classList.remove('hidden');
    container.append(header, alertBox);
    return;
  }

  const controls = {};

  // Sección 1: Datos de identificación
  const secId = createFormSection(
    '👤',
    'Datos de identificación',
    'Información personal y documental del usuario.'
  );
  const gridNames = createEl('div', { className: 'form-grid-2' });
  gridNames.append(
    buildInputField(controls, 'primerNombre', 'Primer Nombre *', 'Ej. María'),
    buildInputField(controls, 'segundoNombre', 'Segundo Nombre (Opcional)', 'Ej. Andrea'),
    buildInputField(controls, 'primerApellido', 'Primer Apellido *', 'Ej. Pérez'),
    buildInputField(controls, 'segundoApellido', 'Segundo Apellido (Opcional)', 'Ej. García')
  );

  const gridDoc = createEl('div', { className: 'form-grid-3' });
  gridDoc.append(
    buildSelectField(
      controls,
      'idTipoDocumento',
      'Tipo de Documento *',
      'Seleccione tipo...',
      catalogos.tiposDocumento.map((t) => ({ id: t.idTipoDocumento, nombre: t.nombreTipoDocumento }))
    ),
    buildInputField(controls, 'numeroDocumento', 'Número de documento *', 'Ej. 123456789'),
    buildSelectField(controls, 'idGenero', 'Género *', 'Seleccione género...', catalogos.generos)
  );
  secId.append(gridNames, gridDoc);

  // Sección 2: Datos de Contacto
  const secContacto = createFormSection(
    '☎',
    'Datos de Contacto',
    'Información de comunicación del usuario.'
  );
  const gridContacto = createEl('div', { className: 'form-grid-2' });
  gridContacto.append(
    buildInputField(controls, 'telefono', 'Teléfono celular *', 'Ej. +57 300 000 0000', 'tel'),
    buildInputField(controls, 'correo', 'Correo Electrónico *', 'Ej. usuario@empresa.com', 'email')
  );
  secContacto.appendChild(gridContacto);

  // Sección 3: Datos Perfil
  const secPerfil = createFormSection(
    '🔐',
    'Datos Perfil',
    'Credenciales y rol de acceso para el usuario (RNF-05).'
  );
  const gridPerfil = createEl('div', { className: 'form-grid-2' });
  gridPerfil.append(
    buildSelectField(controls, 'idRol', 'Rol *', 'Seleccione rol...', catalogos.roles),
    buildPasswordField(controls, 'contrasena', 'Contraseña *', 'Mín. 8 caracteres, Aa1*')
  );
  secPerfil.appendChild(gridPerfil);

  // Footer
  const footer = createEl('div', { className: 'form-footer-bar' });
  footer.appendChild(
    createEl('span', {
      className: 'form-footer-hint',
      text: 'ⓘ Revisa los datos antes de guardar el registro.',
    })
  );

  const actions = createEl('div', { className: 'form-footer-actions' });
  const cancelBtn = createEl('button', {
    className: 'btn btn-outline',
    text: 'Cancelar',
    attrs: { type: 'button' },
  });
  const submitBtn = createEl('button', {
    className: 'btn btn-primary',
    text: 'Guardar registro',
    attrs: { type: 'submit', disabled: 'disabled' },
  });
  actions.append(cancelBtn, submitBtn);
  footer.appendChild(actions);

  formCard.append(secId, secContacto, secPerfil, footer);
  container.append(header, alertBox, formCard);

  const getValues = () => ({
    idTipoDocumento: controls.idTipoDocumento.input.value,
    numeroDocumento: controls.numeroDocumento.input.value,
    primerNombre: controls.primerNombre.input.value,
    segundoNombre: controls.segundoNombre.input.value,
    primerApellido: controls.primerApellido.input.value,
    segundoApellido: controls.segundoApellido.input.value,
    idGenero: controls.idGenero.input.value,
    correo: controls.correo.input.value,
    telefono: controls.telefono.input.value,
    idRol: controls.idRol.input.value,
    contrasena: controls.contrasena.input.value,
  });

  const updateSubmitAvailability = () => {
    const check = validateUsuarioCreate(getValues());
    submitBtn.disabled = !check.isValid;
  };

  Object.entries(controls).forEach(([key, field]) => {
    const eventName = field.input.tagName === 'SELECT' ? 'change' : 'input';
    field.input.addEventListener(eventName, () => {
      alertBox.classList.add('hidden');
      const validation = validateUsuarioCreate(getValues());
      setFieldError(field.input, field.error, validation.errors[key] || '');
      updateSubmitAvailability();
    });
  });

  cancelBtn.addEventListener('click', () => {
    formCard.reset();
    alertBox.classList.add('hidden');
    Object.values(controls).forEach((field) => setFieldError(field.input, field.error, ''));
    submitBtn.disabled = true;
  });

  formCard.addEventListener('submit', async (event) => {
    event.preventDefault();
    alertBox.classList.add('hidden');

    const values = getValues();
    const validation = validateUsuarioCreate(values);
    if (!validation.isValid) {
      Object.entries(controls).forEach(([key, field]) => {
        setFieldError(field.input, field.error, validation.errors[key] || '');
      });
      return;
    }

    submitBtn.disabled = true;
    const originalText = submitBtn.textContent;
    submitBtn.textContent = 'Guardando...';

    try {
      const created = await crearUsuario({
        idTipoDocumento: Number(values.idTipoDocumento),
        numeroDocumento: values.numeroDocumento.trim(),
        primerNombre: values.primerNombre.trim(),
        segundoNombre: values.segundoNombre.trim() || null,
        primerApellido: values.primerApellido.trim(),
        segundoApellido: values.segundoApellido.trim() || null,
        idGenero: Number(values.idGenero),
        correo: values.correo.trim(),
        telefono: values.telefono.trim(),
        idRol: Number(values.idRol),
        contrasena: values.contrasena,
      });

      showToast(`Usuario ${created.nombreCompleto} registrado exitosamente.`, 'success');
      formCard.reset();
      Object.values(controls).forEach((field) => setFieldError(field.input, field.error, ''));
      submitBtn.disabled = true;
    } catch (error) {
      if (error.fieldErrors) {
        Object.entries(error.fieldErrors).forEach(([fieldName, msg]) => {
          if (controls[fieldName]) {
            setFieldError(controls[fieldName].input, controls[fieldName].error, msg);
          }
        });
      }
      alertBox.textContent = error.message;
      alertBox.classList.remove('hidden');
      updateSubmitAvailability();
    } finally {
      submitBtn.textContent = originalText;
    }
  });
}

function createFormSection(iconText, titleText, subtitleText) {
  const section = createEl('section', { className: 'form-section' });
  const head = createEl('div', { className: 'form-section__head' });
  const icon = createEl('div', { className: 'form-section__icon', text: iconText });
  const meta = createEl('div');
  meta.append(
    createEl('h3', { text: titleText }),
    createEl('p', { className: 'form-section__subtitle', text: subtitleText })
  );
  head.append(icon, meta);
  section.appendChild(head);
  return section;
}

function buildInputField(registry, id, labelText, placeholder, type = 'text') {
  const group = createEl('div', { className: 'form-group' });
  const label = createEl('label', { className: 'form-label', text: labelText, attrs: { for: id } });
  const input = createEl('input', {
    className: 'form-control',
    attrs: { id, name: id, type, placeholder },
  });
  const error = createEl('span', {
    className: 'field-error field-error--danger',
    attrs: { 'aria-live': 'polite' },
  });
  group.append(label, input, error);
  registry[id] = { input, error };
  return group;
}

function buildSelectField(registry, id, labelText, placeholder, options) {
  const group = createEl('div', { className: 'form-group' });
  const label = createEl('label', { className: 'form-label', text: labelText, attrs: { for: id } });
  const select = createEl('select', { className: 'form-control', attrs: { id, name: id } });
  select.appendChild(createEl('option', { text: placeholder, attrs: { value: '' } }));
  options.forEach((opt) => {
    select.appendChild(createEl('option', { text: opt.nombre, attrs: { value: opt.id } }));
  });
  const error = createEl('span', {
    className: 'field-error field-error--danger',
    attrs: { 'aria-live': 'polite' },
  });
  group.append(label, select, error);
  registry[id] = { input: select, error };
  return group;
}

function buildPasswordField(registry, id, labelText, placeholder) {
  const group = createEl('div', { className: 'form-group' });
  const label = createEl('label', { className: 'form-label', text: labelText, attrs: { for: id } });
  const wrap = createEl('div', { className: 'input-with-action' });
  const input = createEl('input', {
    className: 'form-control',
    attrs: { id, name: id, type: 'password', placeholder, autocomplete: 'new-password' },
  });
  const toggleBtn = createEl('button', {
    className: 'input-action-btn',
    text: '👁',
    attrs: { type: 'button', 'aria-label': 'Mostrar u ocultar contraseña' },
  });
  toggleBtn.addEventListener('click', () => {
    input.type = input.type === 'password' ? 'text' : 'password';
  });
  wrap.append(input, toggleBtn);
  const error = createEl('span', {
    className: 'field-error field-error--danger',
    attrs: { 'aria-live': 'polite' },
  });
  group.append(label, wrap, error);
  registry[id] = { input, error };
  return group;
}
