package org.example.Formularios.Interfaz;

import org.example.Interfaz.RoundedComponents.*;
import org.example.Interfaz.Theme;
import org.example.Formularios.Logica.JuegosAuxService;
import org.example.Formularios.Logica.JuegosAuxService.Categoria;
import org.example.Formularios.Logica.FillBlankService;
import org.example.Formularios.Logica.FillBlankService.PreguntaRF;
import org.example.Formularios.Logica.XmlFormularioManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.util.Map;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

public class FillBlankWindow extends JFrame {

    // Número mínimo y máximo de preguntas
    private static final int MIN_Q = 3;
    private static final int MAX_Q = 10;

    // Modelo interno para cada pregunta
    private static class Question {
        RoundedField sentence, answer, explanation;
        JPanel panel;
    }

    // Lista de preguntas y elementos de la interfaz
    private final List<Question> questions = new ArrayList<>();
    private JPanel questionsPanel;
    private JScrollPane scroll;
    private int questionCount = 0;

    private RoundedField gameTitleField;
    private RoundedField correoField;
    private JComboBox<Categoria> categoriaCombo;
    private SecondaryButton addBtn;

    // Constructor: configura la ventana y carga los datos iniciales
    public FillBlankWindow(JFrame parent) {
        super("Demo — Rellenar Frases");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        Dimension sc = Toolkit.getDefaultToolkit().getScreenSize();
        int w = (int)(sc.width * 0.72), h = (int)(sc.height * 0.82);
        setSize(w, h);
        setLocationRelativeTo(parent);
        setShape(new RoundRectangle2D.Double(0, 0, w, h, 12, 12));
        buildUI();

        // Rellenar correo desde la sesión si existe
        String correoSessionContext = org.example.SessionContext.getCorreo();
        if (correoSessionContext != null && !correoSessionContext.isEmpty()) {
            correoField.setText(correoSessionContext);
            correoField.setEditable(false);
        }

        // Crear las preguntas mínimas
        for (int i = 0; i < MIN_Q; i++) addQuestion();
        cargarCategorias();
        addDragSupport();
    }

    // Construye toda la interfaz gráfica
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
        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildBottomBar(), BorderLayout.SOUTH);
    }

    // Barra superior con título y botón cerrar
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(12, 18, 0, 18));

        JLabel title = new JLabel("Demo  /  Rellenar Frases");
        title.setFont(Theme.F_LABEL);
        title.setForeground(Theme.textSecondary());

        JButton closeBtn = ghostBtn("x");
        closeBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { closeBtn.setForeground(Theme.error()); }
            public void mouseExited (MouseEvent e) { closeBtn.setForeground(Theme.textSecondary()); }
        });
        closeBtn.addActionListener(e -> dispose());

        bar.add(title, BorderLayout.WEST);
        bar.add(closeBtn, BorderLayout.EAST);
        return wrapWithSep(bar);
    }

    // Zona central con el formulario
    private JPanel buildCenter() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(20, 28, 10, 28));

        // Fila con título, correo y categoría
        JPanel metaRow = new JPanel(new GridLayout(1, 3, 14, 0));
        metaRow.setOpaque(false);
        metaRow.setBorder(new EmptyBorder(0, 0, 4, 0));

        JPanel titleBlock = new JPanel(new BorderLayout(0, 4));
        titleBlock.setOpaque(false);
        JLabel tLbl = new JLabel("Titulo de la actividad");
        tLbl.setFont(Theme.F_TITLE);
        tLbl.setForeground(Theme.textPrimary());
        gameTitleField = new RoundedField("Escribe el titulo de la actividad...");
        titleBlock.add(tLbl, BorderLayout.NORTH);
        titleBlock.add(gameTitleField, BorderLayout.CENTER);

        JPanel correoBlock = new JPanel(new BorderLayout(0, 4));
        correoBlock.setOpaque(false);
        correoBlock.add(fieldLbl("Correo del autor"), BorderLayout.NORTH);
        correoField = new RoundedField("autor@ejemplo.com");
        correoBlock.add(correoField, BorderLayout.CENTER);

        JPanel catBlock = new JPanel(new BorderLayout(0, 4));
        catBlock.setOpaque(false);
        catBlock.add(fieldLbl("Categoría"), BorderLayout.NORTH);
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

        // Mensaje de ayuda sobre el formato del hueco
        JLabel hint = new JLabel("Usa [___] para marcar el hueco.  Ej: \"Todo trabajador tiene derecho a un [___].\"");
        hint.setFont(Theme.F_SMALL);
        hint.setForeground(Theme.textSecondary());

        JPanel topSection = new JPanel(new BorderLayout(0, 8));
        topSection.setOpaque(false);
        topSection.setBorder(new EmptyBorder(0, 0, 10, 0));
        topSection.add(metaRow, BorderLayout.NORTH);
        topSection.add(hint, BorderLayout.SOUTH);

        // Panel donde se añaden las preguntas
        questionsPanel = new JPanel();
        questionsPanel.setLayout(new BoxLayout(questionsPanel, BoxLayout.Y_AXIS));
        questionsPanel.setOpaque(false);

        scroll = new JScrollPane(questionsPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        styleScrollBar(scroll);

        outer.add(topSection, BorderLayout.NORTH);
        outer.add(scroll, BorderLayout.CENTER);
        return outer;
    }

    // Barra inferior con botones
    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        bar.setOpaque(false);

        SecondaryButton templateBtn = new SecondaryButton("Abrir plantilla");
        addBtn = new SecondaryButton("+ Agregar pregunta");
        PrimaryButton saveBtn = new PrimaryButton("Guardar actividad");
        templateBtn.setPreferredSize(new Dimension(140, Theme.BH));
        addBtn.setPreferredSize(new Dimension(162, Theme.BH));
        saveBtn.setPreferredSize(new Dimension(140, Theme.BH));

        addBtn .addActionListener(e -> addQuestion());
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

    // Menú para plantillas XML
    private void mostrarMenuPlantilla(JComponent origen) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem descargar = new JMenuItem("Descargar plantilla XML");
        JMenuItem importar = new JMenuItem("Importar XML...");
        descargar.addActionListener(ev -> descargarPlantilla());
        importar .addActionListener(ev -> importarXml());
        menu.add(descargar);
        menu.add(importar);
        menu.show(origen, 0, -menu.getPreferredSize().height);
    }

    private void descargarPlantilla() {
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return XmlFormularioManager.descargarTemplate("rellenar_frases");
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

    private void importarXml() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos XML (*.xml)", "xml"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File archivo = fc.getSelectedFile();
        String nombreFichero = archivo.getName().replaceFirst("(?i)\\.xml$", "");
        new SwingWorker<Map<String, Object>, Void>() {
            @Override protected Map<String, Object> doInBackground() throws Exception {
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

    @SuppressWarnings("unchecked")
    private void rellenarDesdeXml(Map<String, Object> datos, String nombreFichero) {
        String titulo = (String) datos.get("titulo");

        String tituloActual = gameTitleField.getText().trim();
        if (!tituloActual.isEmpty() && !nombreFichero.equalsIgnoreCase(tituloActual)) {
            showMsg("El XML no corresponde a este formulario.\n" +
                    "Título esperado: \"" + tituloActual + "\"\n" +
                    "Nombre del fichero: \"" + nombreFichero + "\"", false);
            return;
        }

        if (titulo != null && !titulo.isEmpty()) gameTitleField.setText(titulo);

        Integer catId = (Integer) datos.get("categoria_id");
        if (catId != null && catId > 0) {
            for (int i = 0; i < categoriaCombo.getItemCount(); i++) {
                if (categoriaCombo.getItemAt(i).id == catId) { categoriaCombo.setSelectedIndex(i); break; }
            }
        }

        List<Map<String, String>> items = (List<Map<String, String>>) datos.get("items");
        if (items == null || items.isEmpty()) { showMsg("El XML no contiene items.", false); return; }

        // Limpiar preguntas existentes
        questions.clear();
        questionsPanel.removeAll();
        questionCount = 0;

        int cargadas = 0;
        for (Map<String, String> item : items) {
            if (cargadas >= MAX_Q) break;
            String frase = item.get("frase");
            String resp = item.get("respuesta");
            if (frase == null || resp == null) continue;
            addQuestion();
            Question q = questions.get(questions.size() - 1);
            q.sentence.setText(frase);
            q.answer.setText(resp);
            String exp = item.get("explicacion");
            if (exp != null && !exp.isEmpty()) q.explanation.setText(exp);
            cargadas++;
        }

        while (questions.size() < MIN_Q) addQuestion();
        questionsPanel.revalidate();
        questionsPanel.repaint();
        showMsg("XML importado: " + cargadas + " pregunta(s) cargada(s).", true);
    }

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

    // Añade una nueva pregunta al formulario
    private void addQuestion() {
        if (questions.size() >= MAX_Q) return;
        questionCount++;
        Question q = new Question();

        JPanel qPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(Theme.bgCard());
                g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                g2.setStroke(new BasicStroke(1f));
                g2.setColor(Theme.border());
                g2.draw(new RoundRectangle2D.Float(0.5f,0.5f,getWidth()-1,getHeight()-1,8,8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        qPanel.setLayout(new BoxLayout(qPanel, BoxLayout.Y_AXIS));
        qPanel.setOpaque(false);
        qPanel.setBorder(new EmptyBorder(14, 18, 16, 18));
        qPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        qPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        // Cabecera con número y botón eliminar
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel numLbl = new JLabel("Pregunta " + questionCount);
        numLbl.setFont(Theme.F_CARD);
        numLbl.setForeground(Theme.textPrimary());

        JButton delBtn = ghostBtn("Eliminar");
        delBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { delBtn.setForeground(Theme.error()); }
            public void mouseExited (MouseEvent e) { delBtn.setForeground(Theme.textSecondary()); }
        });
        delBtn.addActionListener(e -> {
            if (questions.size() <= MIN_Q) { showMsg("Mínimo " + MIN_Q + " preguntas.", false); return; }
            removeQuestion(q);
        });

        header.add(numLbl, BorderLayout.WEST);
        header.add(delBtn, BorderLayout.EAST);

        // Campos de frase y respuesta
        JPanel fieldsRow = new JPanel(new GridLayout(1, 2, 12, 0));
        fieldsRow.setOpaque(false);
        fieldsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));

        q.sentence = new RoundedField("Escribe la frase con [___] donde va el hueco...");
        q.answer = new RoundedField("Respuesta correcta");
        fieldsRow.add(q.sentence);
        fieldsRow.add(q.answer);

        JPanel labelsRow = new JPanel(new GridLayout(1, 2, 12, 0));
        labelsRow.setOpaque(false);
        labelsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        labelsRow.add(fieldLbl("Frase con hueco  [___]"));
        labelsRow.add(fieldLbl("Respuesta correcta"));

        // Explicación adicional
        JLabel expLbl = fieldLbl("Explicacion adicional");
        expLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        q.explanation = new RoundedField("Añade una pista o explicacion...");
        q.explanation.setAlignmentX(Component.LEFT_ALIGNMENT);
        q.explanation.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));

        qPanel.add(header);
        qPanel.add(Box.createVerticalStrut(8));
        qPanel.add(labelsRow);
        qPanel.add(Box.createVerticalStrut(4));
        qPanel.add(fieldsRow);
        qPanel.add(Box.createVerticalStrut(10));
        qPanel.add(expLbl);
        qPanel.add(Box.createVerticalStrut(4));
        qPanel.add(q.explanation);

        q.panel = qPanel;
        questions.add(q);
        questionsPanel.add(qPanel);
        questionsPanel.add(Box.createVerticalStrut(12));
        questionsPanel.revalidate();
        questionsPanel.repaint();

        if (addBtn != null) addBtn.setEnabled(questions.size() < MAX_Q);

        // Scroll al final
        SwingUtilities.invokeLater(() -> {
            JScrollBar vsb = scroll.getVerticalScrollBar();
            vsb.setValue(vsb.getMaximum());
        });
    }

    // Elimina una pregunta
    private void removeQuestion(Question q) {
        questions.remove(q);
        Component[] comps = questionsPanel.getComponents();
        for (int i = 0; i < comps.length; i++) {
            if (comps[i] == q.panel) {
                questionsPanel.remove(i);
                if (i < questionsPanel.getComponentCount()) questionsPanel.remove(i);
                break;
            }
        }
        renumber();
        questionsPanel.revalidate();
        questionsPanel.repaint();
        if (addBtn != null) addBtn.setEnabled(questions.size() < MAX_Q);
    }

    // Renumera las preguntas después de eliminar una
    private void renumber() {
        questionCount = 0;
        for (Question q : questions) {
            questionCount++;
            JPanel h = (JPanel) q.panel.getComponent(0);
            ((JLabel)((BorderLayout)h.getLayout()).getLayoutComponent(BorderLayout.WEST))
                    .setText("Pregunta " + questionCount);
        }
    }

    // Guarda el juego llamando al servicio
    private void saveGame() {
        String titulo = gameTitleField.getText().trim();
        if (titulo.isEmpty()) { showMsg("El título no puede estar vacío.", false); return; }

        String correo = correoField.getText().trim();
        if (correo.isEmpty() || !correo.contains("@")) {
            showMsg("Introduce un correo válido para el autor.", false); return;
        }

        if (questions.size() < MIN_Q) {
            showMsg("Se necesitan al menos " + MIN_Q + " preguntas.", false); return;
        }

        // Validar que cada pregunta tenga el hueco y la respuesta
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            if (q.sentence.getText().trim().isEmpty()) {
                showMsg("La pregunta " + (i+1) + " no tiene frase.", false); return;
            }
            if (!q.sentence.getText().contains("[___]")) {
                showMsg("La pregunta " + (i+1) + " no contiene [___] para el hueco.", false); return;
            }
            if (q.answer.getText().trim().isEmpty()) {
                showMsg("La pregunta " + (i+1) + " no tiene respuesta correcta.", false); return;
            }
        }

        Categoria cat = (Categoria) categoriaCombo.getSelectedItem();
        Integer catId = (cat != null && cat.id > 0) ? cat.id : null;

        List<PreguntaRF> lista = new ArrayList<>();
        for (Question q : questions)
            lista.add(new PreguntaRF(q.sentence.getText().trim(),
                    q.answer.getText().trim(),
                    q.explanation.getText().trim()));

        try {
            FillBlankService.guardarJuego(titulo, correo, catId, lista);
            showMsg("Actividad enviada.", true);
        } catch (RuntimeException ex) {
            showMsg("Error al guardar:\n" + ex.getMessage(), false);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    // Métodos auxiliares para crear componentes visuales

    private void showMsg(String text, boolean ok) {
        JOptionPane.showMessageDialog(this, text, ok ? "Guardado" : "Aviso", JOptionPane.PLAIN_MESSAGE);
    }

    private JLabel fieldLbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.F_LABEL);
        l.setForeground(Theme.textSecondary());
        return l;
    }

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
        wrap.add(sw, BorderLayout.SOUTH);
        return wrap;
    }

    private JButton ghostBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_SMALL);
        b.setForeground(Theme.textSecondary());
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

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