package org.example.Formularios.Logica;

import java.util.List;

/**
 * Servicio para crear juegos de Rellenar Frases.
 * Realiza la petición POST a: POST /api/juegos/rellenar-frases
 *
 * La validación es síncrona (lanza RuntimeException si hay datos inválidos);
 * el envío a la red se hace en un hilo daemon.
 */
public class FillBlankService extends ApiService {

    public static class PreguntaRF {
        public String frase;
        public String respuesta;
        public String explicacion;

        public PreguntaRF(String frase, String respuesta, String explicacion) {
            this.frase = frase;
            this.respuesta = respuesta;
            this.explicacion = explicacion != null ? explicacion : "";
        }
    }

    // Función asíncrona para guardar juegos
    public static void guardarJuego(String titulo,
                                    String correoAutor,
                                    Integer categoriaId,
                                    List<PreguntaRF> preguntas) {
        if (correoAutor == null) {
            correoAutor = org.example.SessionContext.getCorreo();
        }

        validar(titulo, correoAutor, preguntas);

        final String json = construirJson(titulo, correoAutor, categoriaId, preguntas);

        Thread hilo = new Thread(() -> {
            try {
                post("/juegos/rellenar-frases", json);
            } catch (Exception e) {
                System.err.println("Error al enviar el juego: " + e.getMessage());
            }
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    // Función para validar datos antes de mandarlos
    private static void validar(String titulo, String correoAutor, List<PreguntaRF> preguntas) {
        if (titulo == null || titulo.trim().isEmpty())
            throw new RuntimeException("El título es obligatorio");
        if (correoAutor == null || correoAutor.trim().isEmpty())
            throw new RuntimeException("El correo del autor es obligatorio");
        if (preguntas == null || preguntas.isEmpty())
            throw new RuntimeException("Debe haber al menos una pregunta");
        for (int i = 0; i < preguntas.size(); i++) {
            PreguntaRF p = preguntas.get(i);
            if (p.frase == null || p.frase.trim().isEmpty())
                throw new RuntimeException("Pregunta " + (i + 1) + ": la frase es obligatoria");
            if (!p.frase.contains("[___]"))
                throw new RuntimeException("Pregunta " + (i + 1) + ": debe contener [___]");
            if (p.respuesta == null || p.respuesta.trim().isEmpty())
                throw new RuntimeException("Pregunta " + (i + 1) + ": la respuesta es obligatoria");
        }
    }

    // Función para construir Json
    private static String construirJson(String titulo, String correoAutor, Integer categoriaId,
                                        List<PreguntaRF> preguntas) {
        StringBuilder body = new StringBuilder();
        body.append("{");
        body.append("\"titulo\":").append(jsonString(titulo)).append(",");
        body.append("\"correo_autor\":").append(jsonString(correoAutor));

        if (categoriaId != null) {
            body.append(",\"categoria_id\":").append(categoriaId);
        }

        body.append(",\"preguntas\":[");
        for (int i = 0; i < preguntas.size(); i++) {
            if (i > 0) body.append(",");
            PreguntaRF p = preguntas.get(i);
            body.append("{");
            body.append("\"frase\":").append(jsonString(p.frase)).append(",");
            body.append("\"respuesta\":").append(jsonString(p.respuesta)).append(",");
            body.append("\"explicacion\":").append(jsonString(p.explicacion));
            body.append("}");
        }
        body.append("]");
        body.append("}");
        return body.toString();
    }

    private static String jsonString(String valor) {
        if (valor == null) return "null";
        return "\"" + valor.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t") + "\"";
    }
}