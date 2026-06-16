package org.example.Formularios.Logica;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiService {

    protected static final String BASE_URL = "http://dam2.colexio-karbo.com:6101/api";

    protected static final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .build();

    // Función para realizar un get
    protected static String get(String endpoint) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .timeout(Duration.ofSeconds(8))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400)
            throw new Exception("HTTP " + response.statusCode() + ": " + response.body());
        return response.body();
    }

    // Función para realizar un post
    protected static String post(String endpoint, String jsonBody) throws Exception {
        return enviar("POST", endpoint, jsonBody);
    }

    // Función para enviar datos
    private static String enviar(String method, String endpoint, String jsonBody) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .timeout(Duration.ofSeconds(8))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400)
            throw new Exception("HTTP " + response.statusCode() + ": " + response.body());
        return response.body();
    }

    protected static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // Función para extraer datos
    protected static String extraerString(String campo, String json) {
        String buscar = "\"" + campo + "\"";
        int i = json.indexOf(buscar);
        if (i == -1) throw new RuntimeException("Campo '" + campo + "' no encontrado en: " + json);
        int inicio = json.indexOf('"', i + buscar.length() + 1);
        int fin    = json.indexOf('"', inicio + 1);
        return json.substring(inicio + 1, fin);
    }
}
