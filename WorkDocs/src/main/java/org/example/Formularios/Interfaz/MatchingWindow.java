package org.example.Formularios.Interfaz;

import org.example.Interfaz.RoundedComponents;
import org.example.Interfaz.RoundedComponents.*;
import org.example.Interfaz.Theme;
import org.example.Formularios.Logica.JuegosAuxService;
import org.example.Formularios.Logica.JuegosAuxService.Categoria;
import org.example.Formularios.Logica.MatchingService;
import org.example.Formularios.Logica.MatchingService.Pareja;
import org.example.Formularios.Logica.XmlFormularioManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Formulario para crear juegos de Unir Conceptos.
 *
 * Cambios respecto a la versión original:
 *  - Campo "Correo del autor" (editable).
 *  - Selector de categoría poblado desde el servidor.
 *  - Mínimo 3 parejas, máximo 10.
 *  - Guardar envía los datos al servidor vía MatchingService.
 */
public class MatchingWindow extends JFrame {

    // ── Constantes ────────────────────────────────────────────────────────────
    // Número mínimo y máximo de parejas permitidas
    private static final int MIN_P = 3;
    private static final int MAX_P = 10;

    // ── Modelo ────────────────────────────────────────────────────────────────
    // Clase interna que guarda los datos de una pareja
    private static class Pair {
        RoundedField term, definition, explanation; // término, definición y explicación
        JPanel       panel;                         // panel que contiene los campos
    }

    // ── Estado ────────────────────────────────────────────────────────────────
    // Lista de todas las parejas
    private final List<Pair>     pairs     = new ArrayList<>();
    // Panel donde se muestran las parejas
    private JPanel               pairsPanel;
    // Scroll para desplazarse por las parejas
    private JScrollPane          scroll;
    // Contador para numerar las parejas
    private int                  pairCount = 0;

    // Campos principales del formulario
    private RoundedField         gameTitleField;   // título del juego
    private RoundedField         correoField;      // correo del autor
    private JComboBox<Categoria> categoriaCombo;   // selector de categoría
    private SecondaryButton      addBtn;           // botón para añadir parejas

    // ── Constructor ───────────────────────────────────────────────────────────
    public MatchingWindow(JFrame parent) {
        super("Demo — Unir Conceptos");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        Dimension sc = Toolkit.getDefaultToolkit().getScreenSize();
        int w = (int)(sc.width * 0.72), h = (int)(sc.height * 0.82);
        setSize(w, h);
        setLocationRelativeTo(parent);
        setShape(new RoundRectangle2D.Double(0, 0, w, h, 12, 12));
        buildUI();

        // Si el usuario tiene sesión iniciada, rellenamos el correo automáticamente
        String correoSessionContext = org.example.SessionContext.getCorreo();
        if (correoSessionContext != null && !correoSessionContext.isEmpty()) {
            correoField.setText(correoSessionContext);
            correoField.setEditable(false);
        }

        // Creamos las parejas mínimas al abrir la ventana
        for (int i = 0; i < MIN_P; i++) addPair();
        cargarCategorias();
        addDragSupport();
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    // Construye la ventana principal con sus tres secciones
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(Theme.bg());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
            }
        };
        root.setOpaque(false);
        setContentPane(root);
        root.add(buildTopBar(),    BorderLayout.NORTH);
        root.add(buildCenter(),    BorderLayout.CENTER);
        root.add(buildBottomBar(), BorderLayout.SOUTH);
    }

    // Barra superior con el título y botón cerrar
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(12, 18, 0, 18));

        JLabel title = new JLabel("Demo  /  Unir Conceptos");
        title.setFont(Theme.F_LABEL);
        title.setForeground(Theme.textSecondary());

        JButton closeBtn = ghostBtn("x");
        closeBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { closeBtn.setForeground(Theme.error()); }
            public void mouseExited (MouseEvent e) { closeBtn.setForeground(Theme.textSecondary()); }
        });
        closeBtn.addActionListener(e -> dispose());

        bar.add(title,    BorderLayout.WEST);
        bar.add(closeBtn, BorderLayout.EAST);
        return wrapWithSep(bar);
    }

    // Zona central del formulario con todos los campos
    private JPanel buildCenter() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(20, 28, 10, 28));

        // ── Fila con título, correo y categoría ────────────────────────────────
        JPanel metaRow = new JPanel(new GridLayout(1, 3, 14, 0));
        metaRow.setOpaque(false);
        metaRow.setBorder(new EmptyBorder(0, 0, 14, 0));

        // Bloque del título
        JPanel titleBlock = metaBlock("Titulo de la actividad", true);
        gameTitleField = new RoundedField("Escribe el titulo de la actividad...");
        titleBlock.add(gameTitleField, BorderLayout.CENTER);

        // Bloque del correo
        JPanel correoBlock = metaBlock("Correo del autor", false);
        correoField = new RoundedField("autor@ejemplo.com");
        correoBlock.add(correoField, BorderLayout.CENTER);

        // Bloque de la categoría
        JPanel catBlock = metaBlock("Categoría", false);
        categoriaCombo = new JComboBox<>();
        categoriaCombo.addItem(new Categoria(0, "Cargando..."));
        categoriaCombo.setEnabled(false);
        categoriaCombo.setFont(Theme.F_BODY);
        categoriaCombo.setBackground(Theme.inputBg());
        categoriaCombo.setForeground(Theme.textPrimary());
        categoriaCombo.setFocusable(false);
        categoriaCombo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.border(), 1, true),
                BorderFactory.createEmptyBorder(2, 10, 2, 6)
        ));
        categoriaCombo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton b = new JButton("▼");
                b.setFont(Theme.F_LABEL);
                b.setForeground(Theme.textSecondary());
                b.setBackground(Theme.inputBg());
                b.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 10));
                b.setFocusPainted(false);
                b.setContentAreaFilled(false);
                b.setOpaque(false);
                b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                return b;
            }
        });
        catBlock.add(categoriaCombo, BorderLayout.CENTER);

        metaRow.add(titleBlock);
        metaRow.add(correoBlock);
        metaRow.add(catBlock);

        // ── Cabeceras de columnas ─────────────────────────────────────────────
        JPanel colHeader = new JPanel(new GridLayout(1, 3, 12, 0));
        colHeader.setOpaque(false);
        colHeader.setBorder(new EmptyBorder(0, 0, 6, 0));
        colHeader.add(colLabel("Termino / Concepto"));
        colHeader.add(colLabel("Definicion / Par"));
        colHeader.add(colLabel("Explicacion adicional"));

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setOpaque(false);
        topSection.add(metaRow,   BorderLayout.NORTH);
        topSection.add(colHeader, BorderLayout.SOUTH);

        // ── Lista de parejas con scroll ──────────────────────────────────────
        pairsPanel = new JPanel();
        pairsPanel.setLayout(new BoxLayout(pairsPanel, BoxLayout.Y_AXIS));
        pairsPanel.setOpaque(false);

        scroll = new JScrollPane(pairsPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        styleScrollBar(scroll);

        outer.add(topSection, BorderLayout.NORTH);
        outer.add(scroll,     BorderLayout.CENTER);
        return outer;
    }

    // Barra inferior con los botones de acción
    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 18, 4, 18));

        SecondaryButton templateBtn = new SecondaryButton("Abrir plantilla");
        addBtn = new SecondaryButton("+ Agregar pareja");
        PrimaryButton saveBtn = new PrimaryButton("Guardar actividad");
        templateBtn.setPreferredSize(new Dimension(140, Theme.BH));
        addBtn     .setPreferredSize(new Dimension(150, Theme.BH));
        saveBtn    .setPreferredSize(new Dimension(140, Theme.BH));

        // Asignamos acciones a los botones
        addBtn .addActionListener(e -> addPair());
        saveBtn.addActionListener(e -> saveGame());
        templateBtn.addActionListener(e -> mostrarMenuPlantilla(templateBtn));

        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.border());
        JPanel sw = new JPanel(new BorderLayout());
        sw.setOpaque(false);
        sw.setBorder(new EmptyBorder(0, 18, 0, 18));
        sw.add(sep);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(sw,  BorderLayout.NORTH);
        wrap.add(bar, BorderLayout.CENTER);

        bar.add(templateBtn);
        bar.add(addBtn);
        bar.add(saveBtn);
        return wrap;
    }

    // ── Plantilla XML ─────────────────────────────────────────────────────────
    // Muestra un menú emergente con opciones de plantilla
    private void mostrarMenuPlantilla(JComponent origen) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem descargar = new JMenuItem("Descargar plantilla XML");
        JMenuItem importar  = new JMenuItem("Importar XML...");
        descargar.addActionListener(ev -> descargarPlantilla());
        importar .addActionListener(ev -> importarXml());
        menu.add(descargar);
        menu.add(importar);
        menu.show(origen, 0, -menu.getPreferredSize().height);
    }

    // Descarga una plantilla XML vacía
    private void descargarPlantilla() {
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return XmlFormularioManager.descargarTemplate("unir_conceptos");
            }
            @Override protected void done() {
                try {
                    showMsg("Plantilla guardada en:\n" + get() +
                            "\n\nNo modifiques el nombre del archivo, debe coincidir " +
                            "con el título de la actividad para poder importarlo después.", true);
                }
                catch (Exception ex) { showMsg("Error al descargar plantilla:\n" + ex.getMessage(), false); }
            }
        }.execute();
    }

    // Importa un archivo XML y rellena el formulario
    private void importarXml() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos XML (*.xml)", "xml"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.io.File archivo = fc.getSelectedFile();
        String nombreFichero = archivo.getName().replaceFirst("(?i)\\.xml$", "");
        new SwingWorker<java.util.Map<String, Object>, Void>() {
            @Override protected java.util.Map<String, Object> doInBackground() throws Exception {
                return XmlFormularioManager.leerXml(archivo.getAbsolutePath());
            }
            @Override protected void done() {
                try { rellenarDesdeXml(get(), nombreFichero); }
                catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    showMsg("Error al leer el XML:\n" + msg, false);
                }
            }
        }.execute();
    }

    // Rellena el formulario con los datos del XML
    @SuppressWarnings("unchecked")
    private void rellenarDesdeXml(java.util.Map<String, Object> datos, String nombreFichero) {
        String titulo = (String) datos.get("titulo");

        // Comprobamos que el nombre del fichero coincida con el título actual
        String tituloActual = gameTitleField.getText().trim();
        if (!tituloActual.isEmpty() && !nombreFichero.equalsIgnoreCase(tituloActual)) {
            showMsg("El XML no corresponde a este formulario.\n" +
                    "Título esperado: \"" + tituloActual + "\"\n" +
                    "Nombre del fichero: \"" + nombreFichero + "\"", false);
            return;
        }

        // Rellenamos el título
        if (titulo != null && !titulo.isEmpty()) gameTitleField.setText(titulo);

        // Seleccionamos la categoría si coincide
        Integer catId = (Integer) datos.get("categoria_id");
        if (catId != null && catId > 0) {
            for (int i = 0; i < categoriaCombo.getItemCount(); i++) {
                if (categoriaCombo.getItemAt(i).id == catId) { categoriaCombo.setSelectedIndex(i); break; }
            }
        }

        // Obtenemos la lista de items del XML
        List<java.util.Map<String, String>> items =
                (List<java.util.Map<String, String>>) datos.get("items");
        if (items == null || items.isEmpty()) { showMsg("El XML no contiene items.", false); return; }

        // Limpiamos las parejas existentes
        pairs.clear();
        pairsPanel.removeAll();
        pairCount = 0;

        // Cargamos cada item como una nueva pareja
        int cargadas = 0;
        for (java.util.Map<String, String> item : items) {
            if (cargadas >= MAX_P) break;
            String termino    = item.get("termino");
            String definicion = item.get("definicion");
            if (termino == null || definicion == null) continue;
            addPair();
            Pair p = pairs.get(pairs.size() - 1);
            p.term      .setText(termino);
            p.definition.setText(definicion);
            String exp = item.get("explicacion");
            if (exp != null && !exp.isEmpty()) p.explanation.setText(exp);
            cargadas++;
        }

        // Aseguramos el mínimo de parejas
        while (pairs.size() < MIN_P) addPair();
        pairsPanel.revalidate();
        pairsPanel.repaint();
        showMsg("XML importado: " + cargadas + " pareja(s) cargada(s).", true);
    }

    // ── Categorías ────────────────────────────────────────────────────────────
    // Carga las categorías desde el servidor
    private void cargarCategorias() {
        new SwingWorker<List<Categoria>, Void>() {
            @Override protected List<Categoria> doInBackground() throws Exception {
                return JuegosAuxService.listarCategorias();
            }
            @Override protected void done() {
                try {
                    List<Categoria> lista = get();
                    categoriaCombo.removeAllItems();
                    categoriaCombo.addItem(new Categoria(0, "Sin categoría"));
                    for (Categoria c : lista) categoriaCombo.addItem(c);
                } catch (Exception ignored) {
                    categoriaCombo.removeAllItems();
                    categoriaCombo.addItem(new Categoria(0, "Sin categoría"));
                }
                categoriaCombo.setEnabled(true);
            }
        }.execute();
    }

    // ── Gestión de parejas ────────────────────────────────────────────────────
    // Añade una nueva pareja al formulario
    private void addPair() {
        if (pairs.size() >= MAX_P) return;
        pairCount++;
        Pair p = new Pair();

        // Panel con bordes redondeados para cada pareja
        JPanel row = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(Theme.bgCard());
                g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                g2.setStroke(new BasicStroke(1.4f));
                g2.setColor(Theme.border());
                g2.draw(new RoundRectangle2D.Float(0.7f,0.7f,getWidth()-1.4f,getHeight()-1.4f,8,8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        row.setLayout(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        // Cabecera: número y botón eliminar
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(10, 14, 4, 14));

        JLabel numLbl = new JLabel("Pareja " + pairCount);
        numLbl.setFont(Theme.F_CARD);
        numLbl.setForeground(Theme.textPrimary());

        JButton delBtn = ghostBtn("Eliminar");
        delBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { delBtn.setForeground(Theme.error()); }
            public void mouseExited (MouseEvent e) { delBtn.setForeground(Theme.textSecondary()); }
        });
        delBtn.addActionListener(e -> {
            if (pairs.size() <= MIN_P) { showMsg("Mínimo " + MIN_P + " parejas.", false); return; }
            removePair(p);
        });

        header.add(numLbl, BorderLayout.WEST);
        header.add(delBtn, BorderLayout.EAST);

        // Campos de la pareja
        JPanel fields = new JPanel(new GridLayout(1, 3, 12, 0));
        fields.setOpaque(false);
        fields.setBorder(new EmptyBorder(4, 14, 14, 14));

        p.term        = new RoundedField("Concepto o termino...");
        p.definition  = new RoundedField("Definicion o par...");
        p.explanation = new RoundedField("Explicacion adicional...");

        fields.add(p.term);
        fields.add(p.definition);
        fields.add(p.explanation);

        row.add(header, BorderLayout.NORTH);
        row.add(fields, BorderLayout.CENTER);

        p.panel = row;
        pairs.add(p);
        pairsPanel.add(row);
        pairsPanel.add(Box.createVerticalStrut(10));
        pairsPanel.revalidate();
        pairsPanel.repaint();

        // Deshabilitamos el botón si llegamos al máximo
        if (addBtn != null) addBtn.setEnabled(pairs.size() < MAX_P);

        // Hacemos scroll al final para ver la nueva pareja
        SwingUtilities.invokeLater(() -> {
            JScrollBar vsb = scroll.getVerticalScrollBar();
            vsb.setValue(vsb.getMaximum());
        });
    }

    // Elimina una pareja
    private void removePair(Pair p) {
        pairs.remove(p);
        Component[] comps = pairsPanel.getComponents();
        for (int i = 0; i < comps.length; i++) {
            if (comps[i] == p.panel) {
                pairsPanel.remove(i);
                if (i < pairsPanel.getComponentCount()) pairsPanel.remove(i);
                break;
            }
        }
        renumberPairs();
        pairsPanel.revalidate();
        pairsPanel.repaint();
        if (addBtn != null) addBtn.setEnabled(pairs.size() < MAX_P);
    }

    // Renumera las parejas después de eliminar una
    private void renumberPairs() {
        pairCount = 0;
        for (Pair p : pairs) {
            pairCount++;
            JPanel header = (JPanel) p.panel.getComponent(0);
            ((JLabel)((BorderLayout)header.getLayout()).getLayoutComponent(BorderLayout.WEST))
                    .setText("Pareja " + pairCount);
        }
    }

    // ── Guardar servicio ────────────────────────────────────────────────────
    // Valida y guarda el juego usando MatchingService
    private void saveGame() {
        String titulo = gameTitleField.getText().trim();
        if (titulo.isEmpty()) { showMsg("El título no puede estar vacío.", false); return; }

        String correo = correoField.getText().trim();
        if (correo.isEmpty() || !correo.contains("@")) {
            showMsg("Introduce un correo válido para el autor.", false); return;
        }

        if (pairs.size() < MIN_P) {
            showMsg("Se necesitan al menos " + MIN_P + " parejas.", false); return;
        }

        // Comprobamos que todas las parejas estén completas
        for (int i = 0; i < pairs.size(); i++) {
            Pair p = pairs.get(i);
            if (p.term.getText().trim().isEmpty() || p.definition.getText().trim().isEmpty()) {
                showMsg("La pareja " + (i+1) + " está incompleta.", false); return;
            }
        }

        Categoria cat = (Categoria) categoriaCombo.getSelectedItem();
        Integer catId = (cat != null && cat.id > 0) ? cat.id : null;

        // Construimos la lista de parejas para el servicio
        List<Pareja> lista = new ArrayList<>();
        for (Pair p : pairs)
            lista.add(new Pareja(p.term.getText().trim(),
                    p.definition.getText().trim(),
                    p.explanation.getText().trim()));

        try {
            MatchingService.guardarJuego(titulo, correo, catId, lista);
            showMsg("Actividad enviada.", true);
        } catch (RuntimeException ex) {
            showMsg("Error al guardar:\n" + ex.getMessage(), false);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    // Muestra un mensaje emergente
    private void showMsg(String text, boolean ok) {
        JOptionPane.showMessageDialog(this, text, ok ? "Guardado" : "Aviso", JOptionPane.PLAIN_MESSAGE);
    }

    // Crea un panel con una etiqueta en la parte superior
    private JPanel metaBlock(String label, boolean bold) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(bold ? Theme.F_TITLE : Theme.F_LABEL);
        l.setForeground(bold ? Theme.textPrimary() : Theme.textSecondary());
        p.add(l, BorderLayout.NORTH);
        return p;
    }

    // Crea una etiqueta para las cabeceras de columna
    private JLabel colLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.F_LABEL);
        l.setForeground(Theme.textSecondary());
        return l;
    }

    // Envuelve un panel con un separador
    private JPanel wrapWithSep(JPanel content) {
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.border());
        JPanel sw = new JPanel(new BorderLayout());
        sw.setOpaque(false);
        sw.setBorder(new EmptyBorder(10, 0, 0, 0));
        sw.add(sep);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(content, BorderLayout.CENTER);
        wrap.add(sw,      BorderLayout.SOUTH);
        return wrap;
    }

    // Botón sin fondo ni bordes
    private JButton ghostBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_SMALL);
        b.setForeground(Theme.textSecondary());
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // Estiliza la barra de scroll
    private void styleScrollBar(JScrollPane sp) {
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        sp.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = Theme.border(); trackColor = Theme.bg();
            }
            @Override protected JButton createDecreaseButton(int o) { return zeroBtn(); }
            @Override protected JButton createIncreaseButton(int o) { return zeroBtn(); }
            private JButton zeroBtn() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b; }
        });
    }

    // Activa el antialiasing
    private static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    // Permite arrastrar la ventana
    private void addDragSupport() {
        final Point[] s = {null};
        addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { s[0] = e.getPoint(); } });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (s[0] == null) return;
                Point loc = getLocation();
                setLocation(loc.x + e.getX() - s[0].x, loc.y + e.getY() - s[0].y);
            }
        });
    }
}