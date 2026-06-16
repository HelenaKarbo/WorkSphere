package org.example;

import org.example.Formularios.Interfaz.ConversationWindow;
import org.example.Formularios.Interfaz.FillBlankWindow;
import org.example.Formularios.Interfaz.MatchingWindow;
import org.example.Formularios.Interfaz.TrueFalseWindow;
import org.example.Interfaz.Theme;
import org.example.Login.Interfaz.LoginScreen;
import org.example.SessionContext;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class MenuScreen extends JFrame {

    // Nombre del usuario que ha iniciado sesión (se muestra en el saludo)
    private final String nombreUsuario;

    // Datos de cada tarjeta
    private static final Object[][] TARJETAS = {
            {"Verdadero y Falso", "VF",
                    "Crea preguntas con respuesta verdadera o falsa y explicación extra.",
                    new Color(0x58, 0xcc, 0x02), new Color(0x1c, 0xb0, 0xf6),
                    new String[]{"Respuesta V/F", "Explicación extra", "Min. 3 preguntas"}},

            {"Unir Conceptos", "UC",
                    "Crea parejas de términos y definiciones con explicación adicional.",
                    new Color(0xff, 0x96, 0x00), new Color(0xff, 0x4b, 0x2b),
                    new String[]{"Pares termino-definicion", "Explicación adicional", "Orden aleatorio"}},

            {"Rellenar Frases", "RF",
                    "Crea frases con huecos que el usuario debe completar correctamente.",
                    new Color(0x0d, 0x6e, 0xfd), new Color(0x66, 0x10, 0xf2),
                    new String[]{"Frases incompletas", "Explicación adicional", "Completar frase"}},

            {"Conversación", "CV",
                    "Crea diálogos con opciones múltiples, puntuadores y desenlaces por rango.",
                    new Color(0xdc, 0x35, 0x45), new Color(0xff, 0x96, 0x00),
                    new String[]{"Conversación activa", "Puntuadores", "Desenlace múltiple"}},
    };

    public MenuScreen(String nombreUsuario) {
        super("WoekDocs — Menu");
        this.nombreUsuario = nombreUsuario;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        setSize((int) (pantalla.width * 0.80), (int) (pantalla.height * 0.80));
        setLocationRelativeTo(null);
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12)); // Esquinas redondeadas
        buildUI();
        addDragSupport();
    }

    private void buildUI() {
        JPanel panelRaiz = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(Theme.bg());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
            }
        };
        panelRaiz.setOpaque(false);
        setContentPane(panelRaiz);
        panelRaiz.add(buildTopBar(), BorderLayout.NORTH);
        panelRaiz.add(buildBody(), BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.setBorder(BorderFactory.createEmptyBorder(12, 18, 0, 18));

        // Lado izquierdo: "WorkDocs / Menu principal" (migas de pan)
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izquierda.setOpaque(false);
        JLabel app = styledLbl("WorkDocs", Theme.textPrimary(), new Font("Segoe UI", Font.BOLD, 12));
        JLabel separador1 = styledLbl("  /  ", Theme.textSecondary(), Theme.F_SMALL);
        JLabel pagina = styledLbl("Menu principal", Theme.textSecondary(), Theme.F_SMALL);
        izquierda.add(app);
        izquierda.add(separador1);
        izquierda.add(pagina);

        // Lado derecho: botones de cerrar sesión y cerrar app
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        derecha.setOpaque(false);

        // Cerrar sesión: limpia el contexto y vuelve al login
        JButton botonCerrarSesion = ghostBtn("Cerrar sesion");
        botonCerrarSesion.addMouseListener(hoverEffect(botonCerrarSesion));
        botonCerrarSesion.addActionListener(e -> {
            SessionContext.limpiar();
            dispose();
            new LoginScreen().setVisible(true);
        });

        // Botón "x": cierra la aplicación; en hover se pone en rojo
        JButton botonCerrar = ghostBtn("x");
        botonCerrar.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                botonCerrar.setForeground(Theme.error());
            }

            public void mouseExited(MouseEvent e) {
                botonCerrar.setForeground(Theme.textSecondary());
            }
        });
        botonCerrar.addActionListener(e -> System.exit(0));

        derecha.add(botonCerrarSesion);
        derecha.add(botonCerrar);

        barra.add(izquierda, BorderLayout.WEST);
        barra.add(derecha, BorderLayout.EAST);

        // Línea separadora bajo la barra
        JSeparator separador = new JSeparator();
        separador.setForeground(Theme.border());
        JPanel envoltorioSeparador = new JPanel(new BorderLayout());
        envoltorioSeparador.setOpaque(false);
        envoltorioSeparador.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        envoltorioSeparador.add(separador);

        // Envoltorio que une barra + separador
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setOpaque(false);
        envoltorio.add(barra, BorderLayout.CENTER);
        envoltorio.add(envoltorioSeparador, BorderLayout.SOUTH);
        return envoltorio;
    }

    private JPanel buildBody() {
        JPanel cuerpo = new JPanel(new BorderLayout());
        cuerpo.setOpaque(false);

        // Cabecera con saludo y subtítulo
        JPanel cabecera = new JPanel();
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        cabecera.setOpaque(false);
        cabecera.setBorder(BorderFactory.createEmptyBorder(28, 46, 18, 46));

        JLabel saludo = new JLabel("Bienvenido, " + nombreUsuario);
        saludo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        saludo.setForeground(Theme.textPrimary());
        saludo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel("Selecciona un módulo para crear tu actividad.");
        subtitulo.setFont(Theme.F_BODY);
        subtitulo.setForeground(Theme.textSecondary());
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        cabecera.add(saludo);
        cabecera.add(Box.createVerticalStrut(5));
        cabecera.add(subtitulo);

        // Rejilla 2x2 con una tarjeta por módulo
        JPanel rejilla = new JPanel(new GridLayout(2, 2, 20, 20));
        rejilla.setOpaque(false);
        rejilla.setBorder(BorderFactory.createEmptyBorder(6, 46, 46, 46));

        // Construye cada tarjeta a partir de los datos de TARJETAS
        for (Object[] datos : TARJETAS) {
            rejilla.add(buildCard(
                    (String) datos[0],
                    (String) datos[1],
                    (String) datos[2],
                    (Color) datos[3],
                    (Color) datos[4],
                    (String[]) datos[5]
            ));
        }

        cuerpo.add(cabecera, BorderLayout.NORTH);
        cuerpo.add(rejilla, BorderLayout.CENTER);
        return cuerpo;
    }

    private JPanel buildCard(String titulo, String textoIcono, String descripcion,
                             Color colorA, Color colorB, String[] chips) {
        // Estado de hover
        final boolean[] hover = {false};

        JPanel tarjeta = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                // Fondo blanco
                g2.setColor(Theme.bgCard());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                // Borde marcado, resaltado en hover con el color principal
                g2.setStroke(new BasicStroke(hover[0] ? 2.4f : 1.6f));
                g2.setColor(hover[0] ? colorA : Theme.border());
                g2.draw(new RoundRectangle2D.Float(0.8f, 0.8f, getWidth() - 1.6f, getHeight() - 1.6f, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tarjeta.setOpaque(false);
        tarjeta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tarjeta.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                hover[0] = true; // Activa el resaltado
                tarjeta.repaint();
            }

            public void mouseExited(MouseEvent e) {
                hover[0] = false; // Quita el resaltado
                tarjeta.repaint();
            }

            public void mouseClicked(MouseEvent e) {
                openModule(titulo); // Abre el módulo al hacer clic en la tarjeta
            }
        });

        JPanel panelCabecera = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                GradientPaint gradiente = new GradientPaint(0, 0, colorA, getWidth(), getHeight(), colorB);
                g2.setPaint(gradiente);
                // Solo redondear esquinas superiores
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight() + 16, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panelCabecera.setOpaque(false);
        panelCabecera.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0, 0, 0, 25)),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));
        panelCabecera.setPreferredSize(new Dimension(0, 78));

        // Icono circular con iniciales (círculo blanco semitransparente)
        JLabel etiquetaIcono = new JLabel(textoIcono, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(new Color(255, 255, 255, 60));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        etiquetaIcono.setFont(new Font("Segoe UI", Font.BOLD, 14));
        etiquetaIcono.setForeground(Color.WHITE);
        etiquetaIcono.setPreferredSize(new Dimension(40, 40));

        JPanel envoltorioIcono = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        envoltorioIcono.setOpaque(false);
        envoltorioIcono.add(etiquetaIcono);

        // Tag/título a la derecha del icono
        JLabel etiquetaTitulo = new JLabel(titulo);
        etiquetaTitulo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        etiquetaTitulo.setForeground(Color.WHITE);

        JPanel envoltorioTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        envoltorioTitulo.setOpaque(false);
        envoltorioTitulo.add(etiquetaIcono);
        envoltorioTitulo.add(etiquetaTitulo);

        panelCabecera.add(envoltorioTitulo, BorderLayout.WEST);

        JPanel cuerpo = new JPanel();
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        // Descripción (en HTML para que ajuste el ancho)
        JLabel etiquetaDescripcion = new JLabel("<html><div style='width:100%'>" + descripcion + "</div></html>");
        etiquetaDescripcion.setFont(Theme.F_BODY);
        etiquetaDescripcion.setForeground(Theme.textSecondary());
        etiquetaDescripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

        cuerpo.add(etiquetaDescripcion);
        cuerpo.add(Box.createVerticalStrut(14));

        // Chips de características (estilo feature-chip): punto de color + texto
        for (String chip : chips) {
            JPanel panelChip = new JPanel(new BorderLayout(8, 0));
            panelChip.setOpaque(false);
            panelChip.setAlignmentX(Component.LEFT_ALIGNMENT);
            panelChip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

            // Punto de color a la izquierda del chip
            JLabel punto = new JLabel("") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = aa(g);
                    g2.setColor(colorA);
                    int diametro = 6;
                    g2.fillOval((getWidth() - diametro) / 2, (getHeight() - diametro) / 2, diametro, diametro);
                    g2.dispose();
                }
            };
            punto.setPreferredSize(new Dimension(16, 16));

            JLabel etiquetaChip = new JLabel(chip);
            etiquetaChip.setFont(Theme.F_SMALL);
            etiquetaChip.setForeground(Theme.textSecondary());

            panelChip.add(punto, BorderLayout.WEST);
            panelChip.add(etiquetaChip, BorderLayout.CENTER);

            cuerpo.add(panelChip);
            cuerpo.add(Box.createVerticalStrut(6));
        }

        cuerpo.add(Box.createVerticalGlue()); // Empuja el separador hacia abajo

        // Separador inferior
        JSeparator separador = new JSeparator();
        separador.setForeground(Theme.border());
        separador.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separador.setAlignmentX(Component.LEFT_ALIGNMENT);
        cuerpo.add(separador);
        cuerpo.add(Box.createVerticalStrut(14));

        /* Botón "Abrir" con color del gradiente
        JButton btn = new JButton("Abrir módulo") {
            private boolean h = false;

            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) {
                        h = true;
                        repaint();
                    }

                    public void mouseExited(MouseEvent e) {
                        h = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                Color base = colorA;
                Color fill = h ? base.darker() : base;
                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), Theme.R, Theme.R));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFont(Theme.F_BTN);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(140, Theme.BH));
        btn.setPreferredSize(new Dimension(140, Theme.BH));
        btn.addActionListener(e -> openModule(title));

        body.add(btn);*/

        tarjeta.add(panelCabecera, BorderLayout.NORTH);
        tarjeta.add(cuerpo, BorderLayout.CENTER);
        return tarjeta;
    }

    // Abre la ventana del módulo según el título de la tarjeta
    private void openModule(String titulo) {
        switch (titulo) {
            case "Verdadero y Falso":
                new TrueFalseWindow(this).setVisible(true);
                break;
            case "Unir Conceptos":
                new MatchingWindow(this).setVisible(true);
                break;
            case "Rellenar Frases":
                new FillBlankWindow(this).setVisible(true);
                break;
            case "Conversación":
                new ConversationWindow(this).setVisible(true);
                break;
        }
    }

    // Crea una etiqueta con texto, color y fuente concretos
    private JLabel styledLbl(String texto, Color color, Font fuente) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente);
        etiqueta.setForeground(color);
        return etiqueta;
    }

    // Crea un botón "fantasma": sin fondo ni borde, solo texto
    private JButton ghostBtn(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(Theme.F_SMALL);
        boton.setForeground(Theme.textSecondary());
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    // Efecto hover: oscurece/aclara el texto del botón al pasar el ratón
    private MouseAdapter hoverEffect(JButton boton) {
        return new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                boton.setForeground(Theme.textPrimary());
            }

            public void mouseExited(MouseEvent e) {
                boton.setForeground(Theme.textSecondary());
            }
        };
    }

    // Crea un Graphics2D con antialiasing activado (bordes y texto suaves)
    private static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    // Permite arrastrar la ventana (sin barra de título) desde cualquier punto
    private void addDragSupport() {
        final Point[] inicio = {null}; // Punto donde se pulsó el ratón
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                inicio[0] = e.getPoint();
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (inicio[0] == null) return;
                Point posicion = getLocation();
                // Mueve la ventana según el desplazamiento del ratón
                setLocation(posicion.x + e.getX() - inicio[0].x, posicion.y + e.getY() - inicio[0].y);
            }
        });
    }
}