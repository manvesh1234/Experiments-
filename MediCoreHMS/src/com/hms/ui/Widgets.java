package com.hms.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.*;
import javax.swing.table.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.*;
import java.util.HashMap;
import java.util.Map;

/** Hand-painted, modern-looking Swing components. */
public final class Widgets {
    private Widgets() {}

    public static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    public static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(style, size));
        l.setForeground(color);
        return l;
    }

    /** Transparent panel that reports a white background (so rounded borders blend in). */
    public static JPanel clear(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        p.setBackground(Color.WHITE);
        return p;
    }

    // ================================================================ buttons
    public enum Kind { PRIMARY, SECONDARY, DANGER, GHOST }

    public static class Btn extends JButton {
        private final Kind kind;
        private boolean hover, down;

        public Btn(String text, Kind kind) {
            super(text);
            this.kind = kind;
            setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false); setOpaque(false);
            setFont(Theme.font(Font.BOLD, 13f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
            setForeground(kind == Kind.PRIMARY || kind == Kind.DANGER ? Color.WHITE
                    : kind == Kind.GHOST ? Theme.ACCENT_DARK : Theme.TEXT);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; down = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { down = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { down = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            int w = getWidth(), h = getHeight();
            Color bg;
            switch (kind) {
                case PRIMARY:   bg = down ? Theme.ACCENT_DARK.darker() : hover ? Theme.ACCENT_DARK : Theme.ACCENT; break;
                case DANGER:    bg = hover ? Theme.DANGER.darker() : Theme.DANGER; break;
                case SECONDARY: bg = hover ? new Color(0xF1F5F9) : Color.WHITE; break;
                default:        bg = hover ? Theme.ACCENT_SOFT : new Color(0, 0, 0, 0);
            }
            if (!isEnabled()) g.setComposite(AlphaComposite.SrcOver.derive(0.5f));
            g.setColor(bg);
            g.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
            if (kind == Kind.SECONDARY) { g.setColor(Theme.BORDER); g.drawRoundRect(0, 0, w - 1, h - 1, 12, 12); }
            g.dispose();
            super.paintComponent(g0);
        }
    }

    public static Btn primary(String t)   { return new Btn(t, Kind.PRIMARY); }
    public static Btn secondary(String t) { return new Btn(t, Kind.SECONDARY); }
    public static Btn danger(String t)    { return new Btn(t, Kind.DANGER); }
    public static Btn ghost(String t)     { return new Btn(t, Kind.GHOST); }

    // ================================================================== card
    public static class Card extends JPanel {
        private final int r;
        public Card(LayoutManager lm) { this(lm, 16); }
        public Card(LayoutManager lm, int r) {
            super(lm);
            this.r = r;
            setOpaque(false);
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(18, 20, 22, 20));
        }
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            int w = getWidth(), h = getHeight();
            for (int i = 0; i < 4; i++) {
                g.setColor(new Color(15, 23, 42, 9));
                g.fillRoundRect(i, i + 2, w - 2 * i, h - 2 * i - 2, r + 4, r + 4);
            }
            g.setColor(Color.WHITE);
            g.fillRoundRect(3, 1, w - 6, h - 6, r, r);
            g.setColor(new Color(0xEEF2F7));
            g.drawRoundRect(3, 1, w - 7, h - 7, r, r);
            g.dispose();
        }
    }

    // ================================================================ inputs
    static class FieldBorder extends AbstractBorder {
        @Override public void paintBorder(Component c, Graphics g0, int x, int y, int w, int h) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            Color pbg = c.getParent() != null ? c.getParent().getBackground() : Theme.CARD;
            Shape rr = new RoundRectangle2D.Float(x + .5f, y + .5f, w - 1, h - 1, 12, 12);
            Area corners = new Area(new Rectangle(x, y, w, h));
            corners.subtract(new Area(rr));
            g.setColor(pbg);
            g.fill(corners);
            boolean focus = c.hasFocus() || (c instanceof JComponent && ((JComponent) c).getClientProperty("focused") == Boolean.TRUE);
            g.setColor(focus ? Theme.ACCENT : Theme.BORDER);
            g.setStroke(new BasicStroke(focus ? 1.6f : 1f));
            g.draw(rr);
            g.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(9, 12, 9, 12); }
        @Override public Insets getBorderInsets(Component c, Insets i) { i.set(9, 12, 9, 12); return i; }
    }

    static void style(JComponent c) {
        c.setFont(Theme.font(Font.PLAIN, 14f));
        c.setForeground(Theme.TEXT);
        c.setBackground(Color.WHITE);
        c.setBorder(new FieldBorder());
        if (c instanceof JTextComponent) ((JTextComponent) c).setCaretColor(Theme.ACCENT);
        c.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { c.repaint(); }
            @Override public void focusLost(FocusEvent e) { c.repaint(); }
        });
    }

    public static class Field extends JTextField {
        private String hint;
        public Field(int cols) { super(cols); style(this); }
        public Field hint(String h) { hint = h; return this; }
        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            if (hint != null && getText().isEmpty()) {
                Graphics2D g = (Graphics2D) g0.create();
                aa(g);
                g.setColor(new Color(0x94A3B8));
                g.setFont(getFont());
                FontMetrics fm = g.getFontMetrics();
                g.drawString(hint, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g.dispose();
            }
        }
    }

    public static Field field(int cols) { return new Field(cols); }

    public static JPasswordField password(int cols) {
        JPasswordField p = new JPasswordField(cols);
        style(p);
        return p;
    }

    public static JScrollPane textArea(JTextArea ta, int rows) {
        ta.setRows(rows);
        ta.setLineWrap(true); ta.setWrapStyleWord(true);
        ta.setFont(Theme.font(Font.PLAIN, 14f));
        ta.setForeground(Theme.TEXT);
        ta.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        JScrollPane sp = new JScrollPane(ta);
        sp.setBorder(new FieldBorder());
        sp.getVerticalScrollBar().setUI(new Slim());
        ta.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { sp.putClientProperty("focused", true); sp.repaint(); }
            @Override public void focusLost(FocusEvent e) { sp.putClientProperty("focused", false); sp.repaint(); }
        });
        return sp;
    }

    public static class Combo<T> extends JComboBox<T> {
        public Combo() {
            setUI(new BasicComboBoxUI() {
                @Override protected JButton createArrowButton() {
                    JButton b = new JButton() {
                        @Override protected void paintComponent(Graphics g0) {
                            Graphics2D g = (Graphics2D) g0.create();
                            aa(g);
                            g.setColor(Theme.MUTED);
                            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                            int cx = getWidth() / 2, cy = getHeight() / 2;
                            g.drawLine(cx - 4, cy - 2, cx, cy + 2);
                            g.drawLine(cx, cy + 2, cx + 4, cy - 2);
                            g.dispose();
                        }
                    };
                    b.setBorder(BorderFactory.createEmptyBorder());
                    b.setContentAreaFilled(false);
                    b.setFocusable(false);
                    return b;
                }
                @Override public void paintCurrentValueBackground(Graphics g, Rectangle r, boolean f) {
                    g.setColor(Color.WHITE);
                    g.fillRect(r.x, r.y, r.width, r.height);
                }
            });
            style(this);
            setRenderer(new DefaultListCellRenderer() {
                @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                    super.getListCellRendererComponent(l, v, i, s, f);
                    setBorder(i < 0 ? BorderFactory.createEmptyBorder(1, 0, 1, 0) : BorderFactory.createEmptyBorder(8, 12, 8, 12));
                    setBackground(s && i >= 0 ? Theme.ACCENT_SOFT : Color.WHITE);
                    setForeground(Theme.TEXT);
                    return this;
                }
            });
            setMaximumRowCount(8);
            Object popup = getAccessibleContext().getAccessibleChild(0);
            if (popup instanceof JComponent) ((JComponent) popup).setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        }
        @SafeVarargs public static <E> Combo<E> of(E... items) {
            Combo<E> c = new Combo<>();
            for (E e : items) c.addItem(e);
            return c;
        }
    }

    // ================================================================ scroll
    static class Slim extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() { thumbColor = new Color(0xCBD5E1); trackColor = Color.WHITE; }
        private JButton zero() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b; }
        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {}
        @Override protected void paintThumb(Graphics g0, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(isThumbRollover() ? new Color(0x94A3B8) : thumbColor);
            g.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g.dispose();
        }
        @Override public Dimension getPreferredSize(JComponent c) { return new Dimension(10, 10); }
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUI(new Slim());
        sp.getHorizontalScrollBar().setUI(new Slim());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    // ================================================================ table
    private static final Map<String, Color> BADGE = new HashMap<>();
    static {
        for (String s : new String[]{"Paid", "Available", "Outpatient"}) BADGE.put(s, Theme.OK);
        BADGE.put("Outpatient", Theme.MUTED);
        for (String s : new String[]{"Admitted", "Active"}) BADGE.put(s, Theme.INFO);
        BADGE.put("Discharged", Theme.MUTED);
        BADGE.put("On Leave", Theme.WARN);
        BADGE.put("Partial", Theme.WARN);
        BADGE.put("Unpaid", Theme.DANGER);
    }

    private static class Badge extends JComponent {
        String text = ""; Color bg = Color.WHITE;
        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            aa(g);
            g.setColor(bg); g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(new Color(0xF1F5F9)); g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            Color c = BADGE.getOrDefault(text, Theme.MUTED);
            g.setFont(Theme.font(Font.BOLD, 11.5f));
            FontMetrics fm = g.getFontMetrics();
            int pw = fm.stringWidth(text) + 34, ph = 24, x = 12, y = (getHeight() - ph) / 2;
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 30));
            g.fillRoundRect(x, y, pw, ph, ph, ph);
            g.setColor(c);
            g.fillOval(x + 10, y + ph / 2 - 3, 6, 6);
            g.drawString(text, x + 22, y + (ph + fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
        @Override public Dimension getPreferredSize() {
            return new Dimension(getFontMetrics(Theme.font(Font.BOLD, 11.5f)).stringWidth(text) + 46, 44);
        }
    }

    public static class Table extends JTable {
        public Table(String... cols) {
            super(model(cols));
            setRowHeight(44);
            setShowGrid(false);
            setIntercellSpacing(new Dimension(0, 0));
            setFillsViewportHeight(true);
            setSelectionBackground(Theme.ACCENT_SOFT);
            setSelectionForeground(Theme.TEXT);
            setAutoCreateRowSorter(true);
            setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            getTableHeader().setReorderingAllowed(false);
            getTableHeader().setPreferredSize(new Dimension(0, 40));
            getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
                @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                    super.getTableCellRendererComponent(t, v == null ? "" : v.toString().toUpperCase(), false, false, r, c);
                    setBackground(new Color(0xF8FAFC));
                    setForeground(Theme.MUTED);
                    setFont(Theme.font(Font.BOLD, 11f));
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                            BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                    setHorizontalAlignment(t.getColumnClass(c) == Double.class ? RIGHT : LEFT);
                    return this;
                }
            });
            Cell cell = new Cell();
            for (Class<?> k : new Class<?>[]{Object.class, String.class, Number.class, Double.class, Integer.class,
                    Long.class, Boolean.class, LocalDate.class, LocalDateTime.class})
                setDefaultRenderer(k, cell);
        }

        private static DefaultTableModel model(String[] cols) {
            return new DefaultTableModel(cols, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
                @Override public Class<?> getColumnClass(int c) {
                    for (int r = 0; r < getRowCount(); r++) { Object v = getValueAt(r, c); if (v != null) return v.getClass(); }
                    return Object.class;
                }
            };
        }

        public DefaultTableModel m() { return (DefaultTableModel) getModel(); }

        /** Size every column to its content (header or widest of the first 50 cells). */
        public void fitColumns() {
            for (int c = 0; c < getColumnCount(); c++) {
                javax.swing.table.TableColumn col = getColumnModel().getColumn(c);
                Component hc = getTableHeader().getDefaultRenderer().getTableCellRendererComponent(this, col.getHeaderValue(), false, false, -1, c);
                int w = hc.getPreferredSize().width + 8;
                for (int r = 0; r < Math.min(getRowCount(), 50); r++)
                    w = Math.max(w, prepareRenderer(getCellRenderer(r, c), r, c).getPreferredSize().width);
                col.setPreferredWidth(Math.min(w + 18, 340));
            }
        }

        /** Selected row's first column (the record id), or null. */
        public String selectedId() {
            int r = getSelectedRow();
            return r < 0 ? null : String.valueOf(getValueAt(r, 0));
        }

        private static class Cell extends DefaultTableCellRenderer {
            private final Badge badge = new Badge();
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Color bg = sel ? Theme.ACCENT_SOFT : Color.WHITE;
                if (v != null && t.getColumnName(col).endsWith("Status")) {
                    badge.text = v.toString(); badge.bg = bg;
                    return badge;
                }
                String s; int align = LEFT;
                if (v instanceof Double) { s = Fmt.money((Double) v); align = RIGHT; }
                else if (v instanceof LocalDateTime) s = Fmt.dt((LocalDateTime) v);
                else if (v instanceof LocalDate) s = Fmt.date((LocalDate) v);
                else s = v == null ? "—" : v.toString();
                super.getTableCellRendererComponent(t, s, sel, false, row, col);
                setHorizontalAlignment(align);
                setBackground(bg);
                setForeground(col == 0 ? Theme.MUTED : Theme.TEXT);
                setFont(Theme.font(col == 1 ? Font.BOLD : Font.PLAIN, 13f));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xF1F5F9)),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return this;
            }
        }
    }
}
