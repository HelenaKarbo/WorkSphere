package org.example.Formularios.Logica;

import org.example.SessionContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MatchingServiceTest {

    @BeforeEach
    @AfterEach
    void limpiarSesion() {
        SessionContext.limpiar();
    }

    @Test
    void lanzaExcepcionSiElTituloEsNulo() {
        List<MatchingService.Pareja> parejas = new ArrayList<>();
        parejas.add(new MatchingService.Pareja("Término", "Definición", null));

        assertThrows(RuntimeException.class, () ->
                MatchingService.guardarJuego(null, "autor@correo.com", null, parejas));
    }

    @Test
    void siNoSePasaCorreoUsaElDeLaSesionYFallaSiNoHaySesionActiva() {
        SessionContext.limpiar();

        List<MatchingService.Pareja> parejas = new ArrayList<>();
        parejas.add(new MatchingService.Pareja("Término", "Definición", null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                MatchingService.guardarJuego("Mi juego", null, null, parejas));

        assertTrue(ex.getMessage().toLowerCase().contains("correo"));
    }

    @Test
    void lanzaExcepcionSiNoHayParejas() {
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                MatchingService.guardarJuego("Mi juego", "autor@correo.com", null, new ArrayList<>()));

        assertTrue(ex.getMessage().toLowerCase().contains("pareja"));
    }

    @Test
    void lanzaExcepcionSiElTerminoEstaVacio() {
        List<MatchingService.Pareja> parejas = new ArrayList<>();
        parejas.add(new MatchingService.Pareja("   ", "Definición", null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                MatchingService.guardarJuego("Mi juego", "autor@correo.com", null, parejas));

        assertTrue(ex.getMessage().toLowerCase().contains("término")
                || ex.getMessage().toLowerCase().contains("termino"));
    }

    @Test
    void lanzaExcepcionSiLaDefinicionEstaVacia() {
        List<MatchingService.Pareja> parejas = new ArrayList<>();
        parejas.add(new MatchingService.Pareja("Término", "", null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                MatchingService.guardarJuego("Mi juego", "autor@correo.com", null, parejas));

        assertTrue(ex.getMessage().toLowerCase().contains("definición")
                || ex.getMessage().toLowerCase().contains("definicion"));
    }

    @Test
    void elMensajeDeErrorIndicaElNumeroDeParejaInvalida() {
        List<MatchingService.Pareja> parejas = new ArrayList<>();
        parejas.add(new MatchingService.Pareja("Término 1", "Definición 1", null));
        parejas.add(new MatchingService.Pareja("", "Definición 2", null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                MatchingService.guardarJuego("Mi juego", "autor@correo.com", null, parejas));

        assertTrue(ex.getMessage().contains("Pareja 2"));
    }

    @Test
    void explicacionNulaSeConvierteEnCadenaVacia() {
        MatchingService.Pareja p = new MatchingService.Pareja("Término", "Definición", null);

        assertEquals("", p.explanation);
    }
}