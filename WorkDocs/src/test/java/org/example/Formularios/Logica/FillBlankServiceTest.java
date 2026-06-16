package org.example.Formularios.Logica;

import org.example.SessionContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FillBlankServiceTest {

    @BeforeEach
    @AfterEach
    void limpiarSesion() {
        SessionContext.limpiar();
    }

    @Test
    void lanzaExcepcionSiElTituloEstaVacio() {
        List<FillBlankService.PreguntaRF> preguntas = new ArrayList<>();
        preguntas.add(new FillBlankService.PreguntaRF("El cielo es [___]", "azul", null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                FillBlankService.guardarJuego("   ", "autor@correo.com", null, preguntas));

        assertTrue(ex.getMessage().toLowerCase().contains("título")
                || ex.getMessage().toLowerCase().contains("titulo"));
    }

    @Test
    void siNoSePasaCorreoUsaElDeLaSesionYFallaSiNoHaySesionActiva() {
        SessionContext.limpiar();

        List<FillBlankService.PreguntaRF> preguntas = new ArrayList<>();
        preguntas.add(new FillBlankService.PreguntaRF("El cielo es [___]", "azul", null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                FillBlankService.guardarJuego("Mi juego", null, null, preguntas));

        assertTrue(ex.getMessage().toLowerCase().contains("correo"));
    }

    @Test
    void lanzaExcepcionSiNoHayPreguntas() {
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                FillBlankService.guardarJuego("Mi juego", "autor@correo.com", null, new ArrayList<>()));

        assertTrue(ex.getMessage().toLowerCase().contains("pregunta"));
    }

    @Test
    void lanzaExcepcionSiLaFraseNoContieneElMarcadorDeHueco() {
        List<FillBlankService.PreguntaRF> preguntas = new ArrayList<>();
        preguntas.add(new FillBlankService.PreguntaRF("El cielo es azul", "azul", null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                FillBlankService.guardarJuego("Mi juego", "autor@correo.com", null, preguntas));

        assertTrue(ex.getMessage().contains("[___]"));
    }

    @Test
    void lanzaExcepcionSiLaFraseEstaVacia() {
        List<FillBlankService.PreguntaRF> preguntas = new ArrayList<>();
        preguntas.add(new FillBlankService.PreguntaRF("   ", "azul", null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                FillBlankService.guardarJuego("Mi juego", "autor@correo.com", null, preguntas));

        assertTrue(ex.getMessage().toLowerCase().contains("frase"));
    }

    @Test
    void lanzaExcepcionSiLaRespuestaEstaVacia() {
        List<FillBlankService.PreguntaRF> preguntas = new ArrayList<>();
        preguntas.add(new FillBlankService.PreguntaRF("El cielo es [___]", "   ", null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                FillBlankService.guardarJuego("Mi juego", "autor@correo.com", null, preguntas));

        assertTrue(ex.getMessage().toLowerCase().contains("respuesta"));
    }

    @Test
    void elMensajeDeErrorIndicaElNumeroDePreguntaInvalida() {
        List<FillBlankService.PreguntaRF> preguntas = new ArrayList<>();
        preguntas.add(new FillBlankService.PreguntaRF("Frase válida [___]", "valor", null));
        preguntas.add(new FillBlankService.PreguntaRF("Frase sin hueco", "valor", null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                FillBlankService.guardarJuego("Mi juego", "autor@correo.com", null, preguntas));

        assertTrue(ex.getMessage().contains("Pregunta 2"));
    }

    @Test
    void explicacionNulaSeConvierteEnCadenaVacia() {
        FillBlankService.PreguntaRF p = new FillBlankService.PreguntaRF("Frase [___]", "valor", null);

        assertEquals("", p.explicacion);
    }
}