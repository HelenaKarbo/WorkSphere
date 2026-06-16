package org.example.Formularios.Logica;

import java.util.List;

/**
 * Servicio para crear juegos de Verdadero / Falso.
 * Realiza la petición POST a: POST /api/juegos/verdadero-falso
 *
 * La validación es síncrona (lanza RuntimeException si hay datos inválidos);
 * el envío a la red se hace en un hilo daemon.
 */
public class TrueFalseService extends ApiService {

    public static class PreguntaVF {
        public String enunciado;
        public boolean respuesta;
        public String explicacion;

        public PreguntaVF(String enunciado, boolean respuesta, String explicacion) {
            this.enunciado = enunciado;
            this.respuesta = respuesta;
            this.explicacion = explicacion != null ? explicacion : "";
        }
    }

    // Función para guardar el juego asíncrona
    public static void guardarJuego(String titulo,
                                    String correoAutor,
                                    Integer categoriaId,
                                    List<PreguntaVF> preguntas) {
        if (correoAutor == null) {
            correoAutor = org.example.SessionContext.getCorreo();
        }

        validar(titulo, correoAutor, preguntas);

        final String json = construirJson(titulo, correoAutor, categoriaId, preguntas);

        Thread hilo = new Thread(() -> {
            try {
                post("/juegos/verdadero-falso", json);
            } catch (Exception e) {
                System.err.println("Error al enviar el juego: " + e.getMessage());
            }
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    // Función para validar los datos del juego
    private static void validar(String titulo, String correoAutor, List<PreguntaVF> preguntas) {
        if (titulo == null || titulo.trim().isEmpty())
            throw new RuntimeException("El título es obligatorio");
        if (correoAutor == null || correoAutor.trim().isEmpty())
            throw new RuntimeException("El correo del autor es obligatorio");
        if (preguntas == null || preguntas.isEmpty())
            throw new RuntimeException("Debe haber al menos una pregunta");
        for (int i = 0; i < preguntas.size(); i++) {
            PreguntaVF p = preguntas.get(i);
            if (p.enunciado == null || p.enunciado.trim().isEmpty())
                throw new RuntimeException("Pregunta " + (i + 1) + ": el enunciado es obligatorio");
        }
    }

    // Función para construir el json
    private static String construirJson(String titulo, String correoAutor, Integer categoriaId,
                                        List<PreguntaVF> preguntas) {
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
            PreguntaVF p = preguntas.get(i);
            body.append("{");
            body.append("\"enunciado\":").append(jsonString(p.enunciado)).append(",");
            body.append("\"respuesta\":").append(p.respuesta).append(",");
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