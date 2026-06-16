package org.example.Formularios.Logica;

import org.example.SessionContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * guardarJuego() valida los datos ANTES de hacer la petición POST a
 * /juegos/conversacion, así que las pruebas de validación se ejecutan sin
 * tocar la red (validar() lanza RuntimeException antes de llegar a post()).
 *
 * El camino "feliz" (POST real al servidor) no se prueba aquí.
 */
class ConversationServiceTest {

    @BeforeEach
    @AfterEach
    void limpiarSesion() {
        SessionContext.limpiar();
    }

    private List<ConversationService.Puntuador> puntuadoresValidos() {
        List<ConversationService.Puntuador> lista = new ArrayList<>();
        lista.add(new ConversationService.Puntuador("A", "Aventurero", 0, 5, "Final A"));
        lista.add(new ConversationService.Puntuador("B", "Cauteloso", 6, 10, "Final B"));
        return lista;
    }

    private List<ConversationService.Dialogo> dialogosValidos() {
        List<ConversationService.Opcion> opciones = new ArrayList<>();
        opciones.add(new ConversationService.Opcion("A", "Texto A", "Explicación A", 1, 0, 0));
        opciones.add(new ConversationService.Opcion("B", "Texto B", "Explicación B", 0, 1, 0));

        List<ConversationService.Dialogo> dialogos = new ArrayList<>();
        dialogos.add(new ConversationService.Dialogo("¿Qué haces?", opciones));
        return dialogos;
    }

    @Test
    void lanzaExcepcionSiElTituloEstaVacio() {
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                ConversationService.guardarJuego("   ", "autor@correo.com", null,
                        puntuadoresValidos(), dialogosValidos(), null));

        assertTrue(ex.getMessage().toLowerCase().contains("título")
                || ex.getMessage().toLowerCase().contains("titulo"));
    }

    @Test
    void siNoSePasaCorreoUsaElDeLaSesionYFallaSiNoHaySesionActiva() {
        SessionContext.limpiar(); // sin sesión activa

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                ConversationService.guardarJuego("Mi juego", null, null,
                        puntuadoresValidos(), dialogosValidos(), null));

        assertTrue(ex.getMessage().toLowerCase().contains("correo"));
    }

    @Test
    void lanzaExcepcionSiHayMenosDeDosPuntuadores() {
        List<ConversationService.Puntuador> unSolo = new ArrayList<>();
        unSolo.add(new ConversationService.Puntuador("A", "Único", 0, 10, "Final"));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                ConversationService.guardarJuego("Mi juego", "autor@correo.com", null,
                        unSolo, dialogosValidos(), null));

        assertTrue(ex.getMessage().toLowerCase().contains("puntuadores"));
    }

    @Test
    void lanzaExcepcionSiHayMasDeTresPuntuadores() {
        List<ConversationService.Puntuador> cuatro = new ArrayList<>();
        for (String letra : new String[]{"A", "B", "C", "D"}) {
            cuatro.add(new ConversationService.Puntuador(letra, "Nombre " + letra, 0, 10, "Final " + letra));
        }

        assertThrows(RuntimeException.class, () ->
                ConversationService.guardarJuego("Mi juego", "autor@correo.com", null,
                        cuatro, dialogosValidos(), null));
    }

    @Test
    void lanzaExcepcionSiNoHayDialogos() {
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                ConversationService.guardarJuego("Mi juego", "autor@correo.com", null,
                        puntuadoresValidos(), new ArrayList<>(), null));

        assertTrue(ex.getMessage().toLowerCase().contains("diálogo")
                || ex.getMessage().toLowerCase().contains("dialogo"));
    }

    @Test
    void puntuadorAlmacenaTodosSusCampos() {
        ConversationService.Puntuador p = new ConversationService.Puntuador("C", "Diplomático", 0, 7, "Final C");

        assertEquals("C", p.letra);
        assertEquals("Diplomático", p.nombre);
        assertEquals(0, p.rangoMin);
        assertEquals(7, p.rangoMax);
        assertEquals("Final C", p.desenlace);
    }

    @Test
    void opcionConExplicacionNulaSeConvierteEnCadenaVacia() {
        ConversationService.Opcion opcion = new ConversationService.Opcion("A", "Texto", null, 1, 0, 0);

        assertEquals("", opcion.explicacion);
        assertEquals(1, opcion.pesoA);
        assertEquals(0, opcion.pesoB);
        assertEquals(0, opcion.pesoC);
    }

    @Test
    void dialogoAlmacenaPromptYOpciones() {
        List<ConversationService.Opcion> opciones = new ArrayList<>();
        opciones.add(new ConversationService.Opcion("A", "Texto A", null, 1, 0, 0));

        ConversationService.Dialogo dialogo = new ConversationService.Dialogo("Pregunta", opciones);

        assertEquals("Pregunta", dialogo.prompt);
        assertEquals(1, dialogo.opciones.size());
    }
}