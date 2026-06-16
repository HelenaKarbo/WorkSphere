package org.example.Login.Interfaz;

import org.example.Login.Logica.AutenticacionService;
import org.example.Interfaz.RoundedComponents.*;
import org.example.Interfaz.Theme;
import org.example.MenuScreen;
import org.example.SessionContext;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class LoginScreen extends JFrame {

    // Contenedor central donde se intercambia login / registro / verificación
    private JPanel cardHolder;

    // Estado del registro
    private String regNombre;
    private String regEmail;
    private String regPassword;
    private String codigoGenerado;

    public LoginScreen() {
        super("WorkDocs");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        Dimension sc = Toolkit.getDefaultToolkit().getScreenSize();
        setSize((int) (sc.width * 0.80), (int) (sc.height * 0.80));
        setLocationRelativeTo(null);
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
        buildShell();
        showLoginView();
        addDragSupport();
    }

    private void buildShell() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);
                g2.setColor(Theme.bg());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setStroke(new BasicStroke(1.4f));
                g2.setColor(Theme.border());
                g2.draw(new RoundRectangle2D.Float(0.7f, 0.7f, getWidth() - 1.4f, getHeight() - 1.4f, 12, 12));
                g2.dispose();
            }
        };
        root.setOpaque(false);
        setContentPane(root);

        root.add(buildTopBar(), BorderLayout.NORTH);

        cardHolder = new JPanel(new GridBagLayout());
        cardHolder.setOpaque(false);
        cardHolder.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        root.add(cardHolder, BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createEmptyBorder(12, 18, 0, 18));

        JLabel title = new JLabel("WorkDocs");
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(Theme.textPrimary());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        JButton closeBtn = ghostBtn("x");
        closeBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                closeBtn.setForeground(Theme.error());
            }

            public void mouseExited(MouseEvent e) {
                closeBtn.setForeground(Theme.textSecondary());
            }
        });
        closeBtn.addActionListener(e -> System.exit(0));

        right.add(closeBtn);
        bar.add(title, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(bar, BorderLayout.CENTER);

        JPanel sepWrap = new JPanel(new BorderLayout());
        sepWrap.setOpaque(false);
        sepWrap.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.border());
        sep.setPreferredSize(new Dimension(0, 2));
        sepWrap.add(sep);
        wrap.add(sepWrap, BorderLayout.SOUTH);
        return wrap;
    }

    // Login
    private void showLoginView() {
        int cardW = Math.min((int) (getWidth() * 0.36), 440);
        int cardH = Math.min((int) (getHeight() * 0.62), 480);

        JPanel card = card(cardW, cardH);

        RoundedField emailF = new RoundedField("correo@ejemplo.com");
        RoundedPasswordField passF = new RoundedPasswordField("Contraseña");
        JLabel msg = msgLabel();

        emailF.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));
        passF.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));

        PrimaryButton loginBtn = new PrimaryButton("Iniciar sesión");
        SecondaryButton regBtn = new SecondaryButton("Crear cuenta nueva");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.BH));
        regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.BH));

        loginBtn.addActionListener(e -> {
            String email = emailF.getText().trim();
            String p = new String(passF.getPassword());

            if (email.isEmpty() || p.isEmpty()) {
                setMsg(msg, "Completa todos los campos.", false);
                return;
            }

            loginBtn.setEnabled(false);
            setMsg(msg, "Conectando...", true);

            AutenticacionService.loginAsync(email, p, new AutenticacionService.LoginCallback() {
                @Override public void onSuccess(AutenticacionService.LoginResult result) {
                    SwingUtilities.invokeLater(() -> {
                        loginBtn.setEnabled(true);
                        SessionContext.establecer(result.nombre, result.email);
                        setMsg(msg, "Acceso concedido.", true);
                        new Timer(350, ev -> {
                            ((Timer) ev.getSource()).stop();
                            dispose();
                            new MenuScreen(result.nombre).setVisible(true);
                        }).start();
                    });
                }
                @Override public void onError(String error) {
                    SwingUtilities.invokeLater(() -> {
                        loginBtn.setEnabled(true);
                        setMsg(msg, error, false);
                    });
                }
            });
        });

        emailF.addActionListener(ev -> loginBtn.doClick());
        passF.addActionListener(ev -> loginBtn.doClick());
        regBtn.addActionListener(e -> showRegisterView());

        card.add(heading("Iniciar sesión", "Introduce tus credenciales para continuar"));
        card.add(Box.createVerticalStrut(28));

        card.add(lbl("Email"));
        card.add(Box.createVerticalStrut(6));
        card.add(emailF);

        card.add(Box.createVerticalStrut(14));
        card.add(lbl("Contraseña"));
        card.add(Box.createVerticalStrut(6));
        card.add(passF);

        card.add(Box.createVerticalStrut(10));
        card.add(msg);
        card.add(Box.createVerticalStrut(14));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(8));
        card.add(regBtn);

        swapCard(card);
    }

    // Registro
    private void showRegisterView() {
        int cardW = Math.min((int) (getWidth() * 0.36), 460);
        int cardH = Math.min((int) (getHeight() * 0.78), 600);

        JPanel card = card(cardW, cardH);

        RoundedField nameF = new RoundedField("Nombre completo");
        RoundedField emailF = new RoundedField("correo@ejemplo.com");
        RoundedPasswordField passF = new RoundedPasswordField("Contraseña (mín. 6 caracteres)");
        RoundedPasswordField pass2F = new RoundedPasswordField("Confirmar contraseña");
        JLabel msg = msgLabel();

        nameF.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));
        emailF.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));
        passF.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));
        pass2F.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH));

        PrimaryButton nextBtn = new PrimaryButton("Registrarse");
        SecondaryButton backBtn = new SecondaryButton("Volver al inicio de sesión");
        nextBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.BH));
        backBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.BH));

        nextBtn.addActionListener(e -> {
            String nombre = nameF.getText().trim();
            String email = emailF.getText().trim();
            String p = new String(passF.getPassword());
            String p2 = new String(pass2F.getPassword());

            // Validaciones - igual que en Registro.js
            if (nombre.isEmpty() || email.isEmpty() || p.isEmpty() || p2.isEmpty()) {
                setMsg(msg, "Completa todos los campos.", false);
                return;
            }
            if (!p.equals(p2)) {
                setMsg(msg, "Las contraseñas no coinciden.", false);
                return;
            }
            if (p.length() < 6) {
                setMsg(msg, "La contraseña debe tener al menos 6 caracteres.", false);
                return;
            }

            nextBtn.setEnabled(false);
            setMsg(msg, "Comprobando datos...", true);

            AutenticacionService.existeEmailAsync(email, new AutenticacionService.OperationCallback() {
                @Override public void onSuccess(String m) {                 // email disponible
                    String codigo = AutenticacionService.generarCodigo();
                    AutenticacionService.enviarCodigoAsync(nombre, email, codigo, false,
                            new AutenticacionService.OperationCallback() {
                                @Override public void onSuccess(String mm) {
                                    SwingUtilities.invokeLater(() -> {
                                        nextBtn.setEnabled(true);
                                        regNombre = nombre; regEmail = email; regPassword = p;
                                        codigoGenerado = codigo;
                                        showVerificationView();
                                    });
                                }
                                @Override public void onError(String error) {
                                    SwingUtilities.invokeLater(() -> {
                                        nextBtn.setEnabled(true);
                                        setMsg(msg, error, false);
                                    });
                                }
                            });
                }
                @Override public void onError(String error) {               // ya existe o error de red
                    SwingUtilities.invokeLater(() -> {
                        nextBtn.setEnabled(true);
                        setMsg(msg, error, false);
                    });
                }
            });
        });

        nameF.addActionListener(ev -> nextBtn.doClick());
        emailF.addActionListener(ev -> nextBtn.doClick());
        passF.addActionListener(ev -> nextBtn.doClick());
        pass2F.addActionListener(ev -> nextBtn.doClick());
        backBtn.addActionListener(e -> showLoginView());

        card.add(heading("Crear cuenta", "Completa los datos para registrarte"));
        card.add(Box.createVerticalStrut(24));

        card.add(lbl("Nombre"));
        card.add(Box.createVerticalStrut(6));
        card.add(nameF);

        card.add(Box.createVerticalStrut(14));
        card.add(lbl("Email"));
        card.add(Box.createVerticalStrut(6));
        card.add(emailF);

        card.add(Box.createVerticalStrut(14));
        card.add(lbl("Contraseña"));
        card.add(Box.createVerticalStrut(6));
        card.add(passF);

        card.add(Box.createVerticalStrut(14));
        card.add(lbl("Confirmar contraseña"));
        card.add(Box.createVerticalStrut(6));
        card.add(pass2F);

        card.add(Box.createVerticalStrut(10));
        card.add(msg);
        card.add(Box.createVerticalStrut(14));
        card.add(nextBtn);
        card.add(Box.createVerticalStrut(8));
        card.add(backBtn);

        swapCard(card);
    }

    // Verificación
    private void showVerificationView() {
        int cardW = Math.min((int) (getWidth() * 0.34), 400);
        int cardH = Math.min((int) (getHeight() * 0.58), 420);

        JPanel card = card(cardW, cardH);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(true);
        info.setBackground(new Color(207, 230, 252)); // azul claro tipo alert-info
        info.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x9e, 0xc5, 0xfe), 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel infoTxt = new JLabel("Hemos enviado un código de 6 dígitos a:");
        infoTxt.setFont(Theme.F_SMALL);
        infoTxt.setForeground(Theme.textPrimary());
        infoTxt.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel infoEmail = new JLabel(regEmail);
        infoEmail.setFont(new Font("Segoe UI", Font.BOLD, 12));
        infoEmail.setForeground(Theme.textPrimary());
        infoEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(infoTxt);
        info.add(Box.createVerticalStrut(4));
        info.add(infoEmail);

        RoundedField codeF = new RoundedField("000000");
        codeF.setHorizontalAlignment(JTextField.CENTER);
        codeF.setFont(new Font("Segoe UI", Font.BOLD, 20));
        codeF.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.IH + 6));

        JLabel msg = msgLabel();

        SuccessButton verifyBtn = new SuccessButton("Verificar y crear cuenta");
        SecondaryButton resendBtn = new SecondaryButton("Reenviar código");
        SecondaryButton cancelBtn = new SecondaryButton("Cancelar");

        verifyBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.BH));
        resendBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.BH));
        cancelBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.BH));

        verifyBtn.addActionListener(e -> {
            String introducido = codeF.getText().trim();

            if (!introducido.equals(codigoGenerado)) {
                setMsg(msg, "Código incorrecto. Inténtalo de nuevo.", false);
                codeF.setText("");
                return;
            }

            verifyBtn.setEnabled(false);
            resendBtn.setEnabled(false);
            setMsg(msg, "Creando cuenta...", true);

            AutenticacionService.crearUsuarioAsync(regNombre, regEmail, regPassword,
                new AutenticacionService.LoginCallback() {
                    @Override public void onSuccess(AutenticacionService.LoginResult result) {
                        SwingUtilities.invokeLater(() -> {
                            verifyBtn.setEnabled(true);
                            resendBtn.setEnabled(true);
                            SessionContext.establecer(result.nombre, result.email);
                            setMsg(msg, "Cuenta creada correctamente.", true);
                            new Timer(500, ev -> {
                                ((Timer) ev.getSource()).stop();
                                dispose();
                                new MenuScreen(result.nombre).setVisible(true);
                            }).start();
                        });
                    }
                    @Override public void onError(String error) {
                        SwingUtilities.invokeLater(() -> {
                            verifyBtn.setEnabled(true);
                            resendBtn.setEnabled(true);
                            setMsg(msg, error, false);
                        });
                    }
                });
        });

        resendBtn.addActionListener(e -> {
            resendBtn.setEnabled(false);
            setMsg(msg, "Enviando nuevo código...", true);

            String nuevoCodigo = AutenticacionService.generarCodigo();
            AutenticacionService.enviarCodigoAsync(regNombre, regEmail, nuevoCodigo, true,
                    new AutenticacionService.OperationCallback() {
                        @Override public void onSuccess(String m) {
                            SwingUtilities.invokeLater(() -> {
                                resendBtn.setEnabled(true);
                                codigoGenerado = nuevoCodigo;
                                codeF.setText("");
                                setMsg(msg, "Se ha enviado un nuevo código a tu correo.", true);
                            });
                        }
                        @Override public void onError(String error) {
                            SwingUtilities.invokeLater(() -> {
                                resendBtn.setEnabled(true);
                                setMsg(msg, error, false);
                            });
                        }
                    });
        });

        cancelBtn.addActionListener(e -> {
            regNombre = null;
            regEmail = null;
            regPassword = null;
            codigoGenerado = null;
            showRegisterView();
        });

        codeF.addActionListener(ev -> verifyBtn.doClick());

        card.add(heading("Verificación", "Introduce el código que recibiste por correo"));
        card.add(Box.createVerticalStrut(20));

        card.add(info);
        card.add(Box.createVerticalStrut(20));

        card.add(lbl("Código de verificación"));
        card.add(Box.createVerticalStrut(6));
        card.add(codeF);

        card.add(Box.createVerticalStrut(10));
        card.add(msg);
        card.add(Box.createVerticalStrut(14));
        card.add(verifyBtn);
        card.add(Box.createVerticalStrut(8));
        card.add(resendBtn);
        card.add(Box.createVerticalStrut(8));
        card.add(cancelBtn);

        swapCard(card);
    }

    // Intercambiar vistas
    private void swapCard(JPanel card) {
        cardHolder.removeAll();
        cardHolder.add(card);
        cardHolder.revalidate();
        cardHolder.repaint();
    }

    // ── Helpers de interfaz  ──────────────────────────────────────────────
    private JPanel card(int w, int h) {
        JPanel c = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = aa(g);

                // Sombra sutil
                g2.setColor(new Color(0, 0, 0, 22));
                g2.fill(new RoundRectangle2D.Float(4, 5, getWidth() - 4, getHeight() - 4, 10, 10));

                // Fondo de la tarjeta
                g2.setColor(Theme.bgCard());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 5, getHeight() - 5, 10, 10));

                // Borde bien marcado
                g2.setStroke(new BasicStroke(1.8f));
                g2.setColor(Theme.border());
                g2.draw(new RoundRectangle2D.Float(0.9f, 0.9f, getWidth() - 6.8f, getHeight() - 6.8f, 10, 10));

                g2.dispose();
            }
        };
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));
        c.setPreferredSize(new Dimension(w, h));
        c.setMaximumSize(new Dimension(w, h));
        return c;
    }

    private JPanel heading(String title, String sub) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel t = new JLabel(title);
        t.setFont(Theme.F_TITLE);
        t.setForeground(Theme.textPrimary());
        t.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel s = new JLabel(sub);
        s.setFont(Theme.F_SMALL);
        s.setForeground(Theme.textSecondary());
        s.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.border());
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(t);
        p.add(Box.createVerticalStrut(5));
        p.add(s);
        p.add(Box.createVerticalStrut(14));
        p.add(sep);
        return p;
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.F_LABEL);
        l.setForeground(Theme.textSecondary());
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel msgLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(Theme.F_SMALL);
        l.setForeground(Theme.error());
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void setMsg(JLabel l, String text, boolean ok) {
        l.setForeground(ok ? Theme.success() : Theme.error());
        l.setText(text);
    }

    private JButton ghostBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_SMALL);
        b.setForeground(Theme.textSecondary());
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    private void addDragSupport() {
        final Point[] s = {null};
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                s[0] = e.getPoint();
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (s[0] == null) return;
                Point loc = getLocation();
                setLocation(loc.x + e.getX() - s[0].x, loc.y + e.getY() - s[0].y);
            }
        });
    }
}