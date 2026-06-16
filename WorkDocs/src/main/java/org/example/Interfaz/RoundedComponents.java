package org.example.Interfaz;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class RoundedComponents {

    // ── Campo de texto ───────────────────────────────────────────────────────
    public static class RoundedField extends JTextField {
        private final String ph;
        private boolean focused;

        public RoundedField(String placeholder) {
            this.ph = placeholder;
            setOpaque(false);
            setFont(Theme.F_BODY);
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            setForeground(Theme.textPrimary());
            setCaretColor(Theme.textPrimary());
            Graphics2D g2 = aa(g);

            // Fondo blanco
            g2.setColor(Theme.inputBg());
            g2.fill(rr(0, 0, getWidth(), getHeight()));

            // Borde
            g2.setStroke(new BasicStroke(focused ? 2f : 1f));
            g2.setColor(focused ? Theme.borderFocus() : Theme.border());
            g2.draw(rr(0.5f, 0.5f, getWidth() - 1, getHeight() - 1));

            super.paintComponent(g);

            // Placeholder
            if (getText().isEmpty() && !isFocusOwner()) {
                g2.setColor(Theme.textSecondary());
                g2.setFont(Theme.F_BODY);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(ph, 12, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }
    }

    // ── Campo de contraseña ──────────────────────────────────────────────────
    public static class RoundedPasswordField extends JPasswordField {
        private final String ph;
        private boolean focused;

        public RoundedPasswordField(String placeholder) {
            this.ph = placeholder;
            setOpaque(false);
            setFont(Theme.F_BODY);
            setEchoChar('•');
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            setForeground(Theme.textPrimary());
            setCaretColor(Theme.textPrimary());
            Graphics2D g2 = aa(g);

            g2.setColor(Theme.inputBg());
            g2.fill(rr(0, 0, getWidth(), getHeight()));

            g2.setStroke(new BasicStroke(focused ? 2f : 1f));
            g2.setColor(focused ? Theme.borderFocus() : Theme.border());
            g2.draw(rr(0.5f, 0.5f, getWidth() - 1, getHeight() - 1));

            super.paintComponent(g);

            if (getPassword().length == 0 && !isFocusOwner()) {
                g2.setColor(Theme.textSecondary());
                g2.setFont(Theme.F_BODY);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(ph, 12, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }
    }

    // ── Botón Primario (Azul Bootstrap) ──────────────────────────────────────
    public static class PrimaryButton extends JButton {
        private boolean hovered;

        public PrimaryButton(String text) {
            super(text);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(Theme.F_BTN);
            setPreferredSize(new Dimension(0, Theme.BH));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            setForeground(Theme.btnPrimFg());
            Graphics2D g2 = aa(g);
            g2.setColor(hovered ? Theme.btnPrimHover() : Theme.btnPrimBg());
            g2.fill(rr(0, 0, getWidth(), getHeight()));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ── Botón Secundario (Outline Gris) ──────────────────────────────────────
    public static class SecondaryButton extends JButton {
        private boolean hovered;

        public SecondaryButton(String text) {
            super(text);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(Theme.F_BTN);
            setPreferredSize(new Dimension(0, Theme.BH));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            setForeground(hovered ? Theme.btnSecHoverFg() : Theme.btnSecFg());
            Graphics2D g2 = aa(g);

            if (hovered) {
                g2.setColor(Theme.btnSecHoverBg());
                g2.fill(rr(0, 0, getWidth(), getHeight()));
            }

            g2.setStroke(new BasicStroke(1f));
            g2.setColor(Theme.btnSecBorder());
            g2.draw(rr(0.5f, 0.5f, getWidth() - 1, getHeight() - 1));

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ── Botón Peligro (Rojo) ─────────────────────────────────────────────────
    public static class DangerButton extends JButton {
        private boolean hovered;

        public DangerButton(String text) {
            super(text);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(Theme.F_BTN);
            setPreferredSize(new Dimension(0, Theme.BH));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            setForeground(c(255, 255, 255));
            Graphics2D g2 = aa(g);
            g2.setColor(hovered ? c(200, 40, 56) : Theme.error());
            g2.fill(rr(0, 0, getWidth(), getHeight()));
            g2.dispose();
            super.paintComponent(g);
        }

        private Color c(int r, int g, int b) {
            return new Color(r, g, b);
        }
    }

    // ── Botón Éxito (Verde) ──────────────────────────────────────────────────
    public static class SuccessButton extends JButton {
        private boolean hovered;

        public SuccessButton(String text) {
            super(text);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(Theme.F_BTN);
            setPreferredSize(new Dimension(0, Theme.BH));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            setForeground(c(255, 255, 255));
            Graphics2D g2 = aa(g);
            g2.setColor(hovered ? c(20, 120, 70) : Theme.success());
            g2.fill(rr(0, 0, getWidth(), getHeight()));
            g2.dispose();
            super.paintComponent(g);
        }

        private Color c(int r, int g, int b) {
            return new Color(r, g, b);
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    public static Graphics2D aa(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    public static RoundRectangle2D.Float rr(float x, float y, float w, float h) {
        return new RoundRectangle2D.Float(x, y, w, h, Theme.R, Theme.R);
    }

    // ── Estilo para JComboBox (selects) ─────────────────────────────────────
    public static void styleCombo(JComboBox<?> combo) {
        combo.setFont(Theme.F_BODY);
        combo.setForeground(Theme.textPrimary());
        combo.setBackground(Theme.inputBg());
        combo.setFocusable(false);
        combo.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        combo.setPreferredSize(new Dimension(0, Theme.IH));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setFont(Theme.F_BODY);
                l.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                if (isSelected) {
                    l.setBackground(Theme.btnSecHoverBg());
                    l.setForeground(Theme.textPrimary());
                } else {
                    l.setBackground(Theme.inputBg());
                    l.setForeground(Theme.textPrimary());
                }
                return l;
            }
        });
        combo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton btn = new JButton("\u25BE");
                btn.setFont(Theme.F_SMALL);
                btn.setForeground(Theme.textSecondary());
                btn.setContentAreaFilled(false);
                btn.setBorderPainted(false);
                btn.setFocusPainted(false);
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                return btn;
            }

            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = aa(g);
                g2.setColor(Theme.inputBg());
                g2.fill(rr(0, 0, c.getWidth(), c.getHeight()));
                g2.setStroke(new BasicStroke(1.4f));
                g2.setColor(Theme.border());
                g2.draw(new RoundRectangle2D.Float(0.7f, 0.7f, c.getWidth() - 1.4f, c.getHeight() - 1.4f, Theme.R, Theme.R));
                g2.dispose();
                super.paint(g, c);
            }
        });
    }
}