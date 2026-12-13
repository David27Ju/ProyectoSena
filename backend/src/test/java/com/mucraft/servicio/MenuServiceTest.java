package com.mucraft.servicio;

import com.mucraft.modelo.dto.MenuItemDTO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MenuServiceTest {

    private final MenuService menuService = new MenuService();

    @Test
    void agenteSoloVeMenuAgente() {
        List<MenuItemDTO> menu = menuService.construirMenuPorRol("Agente");
        assertEquals(1, menu.size());
        assertEquals("Agente", menu.get(0).titulo());
    }

    @Test
    void supervisorVeMenuSupervisorYAgente() {
        List<MenuItemDTO> menu = menuService.construirMenuPorRol("Supervisor");
        assertEquals(2, menu.size());
        assertEquals("Supervisor", menu.get(0).titulo());
        assertEquals("Agente", menu.get(1).titulo());
    }

    @Test
    void administradorVeJerarquiaCompletaDeTresNiveles() {
        List<MenuItemDTO> menu = menuService.construirMenuPorRol("Administrador");
        assertEquals(3, menu.size());
        assertEquals("Administrador", menu.get(0).titulo());
        assertEquals("Supervisor", menu.get(1).titulo());
        assertEquals("Agente", menu.get(2).titulo());

        // Verifica profundidad de 3 niveles (Rol -> Submenú -> Acción)
        MenuItemDTO subMenuUsuarios = menu.get(0).hijos().get(0);
        assertEquals(2, subMenuUsuarios.nivel());
        assertFalse(subMenuUsuarios.hijos().isEmpty());
        assertEquals(3, subMenuUsuarios.hijos().get(0).nivel());
    }
}
