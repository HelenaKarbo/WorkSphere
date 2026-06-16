package org.example.Formularios.Interfaz;

import org.example.Formularios.Logica.XmlFormularioManager;
import org.example.Interfaz.RoundedComponents.*;
import org.example.Interfaz.Theme;
import org.example.Formularios.Logica.JuegosAuxService;
import org.example.Formularios.Logica.JuegosAuxService.Categoria;
import org.example.Formularios.Logica.ConversationService;
import org.example.Formularios.Logica.ConversationService.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

public class ConversationWindow extends JFrame {

    // Número mínimo y máximo de diálogos permitidos
    private static final int MIN_D = 3;
    private static final int MAX_D = 10;

    // Clases internas para organizar la información de cada puntuador y cada opción
    private static class Scorer {
        RoundedField name, outcome; // nombre del puntuador y desenlace si gana
        JSpinner minSpin, maxSpin; // rango mínimo y máximo de puntuación
    }

    private static class Option {
        RoundedField text, explanation; // texto de la opción y explicación adicional
        JSpinner[] weights = new JSpinner[3]; // pesos para cada puntuador (A, B, C)
        JPanel panel;
    }

    private static class DialogLine {
        RoundedField prompt; // texto del diálogo
        Option[] options = new Option[2]; // dos opciones de respuesta (A y B)
        JPanel panel, optBox, optHead;  // paneles para organizar la UI
    }

    // Campos principales de la ventana
    private RoundedField gameTitleField, correoField, farewellField;
    private JComboBox<Categoria> categoriaCombo;
    private final Scorer[] scorers = new Scorer[3]; // tres puntuadores
    private int activeScorers = 2; // por defecto solo A y B
    private JPanel scorerCSlot;// espacio para activar/desactivar el puntuador C
    private final List<DialogLine>  dialogs = new ArrayList<>();
    private JPanel dialogsPanel;
    private JScrollPane mainScroll;
    private int dialogCount   = 0;
    private SecondaryButton addBtn;

    private static final String[] SC_NAMES = {"Puntuador A", "Puntuador B", "Puntuador C"};

    // Constructor: configura la ventana, carga datos de sesión y crea los diálogos mínimos
    public ConversationWindow(JFrame parent) {
        super("Demo — Conversacion");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        Dimension sc = Toolkit.getDefaultToolkit().getScreenSize();
        int w = (int)(sc.width * 0.84), h = (int)(sc.height * 0.88);
        setSize(w, h);
        setLocationRelativeTo(parent);
        setShape(new RoundRectangle2D.Double(0, 0, w, h, 12, 12));
        for (int i = 0; i < 3; i++) scorers[i] = buildScorer(i);
        buildUI();

        // Si el usuario ya inició sesión, rellenamos el correo automáticamente
        String correoSessionContext = org.example.SessionContext.getCorreo();
        if (correoSessionContext != null && !correoSessionContext.isEmpty()) {
            correoField.setText(correoSessionContext);
            correoField.setEditable(false);
        }

        // Añadimos los diálogos mínimos al abrir la ventana
        for (int i = 0; i < MIN_D; i++) addDialog();
        cargarCategorias();
        addDragSupport();
    }

    // Construye la interfaz gráfica principal
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(Theme.bg());
                g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),12,12));
                g2.dispose();
            }
        };
        root.setOpaque(false);
        setContentPane(root);
        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildScroll(), BorderLayout.CENTER);
        root.add(buildBottomBar(), BorderLayout.SOUTH);
    }

    // Barra superior con el título y el botón de cerrar
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(12, 18, 0, 18));

        JLabel lbl = lbl("Demo  /  Conversacion", Theme.textSecondary(), Theme.F_LABEL);

        JButton x = ghostBtn("x");
        x.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { x.setForeground(Theme.error()); }
            public void mouseExited (MouseEvent e) { x.setForeground(Theme.textSecondary()); }
        });
        x.addActionListener(e -> dispose());

        bar.add(lbl, BorderLayout.WEST);
        bar.add(x, BorderLayout.EAST);

        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.border());
        JPanel sepWrap = new JPanel(new BorderLayout());
        sepWrap.setOpaque(false);
        sepWrap.setBorder(new EmptyBorder(10, 0, 0, 0));
        sepWrap.add(sep);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(bar, BorderLayout.CENTER);
        wrap.add(sepWrap, BorderLayout.SOUTH);
        return wrap;
    }

    // Zona central con scroll, donde van todos los campos del formulario
    private JScrollPane buildScroll() {
        JPanel c = new JPanel();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setOpaque(false);
        c.setBorder(new EmptyBorder(22, 30, 22, 30));

        // Fila con título, correo y categoría
        JPanel metaRow = new JPanel(new GridLayout(1, 3, 14, 0));
        metaRow.setOpaque(false);
        metaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        metaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH + 24));

        JPanel titleBlock = new JPanel(new BorderLayout(0, 4));
        titleBlock.setOpaque(false);
        titleBlock.add(secLabel("Titulo de la actividad"), BorderLayout.NORTH);
        gameTitleField = new RoundedField("Escribe el titulo de la actividad...");
        titleBlock.add(gameTitleField, BorderLayout.CENTER);

        JPanel correoBlock = new JPanel(new BorderLayout(0, 4));
        correoBlock.setOpaque(false);
        JLabel correoLbl = lbl("Correo del autor", Theme.textSecondary(), Theme.F_LABEL);
        correoBlock.add(correoLbl, BorderLayout.NORTH);
        correoField = new RoundedField("autor@ejemplo.com");
        correoBlock.add(correoField, BorderLayout.CENTER);

        JPanel catBlock = new JPanel(new BorderLayout(0, 4));
        catBlock.setOpaque(false);
        catBlock.add(lbl("Categoría", Theme.textSecondary(), Theme.F_LABEL), BorderLayout.NORTH);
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

        c.add(metaRow);
        c.add(Box.createVerticalStrut(22));
        c.add(divider());
        c.add(Box.createVerticalStrut(22));

        // Sección de puntuadores
        c.add(secLabel("Puntuadores"));
        c.add(Box.createVerticalStrut(10));
        c.add(buildScorersRow());
        c.add(Box.createVerticalStrut(22));
        c.add(divider());
        c.add(Box.createVerticalStrut(22));

        // Sección de diálogos
        c.add(secLabel("Dialogos  (cada uno con 2 opciones de respuesta)"));
        c.add(Box.createVerticalStrut(10));
        dialogsPanel = new JPanel();
        dialogsPanel.setLayout(new BoxLayout(dialogsPanel, BoxLayout.Y_AXIS));
        dialogsPanel.setOpaque(false);
        dialogsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.add(dialogsPanel);
        c.add(Box.createVerticalStrut(22));
        c.add(divider());
        c.add(Box.createVerticalStrut(22));

        // Mensaje de despedida final
        c.add(secLabel("Mensaje de despedida final"));
        c.add(Box.createVerticalStrut(4));
        JLabel hint = lbl("Se muestra siempre al finalizar, independiente del desenlace.",
                Theme.textSecondary(), Theme.F_SMALL);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.add(hint);
        c.add(Box.createVerticalStrut(8));
        farewellField = new RoundedField("Gracias por participar. Hasta la proxima.");
        farewellField.setAlignmentX(Component.LEFT_ALIGNMENT);
        farewellField.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));
        c.add(farewellField);

        mainScroll = new JScrollPane(c);
        mainScroll.setOpaque(false);
        mainScroll.getViewport().setOpaque(false);
        mainScroll.setBorder(null);
        mainScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        styleScrollBar(mainScroll);
        return mainScroll;
    }

    // Construye la fila con los tres puntuadores (los dos primeros fijos, el tercero opcional)
    private JPanel buildScorersRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 14, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 9999));
        row.add(scorerCard(0));
        row.add(scorerCard(1));
        scorerCSlot = buildCSlot();
        row.add(scorerCSlot);
        return row;
    }

    // Crea un objeto Scorer con sus campos por defecto
    private Scorer buildScorer(int idx) {
        Scorer s = new Scorer();
        s.name = new RoundedField("Nombre del " + SC_NAMES[idx] + "...");
        s.outcome = new RoundedField("Desenlace si gana este puntuador...");
        s.minSpin = styledSpinner(0);
        s.maxSpin = styledSpinner(10);
        return s;
    }

    // Crea la tarjeta visual para un puntuador
    private JPanel scorerCard(int idx) {
        Scorer s = scorers[idx];
        JPanel card = card();
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel header = secLabel(SC_NAMES[idx]);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(header);
        card.add(Box.createVerticalStrut(10));

        s.name.setAlignmentX(Component.LEFT_ALIGNMENT);
        s.name.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));
        card.add(lbl("Nombre", Theme.textSecondary(), Theme.F_LABEL));
        card.add(Box.createVerticalStrut(4));
        card.add(s.name);
        card.add(Box.createVerticalStrut(10));

        JPanel rangeRow = new JPanel(new GridLayout(1, 2, 8, 0));
        rangeRow.setOpaque(false);
        rangeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        rangeRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH + 20));
        rangeRow.add(spinnerBlock("Rango mínimo", s.minSpin));
        rangeRow.add(spinnerBlock("Rango máximo", s.maxSpin));
        card.add(rangeRow);
        card.add(Box.createVerticalStrut(10));

        s.outcome.setAlignmentX(Component.LEFT_ALIGNMENT);
        s.outcome.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));
        card.add(lbl("Desenlace", Theme.textSecondary(), Theme.F_LABEL));
        card.add(Box.createVerticalStrut(4));
        card.add(s.outcome);
        return card;
    }

    // Espacio donde se puede activar o desactivar el puntuador C
    private JPanel buildCSlot() {
        JPanel slot = new JPanel(new BorderLayout());
        slot.setOpaque(false);

        JPanel addCard = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(Theme.bgCard());
                g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        1, new float[]{4,4}, 0));
                g2.setColor(Theme.border());
                g2.draw(new RoundRectangle2D.Float(0.5f,0.5f,getWidth()-1,getHeight()-1,8,8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        addCard.setOpaque(false);

        SecondaryButton addC = new SecondaryButton("+ Agregar Puntuador C");
        addC.setPreferredSize(new Dimension(180, Theme.BH));
        addC.addActionListener(e -> {
            activeScorers = 3;
            slot.removeAll();
            slot.add(scorerCard(2), BorderLayout.CENTER);
            // Botón para quitar C
            SecondaryButton removeC = new SecondaryButton("Quitar Puntuador C");
            removeC.setPreferredSize(new Dimension(170, Theme.BH));
            removeC.addActionListener(ev -> {
                activeScorers = 2;
                slot.removeAll();
                slot.add(buildCSlot(), BorderLayout.CENTER);
                updateWeightColumns();
                slot.revalidate(); slot.repaint();
            });
            // Actualizar columnas de pesos en todos los diálogos
            updateWeightColumns();
            slot.revalidate(); slot.repaint();
        });

        addCard.add(addC, BorderLayout.CENTER);
        slot.add(addCard, BorderLayout.CENTER);
        return slot;
    }

    // Actualiza las columnas de peso según el número de puntuadores activos
    private void updateWeightColumns() {
        for (DialogLine dl : dialogs) {
            dl.optHead.removeAll();
            dl.optHead.setLayout(new GridLayout(1, 1 + activeScorers, 8, 0));
            dl.optHead.add(lbl("Texto opcion", Theme.textSecondary(), Theme.F_LABEL));
            for (int i = 0; i < activeScorers; i++)
                dl.optHead.add(lbl("Peso " + (char)('A'+i), Theme.textSecondary(), Theme.F_LABEL));

            for (Option opt : dl.options) {
                opt.panel.removeAll();
                JPanel row = new JPanel(new GridLayout(1, 1 + activeScorers, 8, 0));
                row.setOpaque(false);
                row.setAlignmentX(Component.LEFT_ALIGNMENT);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));
                opt.text.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));
                row.add(opt.text);
                for (int i = 0; i < activeScorers; i++) row.add(opt.weights[i]);
                opt.panel.setLayout(new BoxLayout(opt.panel, BoxLayout.Y_AXIS));
                opt.panel.add(row);
                opt.panel.add(Box.createVerticalStrut(4));
                opt.panel.add(opt.explanation);
            }
            dl.optBox.revalidate();
            dl.optBox.repaint();
        }
    }

    // Añade un nuevo diálogo a la lista
    private void addDialog() {
        if (dialogs.size() >= MAX_D) return;
        dialogCount++;
        DialogLine dl = new DialogLine();

        JPanel dPanel = card();
        dPanel.setLayout(new BoxLayout(dPanel, BoxLayout.Y_AXIS));
        dPanel.setBorder(new EmptyBorder(14, 16, 16, 16));
        dPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Cabecera con número y botón eliminar
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JLabel numLbl = new JLabel("Dialogo " + dialogCount);
        numLbl.setFont(Theme.F_CARD);
        numLbl.setForeground(Theme.textPrimary());

        JButton delBtn = ghostBtn("Eliminar");
        delBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { delBtn.setForeground(Theme.error()); }
            public void mouseExited (MouseEvent e) { delBtn.setForeground(Theme.textSecondary()); }
        });
        delBtn.addActionListener(e -> {
            if (dialogs.size() <= MIN_D) { showMsg("Mínimo " + MIN_D + " diálogos.", false); return; }
            removeDialog(dl);
        });
        header.add(numLbl, BorderLayout.WEST);
        header.add(delBtn, BorderLayout.EAST);

        // Campo para el texto del diálogo
        dl.prompt = new RoundedField("Escribe el texto del dialogo...");
        dl.prompt.setAlignmentX(Component.LEFT_ALIGNMENT);
        dl.prompt.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));

        // Cabecera de columnas de opciones
        dl.optHead = new JPanel(new GridLayout(1, 1 + activeScorers, 8, 0));
        dl.optHead.setOpaque(false);
        dl.optHead.setAlignmentX(Component.LEFT_ALIGNMENT);
        dl.optHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        dl.optHead.add(lbl("Texto opcion", Theme.textSecondary(), Theme.F_LABEL));
        for (int i = 0; i < activeScorers; i++)
            dl.optHead.add(lbl("Peso " + (char)('A'+i), Theme.textSecondary(), Theme.F_LABEL));

        // Opciones A y B
        dl.optBox = new JPanel();
        dl.optBox.setLayout(new BoxLayout(dl.optBox, BoxLayout.Y_AXIS));
        dl.optBox.setOpaque(false);
        dl.optBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (int i = 0; i < 2; i++) {
            dl.options[i] = buildOption(i);
            dl.optBox.add(optionBox(dl.options[i], i));
            if (i == 0) dl.optBox.add(Box.createVerticalStrut(6));
        }

        dPanel.add(header);
        dPanel.add(Box.createVerticalStrut(10));
        dPanel.add(lbl("Texto del dialogo", Theme.textSecondary(), Theme.F_LABEL));
        dPanel.add(Box.createVerticalStrut(4));
        dPanel.add(dl.prompt);
        dPanel.add(Box.createVerticalStrut(10));
        dPanel.add(thinDiv());
        dPanel.add(Box.createVerticalStrut(8));
        dPanel.add(dl.optHead);
        dPanel.add(Box.createVerticalStrut(6));
        dPanel.add(dl.optBox);

        dl.panel = dPanel;
        dialogs.add(dl);
        dialogsPanel.add(dPanel);
        dialogsPanel.add(Box.createVerticalStrut(12));
        dialogsPanel.revalidate();
        dialogsPanel.repaint();

        if (addBtn != null) addBtn.setEnabled(dialogs.size() < MAX_D);

        // Hacer scroll al final para ver el nuevo diálogo
        SwingUtilities.invokeLater(() -> {
            JScrollBar vsb = mainScroll.getVerticalScrollBar();
            vsb.setValue(vsb.getMaximum());
        });
    }

    // Crea una opción con sus campos
    private Option buildOption(int idx) {
        Option opt = new Option();
        opt.text = new RoundedField("Texto opcion " + (char)('A'+idx) + "...");
        opt.explanation = new RoundedField("Explicacion adicional...");
        opt.explanation.setAlignmentX(Component.LEFT_ALIGNMENT);
        opt.explanation.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));
        for (int i = 0; i < 3; i++) opt.weights[i] = styledSpinner(0);
        return opt;
    }

    // Construye el panel visual de una opción
    private JPanel optionBox(Option opt, int idx) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        opt.panel = box;

        JPanel row = new JPanel(new GridLayout(1, 1 + activeScorers, 8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));
        opt.text.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));
        row.add(opt.text);
        for (int i = 0; i < activeScorers; i++) row.add(opt.weights[i]);

        box.add(lbl("Opcion " + (char)('A'+idx), Theme.textSecondary(), Theme.F_LABEL));
        box.add(Box.createVerticalStrut(3));
        box.add(row);
        box.add(Box.createVerticalStrut(4));
        box.add(opt.explanation);
        return box;
    }

    // Elimina un diálogo de la lista
    private void removeDialog(DialogLine dl) {
        dialogs.remove(dl);
        Component[] comps = dialogsPanel.getComponents();
        for (int i = 0; i < comps.length; i++) {
            if (comps[i] == dl.panel) {
                dialogsPanel.remove(i);
                if (i < dialogsPanel.getComponentCount()) dialogsPanel.remove(i);
                break;
            }
        }
        renumberDialogs();
        dialogsPanel.revalidate();
        dialogsPanel.repaint();
        if (addBtn != null) addBtn.setEnabled(dialogs.size() < MAX_D);
    }

    // Vuelve a numerar los diálogos después de eliminar uno
    private void renumberDialogs() {
        dialogCount = 0;
        for (DialogLine dl : dialogs) {
            dialogCount++;
            JPanel header = (JPanel) dl.panel.getComponent(0);
            ((JLabel)((BorderLayout)header.getLayout()).getLayoutComponent(BorderLayout.WEST))
                    .setText("Dialogo " + dialogCount);
        }
    }

    // Barra inferior con los botones de acción
    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        bar.setOpaque(false);

        SecondaryButton templateBtn = new SecondaryButton("Abrir plantilla");
        addBtn = new SecondaryButton("+ Agregar dialogo");
        PrimaryButton saveBtn = new PrimaryButton("Guardar actividad");
        templateBtn.setPreferredSize(new Dimension(140, Theme.BH));
        addBtn.setPreferredSize(new Dimension(150, Theme.BH));
        saveBtn.setPreferredSize(new Dimension(140, Theme.BH));

        addBtn.addActionListener(e -> addDialog());
        saveBtn.addActionListener(e -> saveGame());
        templateBtn.addActionListener(e -> mostrarMenuPlantilla(templateBtn));

        bar.add(templateBtn);
        bar.add(addBtn);
        bar.add(saveBtn);

        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.border());
        JPanel sw = new JPanel(new BorderLayout());
        sw.setOpaque(false);
        sw.setBorder(new EmptyBorder(0, 18, 0, 18));
        sw.add(sep);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(sw, BorderLayout.NORTH);
        wrap.add(bar, BorderLayout.CENTER);
        return wrap;
    }

    // Menú para descargar o importar plantillas XML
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

    // Descarga la plantilla XML para este tipo de juego
    private void descargarPlantilla() {
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return org.example.Formularios.Logica.XmlFormularioManager.descargarTemplate("conversacion");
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

    // Importa un archivo XML y rellena el formulario con sus datos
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

    // Rellena el formulario con los datos leídos del XML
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

        // Despedida
        String despedida = (String) datos.get("despedida");
        if (despedida != null && !despedida.isEmpty()) farewellField.setText(despedida);

        // Puntuadores
        List<java.util.Map<String, String>> puntuadores =
                (List<java.util.Map<String, String>>) datos.get("puntuadores");
        if (puntuadores != null && puntuadores.size() >= 2) {
            int numPunt = Math.min(puntuadores.size(), 3);

            // Si hay puntuador C, activarlo antes de rellenar
            if (numPunt == 3 && activeScorers < 3) {
                activeScorers = 3;
                scorerCSlot.removeAll();
                scorerCSlot.add(scorerCard(2), BorderLayout.CENTER);
                updateWeightColumns();
                scorerCSlot.revalidate();
                scorerCSlot.repaint();
            }

            for (int i = 0; i < numPunt; i++) {
                java.util.Map<String, String> p = puntuadores.get(i);
                Scorer s = scorers[i];
                String nombre = p.get("nombre");
                if (nombre != null && !nombre.isEmpty()) s.name.setText(nombre);
                String desenlace = p.get("desenlace");
                if (desenlace != null && !desenlace.isEmpty()) s.outcome.setText(desenlace);
                try {
                    String rMin = p.get("rango_min");
                    if (rMin != null) s.minSpin.setValue(Integer.parseInt(rMin.trim()));
                } catch (NumberFormatException ignored) {}
                try {
                    String rMax = p.get("rango_max");
                    if (rMax != null) s.maxSpin.setValue(Integer.parseInt(rMax.trim()));
                } catch (NumberFormatException ignored) {}
            }
        }

        // Diálogos
        List<java.util.Map<String, Object>> dialogosXml =
                (List<java.util.Map<String, Object>>) datos.get("dialogos");
        if (dialogosXml == null || dialogosXml.isEmpty()) {
            showMsg("El XML no contiene diálogos.", false); return;
        }

        dialogs.clear();
        dialogsPanel.removeAll();
        dialogCount = 0;

        int cargados = 0;
        for (java.util.Map<String, Object> d : dialogosXml) {
            if (cargados >= MAX_D) break;
            String prompt = (String) d.get("prompt");
            if (prompt == null || prompt.isEmpty()) continue;

            addDialog();
            DialogLine dl = dialogs.get(dialogs.size() - 1);
            dl.prompt.setText(prompt);

            List<java.util.Map<String, String>> ops =
                    (List<java.util.Map<String, String>>) d.get("opciones");
            if (ops != null) {
                for (int j = 0; j < 2 && j < ops.size(); j++) {
                    java.util.Map<String, String> op = ops.get(j);
                    Option target = dl.options[j];
                    if (target == null) continue;

                    String texto = op.get("texto");
                    if (texto != null) target.text.setText(texto);

                    String exp = op.get("explicacion");
                    if (exp != null) target.explanation.setText(exp);

                    setSpinner(target.weights[0], op.get("peso_a"));
                    setSpinner(target.weights[1], op.get("peso_b"));
                    setSpinner(target.weights[2], op.get("peso_c"));
                }
            }
            cargados++;
        }

        while (dialogs.size() < MIN_D) addDialog();
        dialogsPanel.revalidate();
        dialogsPanel.repaint();
        showMsg("XML importado: " + cargados + " diálogo(s) cargado(s).", true);
    }

    // Asigna un valor entero a un spinner desde texto, ignorando valores inválidos
    private void setSpinner(JSpinner sp, String valor) {
        if (sp == null || valor == null) return;
        try { sp.setValue(Integer.parseInt(valor.trim())); }
        catch (NumberFormatException ignored) {}
    }

    // Carga la lista de categorías desde el servidor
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

    // Guarda el juego llamando al servicio correspondiente
    private void saveGame() {
        String titulo = gameTitleField.getText().trim();
        if (titulo.isEmpty()) { showMsg("El título no puede estar vacío.", false); return; }

        String correo = correoField.getText().trim();
        if (correo.isEmpty() || !correo.contains("@")) {
            showMsg("Introduce un correo válido para el autor.", false); return;
        }

        for (int i = 0; i < activeScorers; i++) {
            if (scorers[i].outcome.getText().trim().isEmpty()) {
                showMsg(SC_NAMES[i] + " no tiene desenlace definido.", false); return;
            }
        }

        if (dialogs.size() < MIN_D) { showMsg("Se necesitan al menos " + MIN_D + " diálogos.", false); return; }

        for (int i = 0; i < dialogs.size(); i++) {
            DialogLine dl = dialogs.get(i);
            if (dl.prompt.getText().trim().isEmpty()) {
                showMsg("El diálogo " + (i+1) + " no tiene texto.", false); return;
            }
            for (int j = 0; j < 2; j++)
                if (dl.options[j].text.getText().trim().isEmpty()) {
                    showMsg("Diálogo " + (i+1) + ": la opción " + (char)('A'+j) + " no tiene texto.", false); return;
                }
        }

        Categoria cat   = (Categoria) categoriaCombo.getSelectedItem();
        Integer   catId = (cat != null && cat.id > 0) ? cat.id : null;

        // Construir puntuadores
        List<Puntuador> listaPunt = new ArrayList<>();
        for (int i = 0; i < activeScorers; i++) {
            Scorer s = scorers[i];
            listaPunt.add(new Puntuador(
                    String.valueOf((char)('A'+i)),
                    s.name.getText().trim().isEmpty() ? SC_NAMES[i] : s.name.getText().trim(),
                    (Integer)s.minSpin.getValue(),
                    (Integer)s.maxSpin.getValue(),
                    s.outcome.getText().trim()
            ));
        }

        // Construir diálogos
        List<ConversationService.Dialogo> listaDial = new ArrayList<>();
        for (DialogLine dl : dialogs) {
            List<ConversationService.Opcion> opciones = new ArrayList<>();
            for (int j = 0; j < 2; j++) {
                Option op = dl.options[j];
                opciones.add(new ConversationService.Opcion(
                        String.valueOf((char)('A'+j)),
                        op.text.getText().trim(),
                        op.explanation.getText().trim(),
                        (Integer) op.weights[0].getValue(),
                        (Integer) op.weights[1].getValue(),
                        activeScorers > 2 ? (Integer) op.weights[2].getValue() : 0
                ));
            }
            listaDial.add(new ConversationService.Dialogo(dl.prompt.getText().trim(), opciones));
        }

        String despedida = farewellField.getText().trim();

        try {
            ConversationService.guardarJuego(titulo, correo, catId, listaPunt, listaDial, despedida);
            showMsg("Actividad enviada.", true);
        } catch (RuntimeException ex) {
            showMsg("Error al guardar:\n" + ex.getMessage(), false);
        }
    }

    // ── Helpers visuales ─────────────────────────────────────────────────────
    // Estos métodos crean componentes visuales reutilizables

    private JPanel card() {
        JPanel p = new JPanel() {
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
        p.setOpaque(false);
        return p;
    }

    private JPanel thinDiv() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.border()); g.fillRect(0,0,getWidth(),1);
            }
        };
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMinimumSize(new Dimension(0,1));
        p.setPreferredSize(new Dimension(0,1));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,1));
        return p;
    }

    private JPanel divider() { return thinDiv(); }

    private JLabel secLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l.setForeground(Theme.textPrimary());
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel lbl(String text, Color color, Font font) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    private JButton ghostBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_SMALL);
        b.setForeground(Theme.textSecondary());
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel spinnerBlock(String label, JSpinner sp) {
        JPanel p = new JPanel(new BorderLayout(0,3));
        p.setOpaque(false);
        p.add(lbl(label, Theme.textSecondary(), Theme.F_LABEL), BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private JSpinner styledSpinner(int val) {
        JSpinner sp = new JSpinner(new SpinnerNumberModel(val, -999, 999, 1));
        JSpinner.NumberEditor ed = new JSpinner.NumberEditor(sp, "#");
        sp.setEditor(ed);
        JTextField tf = ed.getTextField();
        tf.setHorizontalAlignment(JTextField.CENTER);
        tf.setFont(Theme.F_BODY);
        tf.setOpaque(true);
        tf.setForeground(Theme.textPrimary());
        tf.setBackground(Theme.inputBg());
        tf.setBorder(BorderFactory.createEmptyBorder(4,6,4,6));
        tf.setCaretColor(Theme.textPrimary());
        sp.setBorder(BorderFactory.createLineBorder(Theme.border(), 1));
        sp.setBackground(Theme.inputBg());
        sp.setOpaque(true);
        for (Component child : sp.getComponents())
            if (child instanceof JButton) {
                ((JButton)child).setBackground(Theme.inputBg());
                ((JButton)child).setForeground(Theme.textPrimary());
                ((JButton)child).setOpaque(true);
            }
        return sp;
    }

    private void showMsg(String text, boolean ok) {
        JOptionPane.showMessageDialog(this, text, ok ? "Guardado" : "Aviso", JOptionPane.PLAIN_MESSAGE);
    }

    private void styleScrollBar(JScrollPane sp) {
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(6,0));
        sp.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = Theme.border(); trackColor = Theme.bg();
            }
            @Override protected JButton createDecreaseButton(int o) { return zb(); }
            @Override protected JButton createIncreaseButton(int o) { return zb(); }
            private JButton zb() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b; }
        });
    }

    private static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    // Permite arrastrar la ventana desde cualquier punto
    private void addDragSupport() {
        final Point[] s = {null};
        addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { s[0] = e.getPoint(); } });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (s[0] == null) return;
                Point l = getLocation();
                setLocation(l.x + e.getX() - s[0].x, l.y + e.getY() - s[0].y);
            }
        });
    }
}