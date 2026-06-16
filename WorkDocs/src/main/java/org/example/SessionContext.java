package org.example;

/**
 * Contexto de sesión para mantener datos del usuario autenticado.
 * Se establece cuando el usuario inicia sesión y se limpia al cerrar sesión.
 */
public class SessionContext {

    // Datos del usuario que ha iniciado sesión (null = nadie autenticado)
    private static String usuarioAutenticado = null;
    private static String correoAutenticado = null;

    // Guarda los datos del usuario tras un login correcto
    public static void establecer(String usuario, String correo) {
        usuarioAutenticado = usuario;
        correoAutenticado = correo;
    }

    // Devuelve el nombre del usuario en sesión
    public static String getUsuario() {
        return usuarioAutenticado;
    }

    // Devuelve el correo del usuario en sesión
    public static String getCorreo() {
        return correoAutenticado;
    }

    // Borra la sesión (se usa al cerrar sesión)
    public static void limpiar() {
        usuarioAutenticado = null;
        correoAutenticado = null;
    }

    // true solo si hay usuario y correo guardados
    public static boolean estaAutenticado() {
        return usuarioAutenticado != null && correoAutenticado != null;
    }
}