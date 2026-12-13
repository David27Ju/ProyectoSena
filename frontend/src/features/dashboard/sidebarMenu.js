import { createEl, clearChildren } from '../../shared/index.js';

/**
 * Renderiza dinámicamente el menú lateral piramidal de hasta 3 niveles (RF-05, RF-06).
 */
export function renderSidebarMenu(navContainer, menuTree, onNavigate) {
  clearChildren(navContainer);

  if (!Array.isArray(menuTree) || menuTree.length === 0) {
    return;
  }

  let activeButton = null;

  const buildLevel = (items, container, depth = 1) => {
    items.forEach((item, index) => {
      const hasChildren = Array.isArray(item.hijos) && item.hijos.length > 0;
      const group = createEl('div', { className: 'menu-group' });

      const btn = createEl('button', {
        className: 'menu-btn',
        attrs: {
          type: 'button',
          'data-menu-id': item.id,
          'data-level': depth,
        },
      });

      const labelWrap = createEl('span', { className: 'menu-btn__label' });
      const bullet = createEl('span', {
        text: depth === 1 ? '◆' : depth === 2 ? '▸' : '•',
        attrs: { 'aria-hidden': 'true' },
      });
      const textSpan = createEl('span', { text: item.titulo });
      labelWrap.append(bullet, textSpan);
      btn.appendChild(labelWrap);

      if (hasChildren) {
        // Por defecto expande el último bloque o el único bloque visible para comodidad operativa
        const expandedByDefault = depth === 1 && index === menuTree.length - 1;
        btn.setAttribute('aria-expanded', String(expandedByDefault));

        const chevron = createEl('span', {
          className: 'menu-chevron',
          text: '▾',
          attrs: { 'aria-hidden': 'true' },
        });
        btn.appendChild(chevron);

        const childrenContainer = createEl('div', {
          className: `menu-children${expandedByDefault ? '' : ' is-collapsed'}`,
        });

        btn.addEventListener('click', () => {
          const isExpanded = btn.getAttribute('aria-expanded') === 'true';
          btn.setAttribute('aria-expanded', String(!isExpanded));
          childrenContainer.classList.toggle('is-collapsed', isExpanded);
        });

        buildLevel(item.hijos, childrenContainer, depth + 1);
        group.append(btn, childrenContainer);
      } else {
        btn.addEventListener('click', () => {
          if (activeButton) {
            activeButton.classList.remove('is-active');
          }
          btn.classList.add('is-active');
          activeButton = btn;
          if (typeof onNavigate === 'function') {
            onNavigate(item);
          }
        });
        group.appendChild(btn);
      }

      container.appendChild(group);
    });
  };

  buildLevel(menuTree, navContainer, 1);
}
