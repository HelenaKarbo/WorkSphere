package org.example.Login.Logica;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AutenticacionService delega casi toda su lógica en peticiones HTTP reales
 * contra dam2.colexio-karbo.com, por lo que login(), existeEmail(),
 * enviarCodigo() y crearUsuario() no se cubren con pruebas unitarias (requerirían
 * mockear el HttpClient estático o un servidor de pruebas).
 *
 * En cambio, sí se prueban:
 *  - generarCodigo(): método público, puro y determinista en su contrato.
 *  - extraerCampo / extraerBooleano / escapeJson: helpers privados clave para
 *    parsear las respuestas del servidor. Se accede a ellos vía reflexión.
 *    (Idealmente se extraerían a una clase utilitaria package-private para
 *    poder probarlos sin reflexión).
 */
class AutenticacionServiceTest {

    @Test
    void generarCodigoDevuelveSiempreSeisDigitosEntre100000y999999() {
        for (int i = 0; i < 100; i++) {
            String codigo = AutenticacionService.generarCodigo();

            assertEquals(6, codigo.length(), "El código debe tener 6 dígitos: " + codigo);
            assertTrue(codigo.matches("\\d{6}"), "El código debe ser numérico: " + codigo);

            int valor = Integer.parseInt(codigo);
            assertTrue(valor >= 100000 && valor <= 999999,
                    "El código debe estar en el rango [100000, 999999]: " + codigo);
        }
    }

    // ── extraerCampo ─────────────────────────────────────────────────────────

    @Test
    void extraerCampoDevuelveValorDeCampoString() throws Exception {
        String json = "{\"_id\":\"abc123\",\"nombre\":\"Ana\"}";

        assertEquals("abc123", extraerCampo(json, "_id"));
        assertEquals("Ana", extraerCampo(json, "nombre"));
    }

    @Test
    void extraerCampoDevuelveNullSiElCampoNoExiste() throws Exception {
        String json = "{\"_id\":\"abc123\"}";

        assertNull(extraerCampo(json, "email"));
    }

    @Test
    void extraerCampoDevuelveNullParaValorJsonNull() throws Exception {
        String json = "{\"nombre\":null}";

        assertNull(extraerCampo(json, "nombre"));
    }

    @Test
    void extraerCampoDevuelveValoresSinComillasParaNumerosYBooleanos() throws Exception {
        String json = "{\"edad\":30,\"validado\":true}";

        assertEquals("30", extraerCampo(json, "edad"));
        assertEquals("true", extraerCampo(json, "validado"));
    }

    // ── extraerBooleano ──────────────────────────────────────────────────────

    @ParameterizedTest
    @ValueSource(strings = {"true", "TRUE", "True"})
    void extraerBooleanoReconoceVariantesDeTrueIgnorandoMayusculas(String valor) throws Exception {
        String json = "{\"validado\":" + valor + "}";

        assertTrue(extraerBooleano(json, "validado"));
    }

    @Test
    void extraerBooleanoEsFalsoSiElCampoNoExiste() throws Exception {
        String json = "{\"otro\":true}";

        assertFalse(extraerBooleano(json, "validado"));
    }

    @Test
    void extraerBooleanoEsFalsoSiElValorEsFalse() throws Exception {
        String json = "{\"admin\":false}";

        assertFalse(extraerBooleano(json, "admin"));
    }

    // ── escapeJson ───────────────────────────────────────────────────────────

    @Test
    void escapeJsonEscapaComillasDobles() throws Exception {
        assertEquals("\\\"hola\\\"", escapeJson("\"hola\""));
    }

    @Test
    void escapeJsonEscapaSaltosDeLineaRetornosYTabulaciones() throws Exception {
        assertEquals("a\\nb\\tc\\rd", escapeJson("a\nb\tc\rd"));
    }

    @Test
    void escapeJsonEscapaBarraInvertida() throws Exception {
        assertEquals("a\\\\b", escapeJson("a\\b"));
    }

    @Test
    void escapeJsonDevuelveCadenaVaciaParaNull() throws Exception {
        assertEquals("", escapeJson(null));
    }

    // ── Helpers de reflexión ─────────────────────────────────────────────────

    private String extraerCampo(String json, String campo) throws Exception {
        Method m = AutenticacionService.class.getDeclaredMethod("extraerCampo", String.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(null, json, campo);
    }

    private boolean extraerBooleano(String json, String campo) throws Exception {
        Method m = AutenticacionService.class.getDeclaredMethod("extraerBooleano", String.class, String.class);
        m.setAccessible(true);
        return (boolean) m.invoke(null, json, campo);
    }

    private String escapeJson(String valor) throws Exception {
        Method m = AutenticacionService.class.getDeclaredMethod("escapeJson", String.class);
        m.setAccessible(true);
        return (String) m.invoke(null, valor);
    }
}