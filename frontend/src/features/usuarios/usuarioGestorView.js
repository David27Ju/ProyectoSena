import { clearChildren, createEl, setFieldError, showToast } from '../../shared/index.js';
import {
  actualizarDatosUsuario,
  buscarUsuarios,
  cambiarEstadoUsuario,
  cambiarRolUsuario,
  fetchCatalogosUsuarios,
  obtenerDetalleUsuario,
} from './usuariosApi.js';
import { validateUsuarioUpdate } from './usuariosValidation.js';

/**
 * Vista principal del Gestor de Usuarios y subflujos (RF-03, RF-02, RF-04, RF-07).
 */
export async function renderUsuarioGestorView(container) {
  clearChildren(container);

  const header = createEl('section', { className: 'page-header' });
  const headerText = createEl('div');
  headerText.append(
    createEl('h1', { className: 'page-header__title', text: 'Gestor de usuarios' }),
    createEl('p', {
      className: 'page-header__subtitle',
      text: 'Consulta, filtra y administra cuentas registradas en Mucraft (RF-03).',
    })
  );
  header.appendChild(headerText);

  const alertBox = createEl('div', {
    className: 'alert alert-danger hidden',
    attrs: { role: 'alert' },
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

  const workspace = createEl('div', { className: 'module-placeholder' });
  container.append(header, alertBox, workspace);

  const state = {
    filtros: {},
    usuarios: [],
    selectedUser: null,
  };

  await renderListadoPanel();

  async function renderListadoPanel() {
    clearChildren(workspace);
    alertBox.classList.add('hidden');
    state.selectedUser = null;

    // Panel Superior de Búsqueda y Filtros (RF-03)
    const filterCard = createEl('form', { className: 'card module-placeholder' });
    filterCard.appendChild(createEl('h3', { text: 'Filtros de búsqueda' }));

    const filterGrid = createEl('div', { className: 'form-grid-4' });
    const fNombre = createFilterInput('fNombre', 'Nombre o apellidos', 'Ej. Juan Bernal');
    const fTipo = createFilterSelect(
      'fTipo',
      'Tipo de documento',
      catalogos.tiposDocumento.map((t) => ({ id: t.idTipoDocumento, nombre: t.nombreTipoDocumento }))
    );
    const fNumero = createFilterInput('fNumero', 'Número de documento', 'Ej. 1095933861');
    const fTelefono = createFilterInput('fTelefono', 'Teléfono', 'Ej. 3001234567');
    const fCorreo = createFilterInput('fCorreo', 'Correo electrónico', 'Ej. admin@mucraft.com');
    const fRol = createFilterSelect('fRol', 'Rol', catalogos.roles);
    const fEstado = createFilterSelect('fEstado', 'Estado', catalogos.estados);

    filterGrid.append(
      fNombre.group,
      fTipo.group,
      fNumero.group,
      fTelefono.group,
      fCorreo.group,
      fRol.group,
      fEstado.group
    );

    const filterActions = createEl('div', { className: 'form-footer-actions' });
    const searchBtn = createEl('button', {
      className: 'btn btn-primary',
      text: 'Buscar',
      attrs: { type: 'submit' },
    });
    const clearBtn = createEl('button', {
      className: 'btn btn-outline',
      text: 'Limpiar filtros',
      attrs: { type: 'button' },
    });
    filterActions.append(searchBtn, clearBtn);
    filterCard.append(filterGrid, filterActions);

    // Panel Inferior: Tabla de Resultados
    const tableCard = createEl('section', { className: 'card module-placeholder' });
    const tableHeadRow = createEl('div', { className: 'section-head' });
    const countTitle = createEl('h3', { text: 'Resultados' });
    const verDetalleBtn = createEl('button', {
      className: 'btn btn-primary',
      text: 'Ver Detalle',
      attrs: { type: 'button', disabled: 'disabled' },
    });
    tableHeadRow.append(countTitle, verDetalleBtn);

    const tableWrapper = createEl('div', { className: 'table-wrapper' });
    const table = createEl('table', { className: 'data-table' });
    const thead = createEl('thead');
    const headTr = createEl('tr');
    [
      'Tipo de documento',
      'Número de documento',
      'Nombre completo',
      'Género',
      'Correo electrónico',
      'Número de teléfono',
      'Rol',
      'Estado Usuario',
      'Motivo de Bloqueo',
    ].forEach((col) => headTr.appendChild(createEl('th', { text: col })));
    thead.appendChild(headTr);

    const tbody = createEl('tbody');
    table.append(thead, tbody);
    tableWrapper.appendChild(table);
    tableCard.append(tableHeadRow, tableWrapper);

    workspace.append(filterCard, tableCard);

    const ejecutarConsulta = async () => {
      alertBox.classList.add('hidden');
      state.filtros = {
        nombre: fNombre.input.value,
        idTipoDocumento: fTipo.input.value,
        numeroDocumento: fNumero.input.value,
        telefono: fTelefono.input.value,
        correo: fCorreo.input.value,
        idRol: fRol.input.value,
        idEstado: fEstado.input.value,
      };
      try {
        state.usuarios = await buscarUsuarios(state.filtros);
        renderRows();
      } catch (err) {
        alertBox.textContent = err.message;
        alertBox.classList.remove('hidden');
      }
    };

    const renderRows = () => {
      clearChildren(tbody);
      state.selectedUser = null;
      verDetalleBtn.disabled = true;
      countTitle.textContent = `Resultados (${state.usuarios.length})`;

      if (state.usuarios.length === 0) {
        const emptyTr = createEl('tr');
        const emptyTd = createEl('td', {
          text: 'No se encontraron usuarios con los criterios seleccionados.',
          attrs: { colspan: '9', style: 'text-align:center; padding: 24px;' },
        });
        emptyTr.appendChild(emptyTd);
        tbody.appendChild(emptyTr);
        return;
      }

      let selectedRowEl = null;
      state.usuarios.forEach((usuario) => {
        const tr = createEl('tr');
        const estadoBadge = createEl('span', {
          className: `status-badge ${
            usuario.estado === 'Bloqueado' ? 'status-badge--blocked' : 'status-badge--active'
          }`,
          text: usuario.estado,
        });

        tr.append(
          createEl('td', { text: usuario.tipoDocumento }),
          createEl('td', { text: usuario.numeroDocumento }),
          createEl('td', { text: usuario.nombreCompleto }),
          createEl('td', { text: usuario.genero }),
          createEl('td', { text: usuario.correo }),
          createEl('td', { text: usuario.telefono }),
          createEl('td', { text: usuario.rol })
        );

        const tdEstado = createEl('td');
        tdEstado.appendChild(estadoBadge);
        tr.append(
          tdEstado,
          createEl('td', { text: usuario.motivoBloqueo || '—' })
        );

        tr.addEventListener('click', () => {
          if (selectedRowEl) {
            selectedRowEl.classList.remove('is-selected');
          }
          tr.classList.add('is-selected');
          selectedRowEl = tr;
          state.selectedUser = usuario;
          verDetalleBtn.disabled = false;
        });

        tbody.appendChild(tr);
      });
    };

    filterCard.addEventListener('submit', async (e) => {
      e.preventDefault();
      await ejecutarConsulta();
    });

    clearBtn.addEventListener('click', async () => {
      filterCard.reset();
      await ejecutarConsulta();
    });

    verDetalleBtn.addEventListener('click', async () => {
      if (!state.selectedUser) return;
      await renderUsuarioSeleccionado(
        state.selectedUser.idTipoDocumento,
        state.selectedUser.numeroDocumento
      );
    });

    await ejecutarConsulta();
  }

  async function renderUsuarioSeleccionado(idTipoDocumento, numeroDocumento) {
    clearChildren(workspace);
    alertBox.classList.add('hidden');

    let usuario;
    try {
      usuario = await obtenerDetalleUsuario(idTipoDocumento, numeroDocumento);
    } catch (err) {
      alertBox.textContent = err.message;
      alertBox.classList.remove('hidden');
      return;
    }

    const card = createEl('section', { className: 'card module-placeholder' });

    const topBar = createEl('div', { className: 'section-head' });
    const titleWrap = createEl('div');
    titleWrap.append(
      createEl('h2', { text: 'Usuario Seleccionado' }),
      createEl('p', {
        className: 'page-header__subtitle',
        text: `${usuario.nombreCompleto} · ${usuario.tipoDocumento} ${usuario.numeroDocumento}`,
      })
    );

    const estadoBadge = createEl('span', {
      className: `status-badge ${
        usuario.estado === 'Bloqueado' ? 'status-badge--blocked' : 'status-badge--active'
      }`,
      text: `Estado: ${usuario.estado}`,
    });
    topBar.append(titleWrap, estadoBadge);

    const detailGrid = createEl('div', { className: 'detail-grid' });
    const items = [
      ['Tipo de Documento', usuario.tipoDocumento],
      ['Número de Documento', usuario.numeroDocumento],
      ['Primer Nombre', usuario.primerNombre],
      ['Segundo Nombre', usuario.segundoNombre || '—'],
      ['Primer Apellido', usuario.primerApellido],
      ['Segundo Apellido', usuario.segundoApellido || '—'],
      ['Género', usuario.genero],
      ['Correo Electrónico', usuario.correo],
      ['Teléfono', usuario.telefono],
      ['Rol', usuario.rol],
      ['Estado Actual', usuario.estado],
      ['Motivo de Bloqueo', usuario.motivoBloqueo || 'N/A'],
    ];

    items.forEach(([label, val]) => {
      const box = createEl('div', { className: 'detail-item' });
      box.append(
        createEl('span', { className: 'detail-item__label', text: label }),
        createEl('span', { className: 'detail-item__value', text: val })
      );
      detailGrid.appendChild(box);
    });

    const footer = createEl('div', { className: 'form-footer-bar' });
    const backBtn = createEl('button', {
      className: 'btn btn-outline',
      text: 'Volver al Gestor',
      attrs: { type: 'button' },
    });
    backBtn.addEventListener('click', renderListadoPanel);

    const actionGroup = createEl('div', { className: 'form-footer-actions' });
    const editBtn = createEl('button', {
      className: 'btn btn-primary',
      text: 'Modificar Datos del Usuario',
      attrs: { type: 'button' },
    });
    const stateBtn = createEl('button', {
      className: 'btn btn-outline',
      text: 'Cambiar Estado de Usuario',
      attrs: { type: 'button' },
    });
    const roleBtn = createEl('button', {
      className: 'btn btn-outline',
      text: 'Cambiar Rol',
      attrs: { type: 'button' },
    });

    editBtn.addEventListener('click', () => renderModificarDatos(usuario));
    stateBtn.addEventListener('click', () => openCambiarEstadoModal(usuario));
    roleBtn.addEventListener('click', () => openCambiarRolModal(usuario));

    actionGroup.append(editBtn, stateBtn, roleBtn);
    footer.append(backBtn, actionGroup);

    card.append(topBar, detailGrid, footer);
    workspace.appendChild(card);
  }

  function renderModificarDatos(usuario) {
    clearChildren(workspace);
    alertBox.classList.add('hidden');

    const form = createEl('form', {
      className: 'form-card',
      attrs: { novalidate: 'novalidate' },
    });

    form.appendChild(createEl('h2', { text: 'Modificar Datos del Usuario (RF-04)' }));

    const secInmutable = createEl('div', { className: 'form-grid-2' });
    const tipoRo = createReadOnlyField('Tipo de Documento (Inmutable)', usuario.tipoDocumento);
    const numRo = createReadOnlyField('Número de Documento (Inmutable)', usuario.numeroDocumento);
    secInmutable.append(tipoRo, numRo);

    const controls = {};
    const gridEditable = createEl('div', { className: 'form-grid-2' });
    gridEditable.append(
      createEditableInput(controls, 'primerNombre', 'Primer Nombre *', usuario.primerNombre),
      createEditableInput(controls, 'segundoNombre', 'Segundo Nombre', usuario.segundoNombre || ''),
      createEditableInput(controls, 'primerApellido', 'Primer Apellido *', usuario.primerApellido),
      createEditableInput(controls, 'segundoApellido', 'Segundo Apellido', usuario.segundoApellido || ''),
      createEditableSelect(controls, 'idGenero', 'Género *', catalogos.generos, usuario.idGenero),
      createEditableInput(controls, 'telefono', 'Número de Teléfono *', usuario.telefono, 'tel'),
      createEditableInput(controls, 'correo', 'Correo Electrónico *', usuario.correo, 'email')
    );

    const footer = createEl('div', { className: 'form-footer-bar' });
    footer.appendChild(
      createEl('span', {
        className: 'form-footer-hint',
        text: 'El Tipo y Número de Documento permanecen bloqueados por trazabilidad.',
      })
    );

    const actions = createEl('div', { className: 'form-footer-actions' });
    const cancelBtn = createEl('button', {
      className: 'btn btn-outline',
      text: 'Cancelar',
      attrs: { type: 'button' },
    });
    const saveBtn = createEl('button', {
      className: 'btn btn-primary',
      text: 'Guardar Cambios',
      attrs: { type: 'submit' },
    });
    actions.append(cancelBtn, saveBtn);
    footer.appendChild(actions);

    form.append(secInmutable, gridEditable, footer);
    workspace.appendChild(form);

    cancelBtn.addEventListener('click', () => {
      renderUsuarioSeleccionado(usuario.idTipoDocumento, usuario.numeroDocumento);
    });

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      alertBox.classList.add('hidden');

      const values = {
        primerNombre: controls.primerNombre.input.value,
        segundoNombre: controls.segundoNombre.input.value,
        primerApellido: controls.primerApellido.input.value,
        segundoApellido: controls.segundoApellido.input.value,
        idGenero: controls.idGenero.input.value,
        correo: controls.correo.input.value,
        telefono: controls.telefono.input.value,
      };

      const validation = validateUsuarioUpdate(values);
      if (!validation.isValid) {
        Object.entries(controls).forEach(([k, f]) => {
          setFieldError(f.input, f.error, validation.errors[k] || '');
        });
        return;
      }

      saveBtn.disabled = true;
      try {
        await actualizarDatosUsuario(usuario.idTipoDocumento, usuario.numeroDocumento, {
          primerNombre: values.primerNombre.trim(),
          segundoNombre: values.segundoNombre.trim() || null,
          primerApellido: values.primerApellido.trim(),
          segundoApellido: values.segundoApellido.trim() || null,
          idGenero: Number(values.idGenero),
          correo: values.correo.trim(),
          telefono: values.telefono.trim(),
        });
        showToast('Datos de usuario actualizados exitosamente', 'success');
        await renderUsuarioSeleccionado(usuario.idTipoDocumento, usuario.numeroDocumento);
      } catch (err) {
        alertBox.textContent = err.message;
        alertBox.classList.remove('hidden');
        saveBtn.disabled = false;
      }
    });
  }

  function openCambiarEstadoModal(usuario) {
    const backdrop = createEl('div', { className: 'modal-backdrop', attrs: { role: 'dialog', 'aria-modal': 'true' } });
    const modal = createEl('form', { className: 'modal-card' });

    const modalAlert = createEl('div', { className: 'alert alert-danger hidden', attrs: { role: 'alert' } });
    const head = createEl('div', { className: 'modal-header' });
    head.appendChild(createEl('h3', { text: 'Cambiar Estado de Usuario (RF-02)' }));

    const estadoSelect = createEl('select', { className: 'form-control' });
    catalogos.estados.forEach((e) => {
      const opt = createEl('option', { text: e.nombre, attrs: { value: e.id } });
      if (e.id === usuario.idEstado) opt.selected = true;
      estadoSelect.appendChild(opt);
    });

    const motivoSelect = createEl('select', { className: 'form-control' });
    motivoSelect.appendChild(createEl('option', { text: 'Seleccione un motivo...', attrs: { value: '' } }));
    catalogos.motivosBloqueo.forEach((m) => {
      const opt = createEl('option', { text: m.nombre, attrs: { value: m.id } });
      if (m.id === usuario.idMotivoBloqueo) opt.selected = true;
      motivoSelect.appendChild(opt);
    });

    const syncMotivoState = () => {
      const selectedText = estadoSelect.options[estadoSelect.selectedIndex]?.text || '';
      const esBloqueado = selectedText.toLowerCase() === 'bloqueado';
      motivoSelect.disabled = !esBloqueado;
      if (!esBloqueado) motivoSelect.value = '';
    };
    syncMotivoState();
    estadoSelect.addEventListener('change', syncMotivoState);

    const gEstado = createEl('div', { className: 'form-group' });
    gEstado.append(createEl('label', { className: 'form-label', text: 'Estado' }), estadoSelect);

    const gMotivo = createEl('div', { className: 'form-group' });
    gMotivo.append(createEl('label', { className: 'form-label', text: 'Motivo de Bloqueo' }), motivoSelect);

    const actions = createEl('div', { className: 'form-footer-actions' });
    const cancelBtn = createEl('button', {
      className: 'btn btn-outline',
      text: 'Cancelar Cambio',
      attrs: { type: 'button' },
    });
    const saveBtn = createEl('button', {
      className: 'btn btn-primary',
      text: 'Guardar Cambio',
      attrs: { type: 'submit' },
    });
    actions.append(cancelBtn, saveBtn);

    modal.append(head, modalAlert, gEstado, gMotivo, actions);
    backdrop.appendChild(modal);
    document.body.appendChild(backdrop);

    const close = () => backdrop.remove();
    cancelBtn.addEventListener('click', close);

    modal.addEventListener('submit', async (e) => {
      e.preventDefault();
      modalAlert.classList.add('hidden');
      const selectedText = estadoSelect.options[estadoSelect.selectedIndex]?.text || '';
      const esBloqueado = selectedText.toLowerCase() === 'bloqueado';
      if (esBloqueado && !motivoSelect.value) {
        modalAlert.textContent = 'Debe seleccionar un motivo del catálogo para bloquear al usuario.';
        modalAlert.classList.remove('hidden');
        return;
      }

      saveBtn.disabled = true;
      try {
        await cambiarEstadoUsuario(usuario.idTipoDocumento, usuario.numeroDocumento, {
          idEstado: Number(estadoSelect.value),
          idMotivoBloqueo: esBloqueado ? Number(motivoSelect.value) : null,
        });
        close();
        showToast('Estado de usuario actualizado correctamente.', 'success');
        await renderUsuarioSeleccionado(usuario.idTipoDocumento, usuario.numeroDocumento);
      } catch (err) {
        modalAlert.textContent = err.message;
        modalAlert.classList.remove('hidden');
        saveBtn.disabled = false;
      }
    });
  }

  function openCambiarRolModal(usuario) {
    const backdrop = createEl('div', { className: 'modal-backdrop', attrs: { role: 'dialog', 'aria-modal': 'true' } });
    const modal = createEl('form', { className: 'modal-card' });

    const modalAlert = createEl('div', { className: 'alert alert-danger hidden', attrs: { role: 'alert' } });
    const head = createEl('div', { className: 'modal-header' });
    head.appendChild(createEl('h3', { text: 'Cambiar Rol de Usuario (RF-07)' }));

    const rolSelect = createEl('select', { className: 'form-control' });
    catalogos.roles.forEach((r) => {
      const opt = createEl('option', { text: r.nombre, attrs: { value: r.id } });
      if (r.id === usuario.idRol) opt.selected = true;
      rolSelect.appendChild(opt);
    });

    const gRol = createEl('div', { className: 'form-group' });
    gRol.append(createEl('label', { className: 'form-label', text: 'Rol asignado' }), rolSelect);

    const actions = createEl('div', { className: 'form-footer-actions' });
    const cancelBtn = createEl('button', {
      className: 'btn btn-outline',
      text: 'Cancelar',
      attrs: { type: 'button' },
    });
    const saveBtn = createEl('button', {
      className: 'btn btn-primary',
      text: 'Guardar Cambio de Rol',
      attrs: { type: 'submit' },
    });
    actions.append(cancelBtn, saveBtn);

    modal.append(head, modalAlert, gRol, actions);
    backdrop.appendChild(modal);
    document.body.appendChild(backdrop);

    const close = () => backdrop.remove();
    cancelBtn.addEventListener('click', close);

    modal.addEventListener('submit', async (e) => {
      e.preventDefault();
      modalAlert.classList.add('hidden');
      saveBtn.disabled = true;
      try {
        await cambiarRolUsuario(usuario.idTipoDocumento, usuario.numeroDocumento, rolSelect.value);
        close();
        showToast('El rol del usuario ha sido actualizado correctamente.', 'success');
        await renderUsuarioSeleccionado(usuario.idTipoDocumento, usuario.numeroDocumento);
      } catch (err) {
        modalAlert.textContent = err.message;
        modalAlert.classList.remove('hidden');
        saveBtn.disabled = false;
      }
    });
  }
}

function createFilterInput(id, labelText, placeholder) {
  const group = createEl('div', { className: 'form-group' });
  const label = createEl('label', { className: 'form-label', text: labelText, attrs: { for: id } });
  const input = createEl('input', { className: 'form-control', attrs: { id, type: 'text', placeholder } });
  group.append(label, input);
  return { group, input };
}

function createFilterSelect(id, labelText, options) {
  const group = createEl('div', { className: 'form-group' });
  const label = createEl('label', { className: 'form-label', text: labelText, attrs: { for: id } });
  const select = createEl('select', { className: 'form-control', attrs: { id } });
  select.appendChild(createEl('option', { text: 'Todos', attrs: { value: '' } }));
  options.forEach((opt) => select.appendChild(createEl('option', { text: opt.nombre, attrs: { value: opt.id } })));
  group.append(label, select);
  return { group, input: select };
}

function createReadOnlyField(labelText, value) {
  const group = createEl('div', { className: 'form-group' });
  group.append(
    createEl('label', { className: 'form-label', text: labelText }),
    createEl('input', { className: 'form-control', attrs: { type: 'text', value, disabled: 'disabled' } })
  );
  return group;
}

function createEditableInput(registry, id, labelText, value, type = 'text') {
  const group = createEl('div', { className: 'form-group' });
  const label = createEl('label', { className: 'form-label', text: labelText, attrs: { for: `edit_${id}` } });
  const input = createEl('input', {
    className: 'form-control',
    attrs: { id: `edit_${id}`, type, value: value || '' },
  });
  const error = createEl('span', { className: 'field-error field-error--danger', attrs: { 'aria-live': 'polite' } });
  group.append(label, input, error);
  registry[id] = { input, error };
  return group;
}

function createEditableSelect(registry, id, labelText, options, selectedId) {
  const group = createEl('div', { className: 'form-group' });
  const label = createEl('label', { className: 'form-label', text: labelText, attrs: { for: `edit_${id}` } });
  const select = createEl('select', { className: 'form-control', attrs: { id: `edit_${id}` } });
  options.forEach((opt) => {
    const o = createEl('option', { text: opt.nombre, attrs: { value: opt.id } });
    if (opt.id === selectedId) o.selected = true;
    select.appendChild(o);
  });
  const error = createEl('span', { className: 'field-error field-error--danger', attrs: { 'aria-live': 'polite' } });
  group.append(label, select, error);
  registry[id] = { input: select, error };
  return group;
}
