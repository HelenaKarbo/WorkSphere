package org.example.Login.Logica;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class AutenticacionService {

    private static final String BASE_URL = "http://dam2.colexio-karbo.com:6101";
    private static final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .build();

    public static class LoginResult {
        public final boolean exitoso;
        public final String id;
        public final String email;
        public final String nombre;
        public final boolean validado;
        public final boolean admin;
        public final String mensaje;

        public LoginResult(boolean exitoso, String id, String email, String nombre,
                           boolean validado, boolean admin, String mensaje) {
            this.exitoso = exitoso;
            this.id = id;
            this.email = email;
            this.nombre = nombre;
            this.validado = validado;
            this.admin = admin;
            this.mensaje = mensaje;
        }
    }

    public static class OperationResult {
        public final boolean exitoso;
        public final String mensaje;

        public OperationResult(boolean exitoso, String mensaje) {
            this.exitoso = exitoso;
            this.mensaje = mensaje;
        }
    }

    // Callbacks para operaciones asíncronas
    public interface LoginCallback {
        void onSuccess(LoginResult result);
        void onError(String error);
    }

    public interface OperationCallback {
        void onSuccess(String mensaje);
        void onError(String error);
    }

    // Login con llamada asíncrona
    public static void loginAsync(String email, String password, LoginCallback callback) {
        Thread thread = new Thread(() -> {
            try {
                String jsonBody = String.format(
                        "{\"email\":\"%s\", \"password\":\"%s\"}",
                        escapeJson(email),
                        escapeJson(password)
                );

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/api/usuarios/login"))
                        .timeout(Duration.ofSeconds(10))
                        .header("Content-Type", "application/json")
                        .header("Accept", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                String body = response.body();

                if (response.statusCode() == 200) {
                    String id = extraerCampo(body, "_id");
                    if (id == null || id.isEmpty()) {
                        if (callback != null) callback.onError("Error: el servidor no devolvio un ID valido");
                        return;
                    }
                    String nombre = extraerCampo(body, "nombre");
                    if (nombre == null) nombre = extraerCampo(body, "name");
                    if (nombre == null || nombre.isEmpty()) {
                        nombre = email.split("@")[0];
                    }
                    boolean validado = extraerBooleano(body, "validado");
                    boolean admin = extraerBooleano(body, "admin");

                    LoginResult result = new LoginResult(true, id, email, nombre, validado, admin, "Login exitoso");
                    if (callback != null) callback.onSuccess(result);
                } else {
                    String err = extraerCampo(body, "error");
                    if (callback != null) callback.onError(err != null ? err : "Credenciales invalidas");
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (callback != null) callback.onError("No se pudo conectar con el servidor. Verifica tu conexion.");
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    // Comprobar si el email ya existe asíncrono
    public static void existeEmailAsync(String email, OperationCallback callback) {
        Thread thread = new Thread(() -> {
            try {
                String encoded = URLEncoder.encode(email, StandardCharsets.UTF_8);
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/api/usuarios/existe-email/" + encoded))
                        .timeout(Duration.ofSeconds(10))
                        .header("Accept", "application/json")
                        .GET()
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                boolean existe = extraerBooleano(response.body(), "existe");

                if (callback != null) {
                    if (existe) {
                        callback.onError("El email ya está registrado");
                    } else {
                        callback.onSuccess("Email disponible");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (callback != null) callback.onError(e.getMessage());
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    // Generar código aleatorio para el correo
    public static String generarCodigo() {
        int n = 100000 + (int) (Math.random() * 900000);
        return Integer.toString(n);
    }

    // Enviar correo con el código
    public static void enviarCodigoAsync(String nombre, String email, String codigo, boolean reenvio, OperationCallback callback) {
        Thread thread = new Thread(() -> {
            try {
                String cuerpo = reenvio
                        ? String.format("Hola %s,\\n\\nTu nuevo codigo de verificacion es: %s\\n\\nEl codigo anterior ya no es valido.",
                        nombre, codigo)
                        : String.format("Hola %s,\\n\\nTu codigo de verificacion es: %s\\n\\nIntroduce este codigo en la ventana de registro para completar tu cuenta.\\n\\nSi no has solicitado este registro, ignora este correo.",
                        nombre, codigo);

                String asunto = reenvio ? "Nuevo codigo de verificacion" : "Codigo de verificacion - Registro";

                String jsonBody = String.format(
                        "{\"destinatario\":\"%s\", \"asunto\":\"%s\", \"cuerpo\":\"%s\"}",
                        escapeJson(email),
                        escapeJson(asunto),
                        escapeJson(cuerpo).replace("\\\\n", "\\n")
                );

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/api/email/enviar"))
                        .timeout(Duration.ofSeconds(15))
                        .header("Content-Type", "application/json")
                        .header("Accept", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                boolean success = extraerBooleano(response.body(), "success");

                if (callback != null) {
                    if (success) {
                        callback.onSuccess("Codigo enviado correctamente.");
                    } else {
                        String err = extraerCampo(response.body(), "error");
                        callback.onError(err != null ? err : "No se pudo enviar el correo de verificacion.");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (callback != null) callback.onError("Error al enviar el correo de verificacion.");
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    // Crear usuario si el código está correcto
    public static void crearUsuarioAsync(String nombre, String email, String password, LoginCallback callback) {
        Thread thread = new Thread(() -> {
            try {
                String jsonBody = String.format(
                        "{\"nombre\":\"%s\", \"email\":\"%s\", \"password\":\"%s\"}",
                        escapeJson(nombre),
                        escapeJson(email),
                        escapeJson(password)
                );

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/api/usuarios"))
                        .timeout(Duration.ofSeconds(15))
                        .header("Content-Type", "application/json")
                        .header("Accept", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                String body = response.body();

                if (response.statusCode() < 200 || response.statusCode() >= 300) {
                    String err = extraerCampo(body, "error");
                    if (callback != null) callback.onError(err != null ? err : "Error al crear el usuario.");
                    return;
                }

                String usuarioId = extraerCampo(body, "usuarioId");
                if (usuarioId == null || usuarioId.isEmpty()) {
                    if (callback != null) callback.onError("Error: no se recibio el ID del usuario.");
                    return;
                }

                // Recuperar el usuario creado
                HttpRequest getReq = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/api/usuarios/" + usuarioId))
                        .timeout(Duration.ofSeconds(10))
                        .header("Accept", "application/json")
                        .GET()
                        .build();

                HttpResponse<String> getResp = httpClient.send(getReq, HttpResponse.BodyHandlers.ofString());
                String getBody = getResp.body();

                String id = extraerCampo(getBody, "_id");
                if (id == null || id.isEmpty()) {
                    if (callback != null) callback.onError("Error: el usuario no tiene un ID valido.");
                    return;
                }

                String nombreFinal = extraerCampo(getBody, "nombre");
                if (nombreFinal == null) nombreFinal = nombre;
                boolean validado = extraerBooleano(getBody, "validado");
                boolean admin = extraerBooleano(getBody, "admin");

                LoginResult result = new LoginResult(true, id, email, nombreFinal, validado, admin, "Cuenta creada correctamente.");
                if (callback != null) callback.onSuccess(result);

            } catch (Exception e) {
                e.printStackTrace();
                if (callback != null) callback.onError("Error al crear el usuario.");
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static String extraerCampo(String json, String campo) {
        if (json == null) return null;
        try {
            String key = "\"" + campo + "\"";
            int idx = json.indexOf(key);
            if (idx == -1) return null;

            int colon = json.indexOf(':', idx + key.length());
            if (colon == -1) return null;

            int i = colon + 1;
            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;

            if (i < json.length() && json.charAt(i) == '"') {
                int inicio = i + 1;
                int fin = json.indexOf('"', inicio);
                while (fin > 0 && json.charAt(fin - 1) == '\\') {
                    fin = json.indexOf('"', fin + 1);
                }
                if (fin == -1) return null;
                return json.substring(inicio, fin);
            } else {
                // Valor sin comillas
                int fin = i;
                while (fin < json.length() && ",}]".indexOf(json.charAt(fin)) == -1) fin++;
                String val = json.substring(i, fin).trim();
                return val.equals("null") ? null : val;
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean extraerBooleano(String json, String campo) {
        String v = extraerCampo(json, campo);
        return v != null && v.equalsIgnoreCase("true");
    }
}