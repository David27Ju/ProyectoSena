package com.mucraft.servicio;

import com.mucraft.modelo.dto.MenuItemDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio encargado de construir el menú piramidal dinámico hasta 3 niveles según el rol (RF-05, RF-06).
 */
@Service
public class MenuService {

    /**
     * Genera el árbol de menú acumulativo de acuerdo con la jerarquía piramidal:
     * Administrador -> Supervisor -> Agente.
     */
    public List<MenuItemDTO> construirMenuPorRol(String nombreRol) {
        if (nombreRol == null) {
            return List.of();
        }

        String rolNormalizado = nombreRol.trim().toUpperCase();
        List<MenuItemDTO> menu = new ArrayList<>();

        if ("ADMINISTRADOR".equals(rolNormalizado)) {
            menu.add(construirModuloAdministrador());
        }
        if ("ADMINISTRADOR".equals(rolNormalizado) || "SUPERVISOR".equals(rolNormalizado)) {
            menu.add(construirModuloSupervisor());
        }
        if ("ADMINISTRADOR".equals(rolNormalizado)
                || "SUPERVISOR".equals(rolNormalizado)
                || "AGENTE".equals(rolNormalizado)) {
            menu.add(construirModuloAgente());
        }

        return List.copyOf(menu);
    }

    private MenuItemDTO construirModuloAdministrador() {
        return new MenuItemDTO(
                "rol-admin",
                "Administrador",
                "shield-user",
                null,
                1,
                List.of(
                        new MenuItemDTO(
                                "admin-usuarios",
                                "Usuarios",
                                "users",
                                null,
                                2,
                                List.of(
                                        new MenuItemDTO("admin-alta-usuario", "Alta Usuario", "user-plus", "#admin/usuarios/alta", 3, List.of()),
                                        new MenuItemDTO("admin-gestor-usuarios", "Gestor de usuarios", "user-cog", "#admin/usuarios/gestor", 3, List.of())
                                )
                        ),
                        new MenuItemDTO(
                                "admin-fincas",
                                "Fincas",
                                "map-pin",
                                null,
                                2,
                                List.of(
                                        new MenuItemDTO("admin-crear-finca", "Crear Finca", "plus-circle", "#admin/fincas/crear", 3, List.of()),
                                        new MenuItemDTO("admin-acceder-finca", "Acceder finca", "building", "#admin/fincas/listado", 3, List.of())
                                )
                        )
                )
        );
    }

    private MenuItemDTO construirModuloSupervisor() {
        return new MenuItemDTO(
                "rol-supervisor",
                "Supervisor",
                "user-check",
                null,
                1,
                List.of(
                        new MenuItemDTO(
                                "super-fincas",
                                "Fincas",
                                "map-pin",
                                null,
                                2,
                                List.of(
                                        new MenuItemDTO("super-acceder-finca", "Acceder finca", "building", "#supervisor/fincas/listado", 3, List.of())
                                )
                        ),
                        new MenuItemDTO(
                                "super-lotes",
                                "Lotes",
                                "layers",
                                null,
                                2,
                                List.of(
                                        new MenuItemDTO("super-crear-lote", "Creación de Lote", "plus-circle", "#supervisor/lotes/crear", 3, List.of()),
                                        new MenuItemDTO("super-modificar-lote", "Modificar Lote", "edit", "#supervisor/lotes/modificar", 3, List.of())
                                )
                        ),
                        new MenuItemDTO(
                                "super-tareas",
                                "Tareas",
                                "clipboard-list",
                                null,
                                2,
                                List.of(
                                        new MenuItemDTO("super-nueva-tarea", "Nueva Tarea", "plus-circle", "#supervisor/tareas/crear", 3, List.of()),
                                        new MenuItemDTO("super-tablero-tareas", "Tablero General", "layout-grid", "#supervisor/tareas/tablero", 3, List.of())
                                )
                        )
                )
        );
    }

    private MenuItemDTO construirModuloAgente() {
        return new MenuItemDTO(
                "rol-agente",
                "Agente",
                "user",
                null,
                1,
                List.of(
                        new MenuItemDTO(
                                "agente-tareas",
                                "Tareas",
                                "check-square",
                                null,
                                2,
                                List.of(
                                        new MenuItemDTO("agente-tareas-pendientes", "Tareas pendientes", "clock", "#agente/tareas/pendientes", 3, List.of()),
                                        new MenuItemDTO("agente-total-tareas", "Total de tareas", "list", "#agente/tareas/todas", 3, List.of())
                                )
                        ),
                        new MenuItemDTO(
                                "agente-inventario",
                                "Inventario",
                                "box",
                                null,
                                2,
                                List.of(
                                        new MenuItemDTO("agente-registro-animal", "Registro Animal", "paw", "#agente/inventario/registrar", 3, List.of()),
                                        new MenuItemDTO("agente-consultar-inventario", "Consultar Inventario", "search", "#agente/inventario/consultar", 3, List.of())
                                )
                        ),
                        new MenuItemDTO(
                                "agente-sanidad",
                                "Sanidad",
                                "heart-pulse",
                                null,
                                2,
                                List.of(
                                        new MenuItemDTO("agente-registro-clinico", "Registro Clínico", "stethoscope", "#agente/sanidad/nuevo", 3, List.of()),
                                        new MenuItemDTO("agente-historiales", "Consultar Historiales", "file-text", "#agente/sanidad/historiales", 3, List.of())
                                )
                        ),
                        new MenuItemDTO(
                                "agente-fincas",
                                "Fincas",
                                "map",
                                null,
                                2,
                                List.of(
                                        new MenuItemDTO("agente-consultar-fincas", "Consultar fincas", "compass", "#agente/fincas/consultar", 3, List.of())
                                )
                        )
                )
        );
    }
}
