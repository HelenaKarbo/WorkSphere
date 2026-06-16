package org.example.Formularios.Logica;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * Gestor de XML para importar/exportar formularios de juegos.
 * Maneja la lectura y escritura de archivos XML con estructura estándar.
 */
public class XmlFormularioManager {

    // Función para extraer los datos del xml y leerlos
    public static Map<String, Object> leerXml(String rutaArchivo) throws Exception {
        String contenido = new String(Files.readAllBytes(Paths.get(rutaArchivo)));

        Map<String, Object> datos = new HashMap<>();

        // Extraer título
        String titulo = extraerTexto(contenido, "titulo");
        datos.put("titulo", titulo != null ? titulo : "");

        // Extraer categoría_id
        String catIdStr = extraerTexto(contenido, "categoria_id");
        Integer catId = null;
        if (catIdStr != null) {
            try {
                catId = Integer.parseInt(catIdStr.trim());
            } catch (NumberFormatException e) {
                catId = null;
            }
        }
        datos.put("categoria_id", catId);

        // Extraer despedida
        String despedida = extraerTexto(contenido, "despedida");
        datos.put("despedida", despedida != null ? despedida : "");

        // Extraer puntuadores
        List<Map<String, String>> puntuadores = extraerPuntuadores(contenido);
        datos.put("puntuadores", puntuadores);

        // Extraer items
        List<Map<String, String>> items = extraerItems(contenido);
        datos.put("items", items);

        // Extraer diálogos con sus dos opciones y pesos (conversación)
        List<Map<String, Object>> dialogos = extraerDialogos(contenido);
        datos.put("dialogos", dialogos);

        return datos;
    }

    // Función para descargar el xml
    public static String descargarTemplate(String tipoJuego) throws Exception {
        // Obtener categorías del servidor para incluirlas como comentario
        StringBuilder comentarioCategorias = new StringBuilder();
        try {
            java.util.List<org.example.Formularios.Logica.JuegosAuxService.Categoria> cats =
                    org.example.Formularios.Logica.JuegosAuxService.listarCategorias();
            if (!cats.isEmpty()) {
                comentarioCategorias.append("<!--\n  Categorías disponibles (usa el id en <categoria_id>):\n");
                for (org.example.Formularios.Logica.JuegosAuxService.Categoria c : cats) {
                    comentarioCategorias.append("    ").append(c.id).append(" - ").append(c.nombre).append("\n");
                }
                comentarioCategorias.append("-->\n");
            }
        } catch (Exception ignored) { /* Si falla la red, se omite el comentario */ }

        String xml = generarTemplate(tipoJuego);
        // Insertar el comentario justo después de la declaración <?xml ...?>
        if (comentarioCategorias.length() > 0) {
            int finDeclaracion = xml.indexOf("?>") + 2;
            xml = xml.substring(0, finDeclaracion) + "\n" + comentarioCategorias + xml.substring(finDeclaracion);
        }

        // Obtener la ruta de descargas
        String rutaDescargas = System.getProperty("user.home") + java.io.File.separator + "Downloads";

        // Crear la carpeta si no existe
        java.io.File carpetaDescargas = new java.io.File(rutaDescargas);
        if (!carpetaDescargas.exists()) {
            boolean creada = carpetaDescargas.mkdirs();
            if (!creada && !carpetaDescargas.exists()) {
                throw new Exception("No se pudo crear la carpeta Downloads: " + rutaDescargas);
            }
        }

        // Nombre del archivo
        String nombreArchivo = tipoJuego.replace("/", "_") + "_template.xml";
        String rutaCompleta = rutaDescargas + java.io.File.separator + nombreArchivo;

        try {
            // Escribir el archivo
            Files.write(Paths.get(rutaCompleta), xml.getBytes("UTF-8"));
        } catch (Exception e) {
            throw new Exception("Error al escribir el archivo XML: " + e.getMessage(), e);
        }

        return rutaCompleta;
    }

    // Según que tipo de juego generar un xml u otro.
    private static String generarTemplate(String tipoJuego) {
        switch (tipoJuego.toLowerCase()) {
            case "verdadero_falso":
                return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                        "<juego>\n" +
                        "  <titulo>Título del Juego</titulo>\n" +
                        "  <categoria_id>1</categoria_id>\n" +
                        "  <items>\n" +
                        "    <item>\n" +
                        "      <enunciado>Pregunta 1</enunciado>\n" +
                        "      <respuesta>true</respuesta>\n" +
                        "      <explicacion>Explicación adicional</explicacion>\n" +
                        "    </item>\n" +
                        "    <item>\n" +
                        "      <enunciado>Pregunta 2</enunciado>\n" +
                        "      <respuesta>false</respuesta>\n" +
                        "      <explicacion>Explicación adicional</explicacion>\n" +
                        "    </item>\n" +
                        "    <item>\n" +
                        "      <enunciado>Pregunta 2</enunciado>\n" +
                        "      <respuesta>false</respuesta>\n" +
                        "      <explicacion>Explicación adicional</explicacion>\n" +
                        "    </item>\n" +
                        "  </items>\n" +
                        "</juego>";

            case "matching":
            case "unir_conceptos":
                return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                        "<juego>\n" +
                        "  <titulo>Título del Juego</titulo>\n" +
                        "  <categoria_id>1</categoria_id>\n" +
                        "  <items>\n" +
                        "    <item>\n" +
                        "      <termino>Término 1</termino>\n" +
                        "      <definicion>Definición 1</definicion>\n" +
                        "      <explicacion>Explicación adicional</explicacion>\n" +
                        "    </item>\n" +
                        "    <item>\n" +
                        "      <termino>Término 2</termino>\n" +
                        "      <definicion>Definición 2</definicion>\n" +
                        "      <explicacion>Explicación adicional</explicacion>\n" +
                        "    </item>\n" +
                        "    <item>\n" +
                        "      <termino>Término 2</termino>\n" +
                        "      <definicion>Definición 2</definicion>\n" +
                        "      <explicacion>Explicación adicional</explicacion>\n" +
                        "    </item>\n" +
                        "  </items>\n" +
                        "</juego>";

            case "fillblank":
            case "rellenar_frases":
                return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                        "<juego>\n" +
                        "  <titulo>Título del Juego</titulo>\n" +
                        "  <categoria_id>1</categoria_id>\n" +
                        "  <items>\n" +
                        "    <item>\n" +
                        "      <frase>Escribe aquí la frase con el hueco [___]</frase>\n" +
                        "      <respuesta>Respuesta correcta</respuesta>\n" +
                        "      <explicacion>Explicación adicional</explicacion>\n" +
                        "    </item>\n" +
                        "    <item>\n" +
                        "      <frase>Otra frase con su hueco [___]</frase>\n" +
                        "      <respuesta>Respuesta correcta</respuesta>\n" +
                        "      <explicacion>Explicación adicional</explicacion>\n" +
                        "    </item>\n" +
                        "    <item>\n" +
                        "      <frase>Otra frase con su hueco [___]</frase>\n" +
                        "      <respuesta>Respuesta correcta</respuesta>\n" +
                        "      <explicacion>Explicación adicional</explicacion>\n" +
                        "    </item>\n" +
                        "  </items>\n" +
                        "</juego>";

            case "conversacion":
                return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                        "<juego>\n" +
                        "  <titulo>Título del Juego</titulo>\n" +
                        "  <categoria_id>1</categoria_id>\n" +
                        "  <despedida>Mensaje de cierre adicional</despedida>\n" +
                        "  <puntuadores>\n" +
                        "    <puntuador>\n" +
                        "      <letra>A</letra>\n" +
                        "      <nombre>Nombre del Puntuador A</nombre>\n" +
                        "      <rango_min>0</rango_min>\n" +
                        "      <rango_max>10</rango_max>\n" +
                        "      <desenlace>Desenlace si gana el Puntuador A</desenlace>\n" +
                        "    </puntuador>\n" +
                        "    <puntuador>\n" +
                        "      <letra>B</letra>\n" +
                        "      <nombre>Nombre del Puntuador B</nombre>\n" +
                        "      <rango_min>0</rango_min>\n" +
                        "      <rango_max>10</rango_max>\n" +
                        "      <desenlace>Desenlace si gana el Puntuador B</desenlace>\n" +
                        "    </puntuador>\n" +
                        "    <!-- Opcional: añade un tercer puntuador C si lo necesitas -->\n" +
                        "    <!--\n" +
                        "    <puntuador>\n" +
                        "      <letra>C</letra>\n" +
                        "      <nombre>Nombre del Puntuador C</nombre>\n" +
                        "      <rango_min>0</rango_min>\n" +
                        "      <rango_max>10</rango_max>\n" +
                        "      <desenlace>Desenlace si gana el Puntuador C</desenlace>\n" +
                        "    </puntuador>\n" +
                        "    -->\n" +
                        "  </puntuadores>\n" +
                        "  <items>\n" +
                        "    <item>\n" +
                        "      <prompt>Escribe aquí la pregunta o situación del diálogo</prompt>\n" +
                        "      <opciones>\n" +
                        "        <opcion>\n" +
                        "          <letra>A</letra>\n" +
                        "          <texto>Texto de la opción A</texto>\n" +
                        "          <explicacion>Explicación adicional</explicacion>\n" +
                        "          <peso_a>2</peso_a>\n" +
                        "          <peso_b>0</peso_b>\n" +
                        "          <peso_c>0</peso_c>\n" +
                        "        </opcion>\n" +
                        "        <opcion>\n" +
                        "          <letra>B</letra>\n" +
                        "          <texto>Texto de la opción B</texto>\n" +
                        "          <explicacion>Explicación adicional</explicacion>\n" +
                        "          <peso_a>0</peso_a>\n" +
                        "          <peso_b>2</peso_b>\n" +
                        "          <peso_c>0</peso_c>\n" +
                        "        </opcion>\n" +
                        "      </opciones>\n" +
                        "    </item>\n" +
                        "    <item>\n" +
                        "      <prompt>Segunda pregunta o situación</prompt>\n" +
                        "      <opciones>\n" +
                        "        <opcion>\n" +
                        "          <letra>A</letra>\n" +
                        "          <texto>Texto de la opción A</texto>\n" +
                        "          <explicacion>Explicación adicional</explicacion>\n" +
                        "          <peso_a>2</peso_a>\n" +
                        "          <peso_b>0</peso_b>\n" +
                        "          <peso_c>0</peso_c>\n" +
                        "        </opcion>\n" +
                        "        <opcion>\n" +
                        "          <letra>B</letra>\n" +
                        "          <texto>Texto de la opción B</texto>\n" +
                        "          <explicacion>Explicación adicional</explicacion>\n" +
                        "          <peso_a>0</peso_a>\n" +
                        "          <peso_b>2</peso_b>\n" +
                        "          <peso_c>0</peso_c>\n" +
                        "        </opcion>\n" +
                        "      </opciones>\n" +
                        "    </item>\n" +
                        "    <item>\n" +
                        "      <prompt>Escribe aquí la pregunta o situación del diálogo</prompt>\n" +
                        "      <opciones>\n" +
                        "        <opcion>\n" +
                        "          <letra>A</letra>\n" +
                        "          <texto>Texto de la opción A</texto>\n" +
                        "          <explicacion>Explicación adicional</explicacion>\n" +
                        "          <peso_a>2</peso_a>\n" +
                        "          <peso_b>0</peso_b>\n" +
                        "          <peso_c>0</peso_c>\n" +
                        "        </opcion>\n" +
                        "        <opcion>\n" +
                        "          <letra>B</letra>\n" +
                        "          <texto>Texto de la opción B</texto>\n" +
                        "          <explicacion>Explicación adicional</explicacion>\n" +
                        "          <peso_a>0</peso_a>\n" +
                        "          <peso_b>2</peso_b>\n" +
                        "          <peso_c>0</peso_c>\n" +
                        "        </opcion>\n" +
                        "      </opciones>\n" +
                        "    </item>\n" +
                        "  </items>\n" +
                        "</juego>";

            default:
                throw new IllegalArgumentException("Tipo de juego no reconocido: " + tipoJuego);
        }
    }

    // Extrar texto del xml
    private static String extraerTexto(String xml, String etiqueta) {
        String apertura = "<" + etiqueta + ">";
        String cierre = "</" + etiqueta + ">";

        int inicio = xml.indexOf(apertura);
        if (inicio == -1) return null;

        inicio += apertura.length();
        int fin = xml.indexOf(cierre, inicio);

        if (fin == -1) return null;

        return xml.substring(inicio, fin).trim();
    }

    // Extraer punturadores
    private static List<Map<String, String>> extraerPuntuadores(String xml) {
        List<Map<String, String>> lista = new ArrayList<>();

        // Trabajar solo dentro del bloque <puntuadores>...</puntuadores>
        String aperturaBloque = "<puntuadores>";
        String cierreBloque   = "</puntuadores>";
        int bloqueInicio = xml.indexOf(aperturaBloque);
        int bloqueFin    = xml.indexOf(cierreBloque);
        if (bloqueInicio == -1 || bloqueFin == -1) return lista;

        String bloque = xml.substring(bloqueInicio + aperturaBloque.length(), bloqueFin);

        int inicio = 0;
        while (true) {
            int posInicio = bloque.indexOf("<puntuador>", inicio);
            if (posInicio == -1) break;
            int posFin = bloque.indexOf("</puntuador>", posInicio);
            if (posFin == -1) break;

            String pXml = bloque.substring(posInicio + "<puntuador>".length(), posFin);
            Map<String, String> p = new HashMap<>();
            extraerCampo(pXml, "letra",     p);
            extraerCampo(pXml, "nombre",    p);
            extraerCampo(pXml, "rango_min", p);
            extraerCampo(pXml, "rango_max", p);
            extraerCampo(pXml, "desenlace", p);

            if (!p.isEmpty()) lista.add(p);
            inicio = posFin + "</puntuador>".length();
        }

        return lista;
    }

    // Extraer items
    private static List<Map<String, String>> extraerItems(String xml) {
        List<Map<String, String>> items = new ArrayList<>();

        int inicio = 0;
        while (true) {
            int posInicio = xml.indexOf("<item>", inicio);
            if (posInicio == -1) break;

            int posFin = xml.indexOf("</item>", posInicio);
            if (posFin == -1) break;

            String itemXml = xml.substring(posInicio + 6, posFin);
            Map<String, String> item = new HashMap<>();

            // Extraer todos los campos posibles
            extraerCampo(itemXml, "enunciado", item);
            extraerCampo(itemXml, "respuesta", item);
            extraerCampo(itemXml, "explicacion", item);
            extraerCampo(itemXml, "termino", item);
            extraerCampo(itemXml, "definicion", item);
            extraerCampo(itemXml, "frase", item);
            extraerCampo(itemXml, "prompt", item);
            extraerCampo(itemXml, "texto", item);
            extraerCampo(itemXml, "peso_a", item);
            extraerCampo(itemXml, "peso_b", item);
            extraerCampo(itemXml, "peso_c", item);

            if (!item.isEmpty()) {
                items.add(item);
            }

            inicio = posFin + 7;
        }

        return items;
    }

    // Extraer toda la info de los diálogos
    private static List<Map<String, Object>> extraerDialogos(String xml) {
        List<Map<String, Object>> dialogos = new ArrayList<>();

        int inicio = 0;
        while (true) {
            int posInicio = xml.indexOf("<item>", inicio);
            if (posInicio == -1) break;
            int posFin = xml.indexOf("</item>", posInicio);
            if (posFin == -1) break;

            String itemXml = xml.substring(posInicio + "<item>".length(), posFin);
            inicio = posFin + "</item>".length();

            // Solo los items con <opciones> son diálogos de conversación
            if (itemXml.indexOf("<opciones>") == -1) continue;

            Map<String, Object> dialogo = new HashMap<>();
            String prompt = extraerTexto(itemXml, "prompt");
            dialogo.put("prompt", prompt != null ? prompt : "");

            List<Map<String, String>> opciones = new ArrayList<>();
            int oInicio = 0;
            while (true) {
                int oIni = itemXml.indexOf("<opcion>", oInicio);
                if (oIni == -1) break;
                int oFin = itemXml.indexOf("</opcion>", oIni);
                if (oFin == -1) break;

                String opXml = itemXml.substring(oIni + "<opcion>".length(), oFin);
                oInicio = oFin + "</opcion>".length();

                Map<String, String> op = new HashMap<>();
                extraerCampo(opXml, "letra",       op);
                extraerCampo(opXml, "texto",       op);
                extraerCampo(opXml, "explicacion", op);
                extraerCampo(opXml, "peso_a",      op);
                extraerCampo(opXml, "peso_b",      op);
                extraerCampo(opXml, "peso_c",      op);
                opciones.add(op);
            }

            dialogo.put("opciones", opciones);
            dialogos.add(dialogo);
        }

        return dialogos;
    }

    // Extraer un campo específico del xml
    private static void extraerCampo(String itemXml, String campo, Map<String, String> item) {
        String apertura = "<" + campo + ">";
        String cierre = "</" + campo + ">";

        int inicio = itemXml.indexOf(apertura);
        if (inicio == -1) return;

        inicio += apertura.length();
        int fin = itemXml.indexOf(cierre, inicio);

        if (fin == -1) return;

        String valor = itemXml.substring(inicio, fin).trim();
        if (!valor.isEmpty()) {
            item.put(campo, valor);
        }
    }
}