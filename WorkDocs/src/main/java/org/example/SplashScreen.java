package org.example;

import org.example.Interfaz.Theme;
import org.example.Login.Interfaz.LoginScreen;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class SplashScreen extends JWindow {

    // Componentes que se actualizan mientras avanza la carga
    private JProgressBar barraProgreso;
    private JLabel etiquetaEstado;
    private JLabel etiquetaPorcentaje;
    private int progreso = 0; // 0..100

    // Mensajes que se van mostrando según el progreso
    private final String[] mensajes = {
            "Iniciando aplicación...",
            "Cargando módulos...",
            "Verificando configuración...",
            "Conectando con el servidor...",
            "Preparando interfaz...",
            "Listo."
    };

    public SplashScreen() {
        setBackground(new Color(0, 0, 0, 0)); // Fondo transparente (esquinas redondeadas)
        // La ventana ocupa el 80% de la pantalla
        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        setSize((int) (pantalla.width * 0.80), (int) (pantalla.height * 0.80));
        setLocationRelativeTo(null);
        construirUI();
    }

    private void construirUI() {
        // Panel raíz: pinta la tarjeta de fondo (sombra + relleno + borde)
        JPanel panelRaiz = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);

                // Sombra sutil
                g2.setColor(new Color(0, 0, 0, 18));
                g2.fill(new RoundRectangle2D.Float(3, 4, getWidth() - 3, getHeight() - 3, 12, 12));

                // Fondo
                g2.setColor(Theme.bgCard());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 4, getHeight() - 4, 12, 12));

                // Borde
                g2.setStroke(new BasicStroke(1.4f));
                g2.setColor(Theme.border());
                g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, getWidth() - 5, getHeight() - 5, 12, 12));

                g2.dispose();
            }
        };
        panelRaiz.setOpaque(false);

        JPanel panelCentro = new JPanel(new GridBagLayout());
        panelCentro.setOpaque(false);

        // Columna vertical con el sello y el nombre
        JPanel marca = new JPanel();
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        marca.setOpaque(false);

        // Sello circular con gradiente, mismo estilo que los iconos de MenuScreen
        JLabel sello = new JLabel("W", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                // Gradiente azul -> morado
                GradientPaint gradiente = new GradientPaint(
                        0, 0, new Color(0x0d, 0x6e, 0xfd),
                        getWidth(), getHeight(), new Color(0x66, 0x10, 0xf2));
                g2.setPaint(gradiente);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g); // Pinta la letra encima del círculo
            }
        };
        sello.setFont(new Font("Segoe UI", Font.BOLD, 26));
        sello.setForeground(Color.WHITE);
        sello.setPreferredSize(new Dimension(64, 64));
        sello.setMaximumSize(new Dimension(64, 64));
        sello.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Nombre de la app debajo del sello
        JLabel nombre = new JLabel("WorkDocs");
        nombre.setFont(Theme.F_APP);
        nombre.setForeground(Theme.textPrimary());
        nombre.setAlignmentX(Component.CENTER_ALIGNMENT);

        marca.add(sello);
        marca.add(Box.createVerticalStrut(18)); // Separación sello-nombre
        marca.add(nombre);
        marca.add(Box.createVerticalStrut(8));
        panelCentro.add(marca);

        JPanel panelInferiorExterno = new JPanel(new BorderLayout());
        panelInferiorExterno.setOpaque(false);
        panelInferiorExterno.setBorder(BorderFactory.createEmptyBorder(0, 50, 36, 50));

        JPanel panelInferior = new JPanel(new BorderLayout(0, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(Theme.bgSide());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setStroke(new BasicStroke(1f));
                g2.setColor(Theme.border());
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 10, 10));
                g2.dispose();
            }
        };
        panelInferior.setOpaque(false);
        panelInferior.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        // Fila con el texto de estado (izquierda) y el porcentaje (derecha)
        JPanel filaEstado = new JPanel(new BorderLayout());
        filaEstado.setOpaque(false);

        etiquetaEstado = new JLabel(mensajes[0]);
        etiquetaEstado.setFont(Theme.F_SMALL);
        etiquetaEstado.setForeground(Theme.textSecondary());

        etiquetaPorcentaje = new JLabel("0%");
        etiquetaPorcentaje.setFont(Theme.F_SMALL);
        etiquetaPorcentaje.setForeground(Theme.textSecondary());

        filaEstado.add(etiquetaEstado, BorderLayout.WEST);
        filaEstado.add(etiquetaPorcentaje, BorderLayout.EAST);

        // Barra de progreso
        barraProgreso = new JProgressBar(0, 100) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(Theme.bg());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 4, 4));
                float porcentaje = (float) getValue() / getMaximum();
                int anchoRelleno = (int) (getWidth() * porcentaje);
                if (anchoRelleno > 0) {
                    GradientPaint gradiente = new GradientPaint(
                            0, 0, new Color(0x0d, 0x6e, 0xfd),
                            getWidth(), 0, new Color(0x66, 0x10, 0xf2));
                    g2.setPaint(gradiente);
                    g2.fill(new RoundRectangle2D.Float(0, 0, anchoRelleno, getHeight(), 4, 4));
                }
                // Borde de la barra
                g2.setStroke(new BasicStroke(1f));
                g2.setColor(Theme.border());
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 4, 4));
                g2.dispose();
            }
        };
        barraProgreso.setPreferredSize(new Dimension(0, 8));
        barraProgreso.setBorderPainted(false);
        barraProgreso.setOpaque(false);

        panelInferior.add(filaEstado, BorderLayout.NORTH);
        panelInferior.add(barraProgreso, BorderLayout.CENTER);

        panelInferiorExterno.add(panelInferior, BorderLayout.CENTER);

        panelRaiz.add(panelCentro, BorderLayout.CENTER);
        panelRaiz.add(panelInferiorExterno, BorderLayout.SOUTH);
        setContentPane(panelRaiz);
    }

    // Muestra el splash y avanza la carga; al terminar abre el login
    public void showAndLoad() {
        setVisible(true);
        // Temporizador que incrementa el progreso cada 30 ms
        Timer temporizador = new Timer(30, null);
        temporizador.addActionListener(e -> {
            progreso++;
            barraProgreso.setValue(progreso);
            etiquetaPorcentaje.setText(progreso + "%");
            // Cambia el mensaje cada ~18% de avance
            etiquetaEstado.setText(mensajes[Math.min(progreso / 18, mensajes.length - 1)]);
            if (progreso >= 100) {
                temporizador.stop();
                // Pequeña pausa antes de cerrar el splash y abrir el login
                new Timer(300, ev -> {
                    ((Timer) ev.getSource()).stop();
                    dispose();
                    new LoginScreen().setVisible(true);
                }).start();
            }
        });
        temporizador.start();
    }

    // Crea un Graphics2D con antialiasing activado (bordes y texto suaves)
    private static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }
}