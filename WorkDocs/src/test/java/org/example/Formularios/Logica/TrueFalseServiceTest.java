package org.example.Formularios.Logica;

import org.example.SessionContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrueFalseServiceTest {

    @BeforeEach
    @AfterEach
    void limpiarSesion() {
        SessionContext.limpiar();
    }

    @Test
    void lanzaExcepcionSiElTituloEstaVacio() {
        List<TrueFalseService.PreguntaVF> preguntas = new ArrayList<>();
        preguntas.add(new TrueFalseService.PreguntaVF("La Tierra es plana", false, null));

        assertThrows(RuntimeException.class, () ->
                TrueFalseService.guardarJuego("", "autor@correo.com", null, preguntas));
    }

    @Test
    void siNoSePasaCorreoUsaElDeLaSesionYFallaSiNoHaySesionActiva() {
        SessionContext.limpiar();

        List<TrueFalseService.PreguntaVF> preguntas = new ArrayList<>();
        preguntas.add(new TrueFalseService.PreguntaVF("La Tierra es plana", false, null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                TrueFalseService.guardarJuego("Mi juego", null, null, preguntas));

        assertTrue(ex.getMessage().toLowerCase().contains("correo"));
    }

    @Test
    void lanzaExcepcionSiNoHayPreguntas() {
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                TrueFalseService.guardarJuego("Mi juego", "autor@correo.com", null, new ArrayList<>()));

        assertTrue(ex.getMessage().toLowerCase().contains("pregunta"));
    }

    @Test
    void lanzaExcepcionSiElEnunciadoEstaVacio() {
        List<TrueFalseService.PreguntaVF> preguntas = new ArrayList<>();
        preguntas.add(new TrueFalseService.PreguntaVF("   ", true, null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                TrueFalseService.guardarJuego("Mi juego", "autor@correo.com", null, preguntas));

        assertTrue(ex.getMessage().toLowerCase().contains("enunciado"));
    }

    @Test
    void elMensajeDeErrorIndicaElNumeroDePreguntaInvalida() {
        List<TrueFalseService.PreguntaVF> preguntas = new ArrayList<>();
        preguntas.add(new TrueFalseService.PreguntaVF("Pregunta válida", true, null));
        preguntas.add(new TrueFalseService.PreguntaVF("", false, null));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                TrueFalseService.guardarJuego("Mi juego", "autor@correo.com", null, preguntas));

        assertTrue(ex.getMessage().contains("Pregunta 2"));
    }

    @Test
    void explicacionNulaSeConvierteEnCadenaVacia() {
        TrueFalseService.PreguntaVF p = new TrueFalseService.PreguntaVF("Enunciado", true, null);

        assertEquals("", p.explicacion);
    }

    @Test
    void respuestaAlmacenaElBooleanoCorrectamente() {
        TrueFalseService.PreguntaVF verdadera = new TrueFalseService.PreguntaVF("Verdad", true, "exp");
        TrueFalseService.PreguntaVF falsa = new TrueFalseService.PreguntaVF("Falso", false, "exp");

        assertTrue(verdadera.respuesta);
        assertFalse(falsa.respuesta);
    }
}