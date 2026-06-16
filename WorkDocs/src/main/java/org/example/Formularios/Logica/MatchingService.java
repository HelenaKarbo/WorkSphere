package org.example.Formularios.Logica;

import java.util.List;

/**
 * Servicio para crear juegos de Unir Conceptos (Matching).
 * Realiza la petición POST a: POST /api/juegos/unir-conceptos
 *
 * La validación es síncrona (lanza RuntimeException si hay datos inválidos);
 * el envío a la red se hace en un hilo daemon.
 */
public class MatchingService extends ApiService {

    public static class Pareja {
        public String term, definition, explanation;

        public Pareja(String term, String definition, String explanation) {
            this.term = term;
            this.definition = definition;
            this.explanation = explanation != null ? explanation : "";
        }
    }

    // Función para guardar juego asíncrona
    public static void guardarJuego(String titulo,
                                    String correoAutor,
                                    Integer categoriaId,
                                    List<Pareja> parejas) {
        if (correoAutor == null) {
            correoAutor = org.example.SessionContext.getCorreo();
        }

        validar(titulo, correoAutor, parejas);

        final String json = construirJson(titulo, correoAutor, categoriaId, parejas);

        Thread hilo = new Thread(() -> {
            try {
                post("/juegos/unir-conceptos", json);
            } catch (Exception e) {
                System.err.println("Error al enviar el juego: " + e.getMessage());
            }
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    // Función para validar datos del juego
    private static void validar(String titulo, String correoAutor, List<Pareja> parejas) {
        if (titulo == null || titulo.trim().isEmpty())
            throw new RuntimeException("El título es obligatorio");
        if (correoAutor == null || correoAutor.trim().isEmpty())
            throw new RuntimeException("El correo del autor es obligatorio");
        if (parejas == null || parejas.isEmpty())
            throw new RuntimeException("Debe haber al menos una pareja");
        for (int i = 0; i < parejas.size(); i++) {
            Pareja p = parejas.get(i);
            if (p.term == null || p.term.trim().isEmpty())
                throw new RuntimeException("Pareja " + (i + 1) + ": el término es obligatorio");
            if (p.definition == null || p.definition.trim().isEmpty())
                throw new RuntimeException("Pareja " + (i + 1) + ": la definición es obligatoria");
        }
    }

    // Función para conruir el json
    private static String construirJson(String titulo, String correoAutor, Integer categoriaId,
                                        List<Pareja> parejas) {
        StringBuilder body = new StringBuilder();
        body.append("{");
        body.append("\"titulo\":").append(jsonString(titulo)).append(",");
        body.append("\"correo_autor\":").append(jsonString(correoAutor));

        if (categoriaId != null) {
            body.append(",\"categoria_id\":").append(categoriaId);
        }

        body.append(",\"parejas\":[");
        for (int i = 0; i < parejas.size(); i++) {
            if (i > 0) body.append(",");
            Pareja p = parejas.get(i);
            body.append("{");
            body.append("\"termino\":").append(jsonString(p.term)).append(",");
            body.append("\"definicion\":").append(jsonString(p.definition)).append(",");
            body.append("\"explicacion\":").append(jsonString(p.explanation));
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