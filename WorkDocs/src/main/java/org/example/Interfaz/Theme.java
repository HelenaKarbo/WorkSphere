package org.example.Interfaz;

import java.awt.*;

public class Theme {

    // ── Fondos ───────────────────────────────────────────────────────────────
    public static Color bg()        { return c(248, 249, 250); }  // #f8f9fa - Fondo principal
    public static Color bgCard()    { return c(255, 255, 255); }  // #ffffff - Cards
    public static Color bgSide()    { return c(241, 243, 245); }  // #f1f3f5 - Sidebar/Alt
    public static Color inputBg()   { return c(255, 255, 255); }  // #ffffff - Inputs

    // ── Bordes ───────────────────────────────────────────────────────────────
    public static Color border()      { return c(222, 226, 230); }  // #dee2e6 - Borde estándar
    public static Color borderFocus() { return c(13, 110, 253);  }  // #0d6efd - Borde al focus (azul)

    // ── Botón Primario (Azul Bootstrap) ──────────────────────────────────────
    public static Color btnPrimBg()    { return c(13, 110, 253);   }  // #0d6efd - Azul
    public static Color btnPrimHover() { return c(0, 84, 212);     }  // Azul más oscuro
    public static Color btnPrimFg()    { return c(255, 255, 255); }  // Blanco

    // ── Botón Secundario (Gris outline) ──────────────────────────────────────
    public static Color btnSecBorder() { return c(222, 226, 230); }  // #dee2e6 - Borde gris
    public static Color btnSecFg()     { return c(108, 117, 125); }  // #6c757d - Gris
    public static Color btnSecHoverBg(){ return c(248, 249, 250); }  // #f8f9fa - Gris muy claro
    public static Color btnSecHoverFg(){ return c(73, 80, 87);    }  // Gris más oscuro

    // ── Texto ────────────────────────────────────────────────────────────────
    public static Color textPrimary()   { return c(33, 37, 41);    }  // #212529 - Negro oscuro
    public static Color textSecondary() { return c(108, 117, 125); }  // #6c757d - Gris

    // ── Estados ──────────────────────────────────────────────────────────────
    public static Color success() { return c(25, 135, 84);   }  // #198754 - Verde
    public static Color error()   { return c(220, 53, 69);   }  // #dc3545 - Rojo
    public static Color warning() { return c(255, 193, 7);   }  // #ffc107 - Amarillo
    public static Color info()    { return c(13, 202, 240);  }  // #0dcaf0 - Cian

    // ── Fuentes ──────────────────────────────────────────────────────────────
    public static final Font F_APP   = new Font("Segoe UI", Font.BOLD,  28);
    public static final Font F_TITLE = new Font("Segoe UI", Font.BOLD,  18);
    public static final Font F_CARD  = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font F_BTN   = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font F_BODY  = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font F_LABEL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font F_SMALL = new Font("Segoe UI", Font.PLAIN, 11);

    // ── Constantes de UI ─────────────────────────────────────────────────────
    public static final int R  = 4;   // Radio de esquinas (más sutil que antes)
    public static final int IH = 36;  // Altura de inputs
    public static final int BH = 38;  // Altura de botones

    // ── Helper ───────────────────────────────────────────────────────────────
    private static Color c(int r, int g, int b) {
        return new Color(r, g, b);
    }
}