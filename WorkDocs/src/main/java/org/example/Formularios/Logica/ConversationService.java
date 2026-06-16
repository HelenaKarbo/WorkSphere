package org.example.Formularios.Logica;

import java.util.List;

/**
 * Servicio para crear juegos de Conversación.
 * Realiza la petición POST a: POST /api/juegos/conversacion
 *
 * La validación es síncrona (lanza RuntimeException si hay datos inválidos);
 * el envío a la red se hace en un hilo daemon.
 */
public class ConversationService extends ApiService {

    public static class Puntuador {
        public String letra, nombre, desenlace;
        public int rangoMin, rangoMax;

        public Puntuador(String letra, String nombre, int rangoMin, int rangoMax, String desenlace) {
            this.letra = letra;
            this.nombre = nombre;
            this.rangoMin = rangoMin;
            this.rangoMax = rangoMax;
            this.desenlace = desenlace;
        }
    }

    // Opciones de cada diálogo
    public static class Opcion {
        public String letra, texto, explicacion;
        public int pesoA, pesoB, pesoC;

        public Opcion(String letra, String texto, String explicacion, int pesoA, int pesoB, int pesoC) {
            this.letra = letra;
            this.texto = texto;
            this.explicacion = explicacion != null ? explicacion : "";
            this.pesoA = pesoA;
            this.pesoB = pesoB;
            this.pesoC = pesoC;
        }
    }

    // Diálogos
    public static class Dialogo {
        public String prompt;
        public List<Opcion> opciones;

        public Dialogo(String prompt, List<Opcion> opciones) {
            this.prompt = prompt;
            this.opciones = opciones;
        }
    }

    // Función asíncrona para guardar juego
    public static void guardarJuego(String titulo,
                                    String correoAutor,
                                    Integer categoriaId,
                                    List<Puntuador> puntuadores,
                                    List<Dialogo> dialogos,
                                    String despedida) {
        if (correoAutor == null) {
            correoAutor = org.example.SessionContext.getCorreo();
        }

        validar(titulo, correoAutor, puntuadores, dialogos);

        final String json = construirJson(titulo, correoAutor, categoriaId, puntuadores, dialogos, despedida);

        Thread hilo = new Thread(() -> {
            try {
                post("/juegos/conversacion", json);
            } catch (Exception e) {
                System.err.println("Error al enviar el juego: " + e.getMessage());
            }
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    // Función para validar datos antes de mandarlos
    private static void validar(String titulo, String correoAutor,
                                List<Puntuador> puntuadores, List<Dialogo> dialogos) {
        if (titulo == null || titulo.trim().isEmpty())
            throw new RuntimeException("El título es obligatorio");
        if (correoAutor == null || correoAutor.trim().isEmpty())
            throw new RuntimeException("El correo del autor es obligatorio");
        if (puntuadores == null || puntuadores.size() < 2 || puntuadores.size() > 3)
            throw new RuntimeException("Debe haber 2 o 3 puntuadores");
        if (dialogos == null || dialogos.isEmpty())
            throw new RuntimeException("Debe haber al menos un diálogo");
    }

    // Función para construir el json
    private static String construirJson(String titulo, String correoAutor, Integer categoriaId,
                                        List<Puntuador> puntuadores, List<Dialogo> dialogos,
                                        String despedida) {
        StringBuilder body = new StringBuilder();
        body.append("{");
        body.append("\"titulo\":").append(jsonString(titulo)).append(",");
        body.append("\"correo_autor\":").append(jsonString(correoAutor));

        if (categoriaId != null) {
            body.append(",\"categoria_id\":").append(categoriaId);
        }

        // Puntuadores
        body.append(",\"puntuadores\":[");
        for (int i = 0; i < puntuadores.size(); i++) {
            if (i > 0) body.append(",");
            Puntuador p = puntuadores.get(i);
            body.append("{");
            body.append("\"letra\":").append(jsonString(p.letra)).append(",");
            body.append("\"nombre\":").append(jsonString(p.nombre)).append(",");
            body.append("\"rango_min\":").append(p.rangoMin).append(",");
            body.append("\"rango_max\":").append(p.rangoMax).append(",");
            body.append("\"desenlace\":").append(jsonString(p.desenlace));
            body.append("}");
        }
        body.append("]");

        // Diálogos
        body.append(",\"dialogos\":[");
        for (int i = 0; i < dialogos.size(); i++) {
            if (i > 0) body.append(",");
            Dialogo d = dialogos.get(i);
            body.append("{");
            body.append("\"prompt\":").append(jsonString(d.prompt)).append(",");
            body.append("\"opciones\":[");
            for (int j = 0; j < d.opciones.size(); j++) {
                if (j > 0) body.append(",");
                Opcion o = d.opciones.get(j);
                body.append("{");
                body.append("\"letra\":").append(jsonString(o.letra)).append(",");
                body.append("\"texto\":").append(jsonString(o.texto)).append(",");
                body.append("\"explicacion\":").append(jsonString(o.explicacion)).append(",");
                body.append("\"peso_a\":").append(o.pesoA).append(",");
                body.append("\"peso_b\":").append(o.pesoB).append(",");
                body.append("\"peso_c\":").append(o.pesoC);
                body.append("}");
            }
            body.append("]");
            body.append("}");
        }
        body.append("]");

        if (despedida != null && !despedida.isEmpty()) {
            body.append(",\"despedida\":").append(jsonString(despedida));
        }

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