package org.example.Formularios.Logica;

import java.util.ArrayList;
import java.util.List;

public class JuegosAuxService extends ApiService {

    public static class Categoria {
        public final int    id;
        public final String nombre;

        public Categoria(int id, String nombre) {
            this.id     = id;
            this.nombre = nombre;
        }

        @Override public String toString() { return nombre; }
    }

    public static class TipoJuego {
        public final int    id;
        public final String clave;
        public final String nombre;

        public TipoJuego(int id, String clave, String nombre) {
            this.id     = id;
            this.clave  = clave;
            this.nombre = nombre;
        }

        @Override public String toString() { return nombre; }
    }

    // Obtener todas las categorías
    public static List<Categoria> listarCategorias() throws Exception {
        try {
            String json = get("/categorias");
            return parseCategorias(json);
        } catch (Exception ex) {
            try {
                // Endpoint nuevo
                String json = get("/juegos/categorias");
                return parseCategorias(json);
            } catch (Exception ex2) {
                System.err.println("Error cargando categorías: " + ex2.getMessage());
                return new ArrayList<>();
            }
        }
    }

    // Obtener los tipos de juegos
    public static List<TipoJuego> listarTipos() throws Exception {
        try {
            String json = get("/juegos/tipos");
            return parseTipos(json);
        } catch (Exception ex) {
            System.err.println("Error cargando tipos: " + ex.getMessage());
            // Retornar lista vacía si falla
            return new ArrayList<>();
        }
    }

    // Parsear categorías
    private static List<Categoria> parseCategorias(String json) {
        List<Categoria> lista = new ArrayList<>();
        for (String obj : splitObjetos(json)) {
            try {
                int id = Integer.parseInt(extraerNumero("id", obj));
                String nombre = extraerString("categoria", obj);
                lista.add(new Categoria(id, nombre));
            } catch (Exception e) {
                System.err.println("Error parseando categoría: " + e.getMessage());
            }
        }
        return lista;
    }

    // Parsear tipos de juegos
    private static List<TipoJuego> parseTipos(String json) {
        List<TipoJuego> lista = new ArrayList<>();
        for (String obj : splitObjetos(json)) {
            try {
                int    id     = Integer.parseInt(extraerNumero("id", obj));
                String clave  = extraerString("clave",  obj);
                String nombre = extraerString("nombre", obj);
                lista.add(new TipoJuego(id, clave, nombre));
            } catch (Exception e) {
                System.err.println("Error parseando tipo: " + e.getMessage());
            }
        }
        return lista;
    }

    // Dividir objetos
    static List<String> splitObjetos(String json) {
        List<String> objs = new ArrayList<>();
        int depth = 0, start = -1;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') { if (depth++ == 0) start = i; }
            else if (c == '}') { if (--depth == 0 && start != -1) objs.add(json.substring(start, i + 1)); }
        }
        return objs;
    }

    // Extrar número válido
    static String extraerNumero(String campo, String json) {
        String buscar = "\"" + campo + "\":";
        int i = json.indexOf(buscar);
        if (i == -1) throw new RuntimeException("Campo numérico '" + campo + "' no encontrado.");
        int inicio = i + buscar.length();
        while (inicio < json.length() && json.charAt(inicio) == ' ') inicio++;
        int fin = inicio;
        while (fin < json.length() && (Character.isDigit(json.charAt(fin)) || json.charAt(fin) == '-')) fin++;
        return json.substring(inicio, fin);
    }
}