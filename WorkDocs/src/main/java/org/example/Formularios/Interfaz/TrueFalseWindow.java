package org.example.Formularios.Interfaz;

import org.example.Interfaz.RoundedComponents;
import org.example.Interfaz.RoundedComponents.*;
import org.example.Interfaz.Theme;
import org.example.Formularios.Logica.JuegosAuxService;
import org.example.Formularios.Logica.JuegosAuxService.Categoria;
import org.example.Formularios.Logica.TrueFalseService;
import org.example.Formularios.Logica.TrueFalseService.PreguntaVF;
import org.example.Formularios.Logica.XmlFormularioManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

public class TrueFalseWindow extends JFrame {

    // Número mínimo y máximo de preguntas
    private static final int MIN_Q = 3;
    private static final int MAX_Q = 10;

    // Modelo interno para cada pregunta
    private static class Question {
        RoundedField  statement;        // enunciado de la pregunta
        JToggleButton trueBtn, falseBtn; // botones para seleccionar verdadero/falso
        ButtonGroup   group;
        RoundedField  explanation;      // explicación adicional
        JPanel        panel;
    }

    // Lista de preguntas y elementos de la interfaz
    private final List<Question> questions     = new ArrayList<>();
    private JPanel               questionsPanel;
    private JScrollPane          scroll;
    private int                  questionCount = 0;

    private RoundedField  gameTitleField;
    private RoundedField  correoField;
    private JComboBox<Categoria> categoriaCombo;
    private SecondaryButton addBtn;

    // Constructor: configura la ventana y carga los datos iniciales
    public TrueFalseWindow(JFrame parent) {
        super("Demo — Verdadero / Falso");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        Dimension sc = Toolkit.getDefaultToolkit().getScreenSize();
        int w = (int)(sc.width * 0.70), h = (int)(sc.height * 0.80);
        setSize(w, h);
        setLocationRelativeTo(parent);
        setShape(new RoundRectangle2D.Double(0, 0, w, h, 12, 12));
        buildUI();

        // Rellenar correo desde sesión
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
        root.add(buildTopBar(),    BorderLayout.NORTH);
        root.add(buildCenter(),    BorderLayout.CENTER);
        root.add(buildBottomBar(), BorderLayout.SOUTH);
    }

    // Barra superior con título y botón cerrar
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(12, 18, 0, 18));

        JLabel title = new JLabel("Demo  /  Verdadero y Falso");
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

    // Zona central con el formulario
    private JPanel buildCenter() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(20, 28, 10, 28));

        // Fila con título, correo y categoría
        JPanel metaRow = new JPanel(new GridLayout(1, 3, 14, 0));
        metaRow.setOpaque(false);
        metaRow.setBorder(new EmptyBorder(0, 0, 18, 0));
        metaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH + 22));

        JPanel titleBlock = new JPanel(new BorderLayout(0, 4));
        titleBlock.setOpaque(false);
        JLabel tLbl = fieldLbl("Titulo de la actividad");
        tLbl.setFont(Theme.F_TITLE);
        tLbl.setForeground(Theme.textPrimary());
        gameTitleField = new RoundedField("Escribe el titulo de la actividad...");
        titleBlock.add(tLbl,           BorderLayout.NORTH);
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

        outer.add(metaRow, BorderLayout.NORTH);
        outer.add(scroll,  BorderLayout.CENTER);
        return outer;
    }

    // Barra inferior con botones
    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 18, 4, 18));

        SecondaryButton templateBtn = new SecondaryButton("Abrir plantilla");
        addBtn = new SecondaryButton("+ Agregar pregunta");
        PrimaryButton saveBtn = new PrimaryButton("Guardar actividad");
        templateBtn.setPreferredSize(new Dimension(140, Theme.BH));
        addBtn     .setPreferredSize(new Dimension(160, Theme.BH));
        saveBtn    .setPreferredSize(new Dimension(140, Theme.BH));

        addBtn .addActionListener(e -> addQuestion());
        saveBtn.addActionListener(e -> saveGame());
        templateBtn.addActionListener(e -> mostrarMenuPlantilla(templateBtn));

        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.border());
        JPanel sepWrap = new JPanel(new BorderLayout());
        sepWrap.setOpaque(false);
        sepWrap.setBorder(new EmptyBorder(0, 18, 0, 18));
        sepWrap.add(sep);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(sepWrap, BorderLayout.NORTH);
        wrap.add(bar,     BorderLayout.CENTER);

        bar.add(templateBtn);
        bar.add(addBtn);
        bar.add(saveBtn);
        return wrap;
    }

    // Menú para plantillas XML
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

    private void descargarPlantilla() {
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return XmlFormularioManager.descargarTemplate("verdadero_falso");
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

    @SuppressWarnings("unchecked")
    private void rellenarDesdeXml(java.util.Map<String, Object> datos, String nombreFichero) {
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

        List<java.util.Map<String, String>> items =
                (List<java.util.Map<String, String>>) datos.get("items");
        if (items == null || items.isEmpty()) { showMsg("El XML no contiene items.", false); return; }

        // Limpiar preguntas existentes
        questions.clear();
        questionsPanel.removeAll();
        questionCount = 0;

        int cargadas = 0;
        for (java.util.Map<String, String> item : items) {
            if (cargadas >= MAX_Q) break;
            String enunciado = item.get("enunciado");
            String resp      = item.get("respuesta");
            if (enunciado == null) continue;
            addQuestion();
            Question q = questions.get(questions.size() - 1);
            q.statement.setText(enunciado);
            if ("true".equalsIgnoreCase(resp)) {
                q.trueBtn.setSelected(true);
            } else if ("false".equalsIgnoreCase(resp)) {
                q.falseBtn.setSelected(true);
            }
            String exp = item.get("explicacion");
            if (exp != null && !exp.isEmpty()) q.explanation.setText(exp);
            cargadas++;
        }

        while (questions.size() < MIN_Q) addQuestion();
        questionsPanel.revalidate();
        questionsPanel.repaint();
        showMsg("XML importado: " + cargadas + " pregunta(s) cargada(s).", true);
    }

    // Carga categorías desde el servidor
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
                    categoriaCombo.setEnabled(true);
                } catch (Exception ex) {
                    categoriaCombo.removeAllItems();
                    categoriaCombo.addItem(new Categoria(0, "Sin categoría"));
                    categoriaCombo.setEnabled(true);
                }
            }
        }.execute();
    }

    // Añade una nueva pregunta
    private void addQuestion() {
        if (questions.size() >= MAX_Q) return;

        questionCount++;
        Question q = new Question();

        JPanel qPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(Theme.bgCard());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setStroke(new BasicStroke(1.4f));
                g2.setColor(Theme.border());
                g2.draw(new RoundRectangle2D.Float(0.7f, 0.7f, getWidth()-1.4f, getHeight()-1.4f, 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        qPanel.setLayout(new BoxLayout(qPanel, BoxLayout.Y_AXIS));
        qPanel.setOpaque(false);
        qPanel.setBorder(new EmptyBorder(16, 18, 16, 18));
        qPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        qPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));

        // Cabecera con número y botón eliminar
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JLabel numLbl = new JLabel("Pregunta " + questionCount);
        numLbl.setFont(Theme.F_CARD);
        numLbl.setForeground(Theme.textPrimary());

        JButton delBtn = ghostBtn("Eliminar");
        delBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { delBtn.setForeground(Theme.error()); }
            public void mouseExited (MouseEvent e) { delBtn.setForeground(Theme.textSecondary()); }
        });
        delBtn.addActionListener(e -> {
            if (questions.size() <= MIN_Q) {
                showMsg("La actividad necesita al menos " + MIN_Q + " preguntas.", false);
                return;
            }
            removeQuestion(q);
        });

        header.add(numLbl, BorderLayout.WEST);
        header.add(delBtn, BorderLayout.EAST);

        // Campo para el enunciado
        q.statement = new RoundedField("Escribe el enunciado de la pregunta...");
        q.statement.setAlignmentX(Component.LEFT_ALIGNMENT);
        q.statement.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));

        // Botones de Verdadero/Falso
        JPanel vfRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        vfRow.setOpaque(false);
        vfRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        q.trueBtn  = vfToggle("Verdadero");
        q.falseBtn = vfToggle("Falso");
        q.group    = new ButtonGroup();
        q.group.add(q.trueBtn);
        q.group.add(q.falseBtn);
        q.trueBtn.setSelected(true); // por defecto verdadero
        vfRow.add(q.trueBtn);
        vfRow.add(Box.createHorizontalStrut(10));
        vfRow.add(q.falseBtn);

        // Explicación adicional
        JLabel expLbl = fieldLbl("Explicacion adicional");
        expLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        q.explanation = new RoundedField("Añade una explicacion o pista...");
        q.explanation.setAlignmentX(Component.LEFT_ALIGNMENT);
        q.explanation.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));

        qPanel.add(header);
        qPanel.add(Box.createVerticalStrut(10));
        qPanel.add(q.statement);
        qPanel.add(Box.createVerticalStrut(10));
        qPanel.add(vfRow);
        qPanel.add(Box.createVerticalStrut(10));
        qPanel.add(expLbl);
        qPanel.add(Box.createVerticalStrut(5));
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
        renumberQuestions();
        questionsPanel.revalidate();
        questionsPanel.repaint();
        if (addBtn != null) addBtn.setEnabled(questions.size() < MAX_Q);
    }

    // Renumera las preguntas
    private void renumberQuestions() {
        questionCount = 0;
        for (Question q : questions) {
            questionCount++;
            JPanel h = (JPanel) q.panel.getComponent(0);
            ((JLabel)((BorderLayout)h.getLayout()).getLayoutComponent(BorderLayout.WEST))
                    .setText("Pregunta " + questionCount);
        }
    }

    // Guarda el juego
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

        // Validar que cada pregunta tenga enunciado
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).statement.getText().trim().isEmpty()) {
                showMsg("La pregunta " + (i+1) + " no tiene enunciado.", false); return;
            }
        }

        Categoria cat = (Categoria) categoriaCombo.getSelectedItem();
        Integer catId = (cat != null && cat.id > 0) ? cat.id : null;

        List<PreguntaVF> lista = new ArrayList<>();
        for (Question q : questions) {
            lista.add(new PreguntaVF(
                    q.statement.getText().trim(),
                    q.trueBtn.isSelected(),
                    q.explanation.getText().trim()
            ));
        }

        try {
            TrueFalseService.guardarJuego(titulo, correo, catId, lista);
            showMsg("Actividad enviada.", true);
        } catch (RuntimeException ex) {
            showMsg("Error al guardar:\n" + ex.getMessage(), false);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    // Métodos auxiliares

    private void showMsg(String text, boolean ok) {
        JOptionPane.showMessageDialog(this, text, ok ? "Guardado" : "Aviso", JOptionPane.PLAIN_MESSAGE);
    }

    private JLabel fieldLbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.F_LABEL);
        l.setForeground(Theme.textSecondary());
        return l;
    }

    // Crea un botón toggle para Verdadero/Falso con estilo redondeado
    private JToggleButton vfToggle(String text) {
        JToggleButton btn = new JToggleButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                boolean sel = isSelected();
                g2.setColor(sel ? Theme.btnPrimBg() : Theme.bgCard());
                g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),Theme.R,Theme.R));
                g2.setStroke(new BasicStroke(1.4f));
                g2.setColor(sel ? Theme.btnPrimBg() : Theme.btnSecBorder());
                g2.draw(new RoundRectangle2D.Float(0.7f,0.7f,getWidth()-1.4f,getHeight()-1.4f,Theme.R,Theme.R));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(Theme.textSecondary());
        btn.setFont(Theme.F_BTN);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(100, Theme.BH));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addChangeListener(e -> {
            btn.setForeground(btn.isSelected() ? Theme.btnPrimFg() : Theme.textSecondary());
            btn.repaint();
        });
        return btn;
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
        wrap.add(sw,      BorderLayout.SOUTH);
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