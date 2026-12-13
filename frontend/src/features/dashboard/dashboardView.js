import {
  clearSession,
  formatCountdown,
  getMenuSession,
  getTheme,
  getToken,
  getUserSession,
  saveSession,
  setTheme,
  startSessionMonitor,
} from '../../core/index.js';
import { clearChildren, createEl, qs, showToast } from '../../shared/index.js';
import { fetchCurrentSession, logoutRequest } from '../auth/index.js';
import {
  openCambiarPasswordModal,
  renderUsuarioAltaView,
  renderUsuarioGestorView,
} from '../usuarios/index.js';
import { renderSidebarMenu } from './sidebarMenu.js';

/**
 * Inicializa el Dashboard principal autenticado de Mucraft (RF-06, RNF-03).
 */
export async function initDashboardView() {
  applyTheme(getTheme());

  if (!getToken()) {
    window.location.replace('./index.html');
    return;
  }

  let session;
  try {
    session = await fetchCurrentSession();
    saveSession(session);
  } catch {
    const cachedUser = getUserSession();
    if (!cachedUser) {
      clearSession();
      window.location.replace('./index.html?reason=expired');
      return;
    }
    session = { usuario: cachedUser, menu: getMenuSession() };
  }

  const appShell = qs('#appShell');
  const sidebarToggleBtn = qs('#sidebarToggleBtn');
  const sidebarBackdrop = qs('#sidebarBackdrop');
  const sidebarNav = qs('#sidebarNav');
  const themeToggleBtn = qs('#themeToggleBtn');
  const themeLabel = qs('#themeLabel');

  const userNameEl = qs('#topbarUserName');
  const userRoleEl = qs('#topbarUserRole');
  const userAvatarEl = qs('#topbarUserAvatar');
  const dropdownUserMeta = qs('#dropdownUserMeta');
  const userMenuTrigger = qs('#userMenuTrigger');
  const userDropdown = qs('#userDropdown');
  const changePasswordBtn = qs('#changePasswordBtn');
  const logoutBtn = qs('#logoutBtn');

  const sessionCountdownEl = qs('#sessionCountdown');
  const sessionDotEl = qs('#sessionDot');
  const mainContent = qs('#mainContent');

  const { usuario, menu } = session;
  populateUserHeader(usuario, { userNameEl, userRoleEl, userAvatarEl, dropdownUserMeta });
  updateThemeButtonLabel(themeLabel, getTheme());

  renderSidebarMenu(sidebarNav, menu, async (selectedItem) => {
    appShell.classList.remove('sidebar-mobile-open');
    await handleRouteNavigation(mainContent, selectedItem, usuario);
  });

  renderWelcomeDashboard(mainContent, usuario);

  sidebarToggleBtn.addEventListener('click', () => {
    if (window.innerWidth <= 860) {
      appShell.classList.toggle('sidebar-mobile-open');
    } else {
      appShell.classList.toggle('sidebar-collapsed');
    }
  });

  sidebarBackdrop.addEventListener('click', () => {
    appShell.classList.remove('sidebar-mobile-open');
  });

  themeToggleBtn.addEventListener('click', () => {
    const nextTheme = getTheme() === 'dark' ? 'light' : 'dark';
    setTheme(nextTheme);
    applyTheme(nextTheme);
    updateThemeButtonLabel(themeLabel, nextTheme);
  });

  userMenuTrigger.addEventListener('click', (event) => {
    event.stopPropagation();
    const isHidden = userDropdown.classList.toggle('hidden');
    userMenuTrigger.setAttribute('aria-expanded', String(!isHidden));
  });

  document.addEventListener('click', (event) => {
    if (!userDropdown.contains(event.target) && !userMenuTrigger.contains(event.target)) {
      userDropdown.classList.add('hidden');
      userMenuTrigger.setAttribute('aria-expanded', 'false');
    }
  });

  const monitor = startSessionMonitor({
    onTick: (remainingSeconds) => {
      sessionCountdownEl.textContent = formatCountdown(remainingSeconds);
      sessionDotEl.classList.toggle('is-warning', remainingSeconds <= 60);
    },
    onWarning: () => {
      showToast('Su sesión se cerrará en 1 minuto por inactividad.', 'warning', 6000);
    },
    onTimeout: () => {
      window.location.replace('./index.html?reason=inactivity');
    },
    onRefreshError: () => {
      clearSession();
      window.location.replace('./index.html?reason=expired');
    },
  });

  changePasswordBtn.addEventListener('click', () => {
    userDropdown.classList.add('hidden');
    userMenuTrigger.setAttribute('aria-expanded', 'false');
    openCambiarPasswordModal(() => monitor.stop());
  });

  logoutBtn.addEventListener('click', async () => {
    monitor.stop();
    try {
      await logoutRequest();
    } catch {
      // Se procede con el cierre local aunque falle la red
    } finally {
      clearSession();
      window.location.replace('./index.html');
    }
  });
}

async function handleRouteNavigation(mainContent, selectedItem, usuario) {
  switch (selectedItem.ruta) {
    case '#admin/usuarios/alta':
      await renderUsuarioAltaView(mainContent);
      break;
    case '#admin/usuarios/gestor':
      await renderUsuarioGestorView(mainContent);
      break;
    default:
      renderModulePreview(mainContent, selectedItem, usuario);
      break;
  }
}

function populateUserHeader(usuario, elements) {
  elements.userNameEl.textContent = usuario.nombreCompleto;
  elements.userRoleEl.textContent = usuario.rol;
  const initials = `${(usuario.primerNombre || 'U')[0]}${(usuario.primerApellido || 'M')[0]}`.toUpperCase();
  elements.userAvatarEl.textContent = initials;
  elements.dropdownUserMeta.textContent = `${usuario.tipoDocumento}: ${usuario.numeroDocumento}`;
}

function renderWelcomeDashboard(container, usuario) {
  clearChildren(container);

  const header = createEl('section', { className: 'page-header' });
  const headerLeft = createEl('div');
  const title = createEl('h1', {
    className: 'page-header__title',
    text: `Hola, ${usuario.nombreCompleto}`,
  });
  const fechaTexto = new Intl.DateTimeFormat('es-CO', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
  }).format(new Date());
  const subtitle = createEl('p', {
    className: 'page-header__subtitle',
    text: `Resumen operativo (${usuario.rol}) · ${fechaTexto}`,
  });
  headerLeft.append(title, subtitle);
  header.appendChild(headerLeft);

  const kpiGrid = createEl('section', { className: 'kpi-grid' });
  const kpis = [
    { icon: '✓', value: '0', label: 'Tareas pendientes', hint: 'Módulo de Tareas (RF-16)' },
    { icon: '☰', value: '0', label: 'Total de tareas', hint: 'Seguimiento operativo' },
    { icon: '🐄', value: '0', label: 'Animales registrados', hint: 'Inventario NFC (RF-20)' },
    { icon: '▤', value: '0', label: 'Lotes activos', hint: 'Fincas asignadas (RF-10)' },
  ];

  kpis.forEach((kpi) => {
    const card = createEl('article', { className: 'card kpi-card' });
    const iconBox = createEl('div', { className: 'kpi-icon', text: kpi.icon });
    const body = createEl('div');
    body.append(
      createEl('div', { className: 'kpi-value', text: kpi.value }),
      createEl('div', { className: 'kpi-label', text: kpi.label }),
      createEl('div', { className: 'kpi-hint', text: kpi.hint })
    );
    card.append(iconBox, body);
    kpiGrid.appendChild(card);
  });

  const banner = createEl('section', { className: 'quick-actions-banner' });
  const bannerText = createEl('div');
  bannerText.append(
    createEl('h3', { text: 'Sesión autenticada correctamente (RF-25 / RF-06)' }),
    createEl('p', {
      className: 'page-header__subtitle',
      text: `Menú lateral renderizado bajo jerarquía piramidal para el rol ${usuario.rol}.`,
    })
  );
  const badge = createEl('span', { className: 'badge-pill', text: `Estado: ${usuario.estado}` });
  banner.append(bannerText, badge);

  const columns = createEl('section', { className: 'dashboard-columns' });
  const infoCard = createEl('article', { className: 'card module-placeholder' });
  infoCard.append(
    createEl('h2', { text: 'Módulos Operativos de Mucraft' }),
    createEl('p', {
      text: 'Seleccione una opción en el menú lateral izquierdo para acceder a la gestión de usuarios, fincas, lotes, tareas, inventario animal NFC o historial clínico.',
    })
  );

  const securityCard = createEl('article', { className: 'card module-placeholder' });
  securityCard.append(
    createEl('h3', { text: 'Seguridad Activa' }),
    createEl('p', {
      className: 'page-header__subtitle',
      text: 'Protección contra fuerza bruta (5 intentos), cifrado BCrypt y cierre automático tras 15 minutos de inactividad (RNF-03).',
    })
  );

  columns.append(infoCard, securityCard);
  container.append(header, kpiGrid, banner, columns);
}

function renderModulePreview(container, menuItem, usuario) {
  clearChildren(container);

  const header = createEl('section', { className: 'page-header' });
  const left = createEl('div');
  left.append(
    createEl('h1', { className: 'page-header__title', text: menuItem.titulo }),
    createEl('p', {
      className: 'page-header__subtitle',
      text: `Ruta: ${menuItem.ruta || 'Vista operativa'} · Rol activo: ${usuario.rol}`,
    })
  );

  const backBtn = createEl('button', {
    className: 'btn btn-outline',
    text: 'Volver al resumen',
    attrs: { type: 'button' },
  });
  backBtn.addEventListener('click', () => renderWelcomeDashboard(container, usuario));
  header.append(left, backBtn);

  const card = createEl('article', { className: 'card module-placeholder' });
  card.append(
    createEl('span', { className: 'badge-pill', text: 'Módulo listo para escalar' }),
    createEl('h2', { text: `Vista "${menuItem.titulo}"` }),
    createEl('p', {
      text: 'El shell principal y el control de acceso jerárquico por rol ya están activos. Esta vista se conectará con su respectivo controlador REST en la siguiente fase de desarrollo.',
    })
  );

  container.append(header, card);
}

function applyTheme(theme) {
  document.documentElement.setAttribute('data-theme', theme);
}

function updateThemeButtonLabel(labelEl, theme) {
  labelEl.textContent = theme === 'dark' ? 'Tema Claro' : 'Tema Oscuro';
}
