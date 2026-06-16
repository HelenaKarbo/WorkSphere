package org.example.Formularios.Logica;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ApiService.get()/post() hacen peticiones HTTP reales contra
 * dam2.colexio-karbo.com:6101, así que no se cubren aquí (requerirían un
 * servidor de pruebas o refactorizar para inyectar el HttpClient).
 *
 * Se prueban los helpers estáticos protegidos esc() y extraerString(), que son
 * accesibles directamente porque este test está en el mismo paquete.
 */
class ApiServiceTest {

    @Test
    void escEscapaComillasDoblesBarraInvertidaYControlChars() {
        assertEquals("\\\"hola\\\"", ApiService.esc("\"hola\""));
        assertEquals("a\\nb\\tc\\rd", ApiService.esc("a\nb\tc\rd"));
        assertEquals("a\\\\b", ApiService.esc("a\\b"));
    }

    @Test
    void escDevuelveCadenaVaciaParaNull() {
        assertEquals("", ApiService.esc(null));
    }

    @Test
    void extraerStringDevuelveElValorDelCampoIndicado() {
        String json = "{\"codigo\":\"ABC123\",\"otro\":\"valor\"}";

        assertEquals("ABC123", ApiService.extraerString("codigo", json));
        assertEquals("valor", ApiService.extraerString("otro", json));
    }

    @Test
    void extraerStringLanzaExcepcionSiElCampoNoExiste() {
        String json = "{\"otro\":\"valor\"}";

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> ApiService.extraerString("codigo", json));

        assertTrue(ex.getMessage().contains("codigo"));
    }
}