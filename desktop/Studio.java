import cn.mccv.rawpick.Audit;
import cn.mccv.rawpick.Language;
import java.awt.*;
import java.awt.geom.Path2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;

/** Swing drawing and reusable components, in logical pixels. */
final class Studio {
    static final Color PAPER = new Color(0xF4F3EF), INK = new Color(0x202723),
            GREEN = new Color(0x006D61), MUTED = new Color(0x626C67), LINE = new Color(0xDEDFD9),
            TRACK = new Color(0xEEEFEA), MINT = new Color(0xE2F3ED), WHITE = Color.WHITE;
    static final Color[] STATUS = {GREEN, new Color(0xAD3832), new Color(0x90510B)};
    static final Color[] TINT = {MINT, new Color(0xFCEBE7), new Color(0xFCF0D9)};
    static Font base = new Font(Font.DIALOG, Font.PLAIN, 15);
    static int px(int n) { return Math.round(n * base.getSize2D() / 15f); }
    static Font type(int size, boolean bold) { return base.deriveFont(bold ? Font.BOLD : Font.PLAIN, (float) px(size)); }
    static EmptyBorder pad(int y, int x) { return new EmptyBorder(px(y), px(x), px(y), px(x)); }

    private static Graphics2D smooth(Graphics g) {
        Graphics2D p = (Graphics2D) g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        p.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return p;
    }

    static JPanel panel(LayoutManager layout) {
        JPanel v = new JPanel(layout);
        v.setOpaque(false);
        return v;
    }

    static JPanel box(LayoutManager layout, Color fill, Color outline, int radius) {
        JPanel v = new JPanel(layout) {
            protected void paintComponent(Graphics g) {
                Graphics2D p = smooth(g);
                rounded(p, getWidth(), getHeight(), getBackground(), outline, radius);
                p.dispose();
            }
        };
        v.setOpaque(false);
        v.setBackground(fill);
        return v;
    }

    private static void rounded(Graphics2D p, int w, int h, Color fill, Color edge, int radius) {
        int arc = px(radius * 2);
        p.setColor(fill);
        p.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
        if (edge != null) {
            p.setColor(edge);
            p.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        }
    }

    static JLabel label(int size, boolean bold, Color color) {
        JLabel v = new JLabel();
        v.putClientProperty("html.disable", true);
        v.setFont(type(size, bold));
        v.setForeground(color);
        return v;
    }

    enum Mark { BRAND, PHOTO, ARCHIVE, ARROW, EMPTY, LOCK, DOWN }

    static Icon icon(Mark mark, int size, Color color) {
        return new Icon() {
            public int getIconWidth() { return px(size); }
            public int getIconHeight() { return px(size); }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D p = smooth(g);
                p.translate(x, y);
                p.scale(px(size) / 32.0, px(size) / 32.0);
                p.setColor(color);
                p.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                switch (mark) {
                    case BRAND:
                    case EMPTY:
                        p.fillRoundRect(0, 0, 32, 32, 9, 9);
                        p.setColor(mark == Mark.BRAND ? WHITE : GREEN);
                        p.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        for (int i = 0; i < 4; i++) {
                            p.drawLine(6, 10, 6, 6);
                            p.drawLine(6, 6, 10, 6);
                            p.rotate(Math.PI / 2, 16, 16);
                        }
                        Path2D blade = new Path2D.Float();
                        blade.moveTo(16, 7); blade.lineTo(23, 11); blade.lineTo(18, 11);
                        blade.lineTo(13, 15); blade.closePath();
                        for (int i = 0; i < 6; i++) {
                            p.fill(blade);
                            p.rotate(Math.PI / 3, 16, 16);
                        }
                        break;
                    case PHOTO:
                        p.drawRoundRect(3, 5, 26, 22, 5, 5);
                        p.fillOval(8, 10, 5, 5);
                        p.drawPolyline(new int[]{4, 11, 15, 21, 29}, new int[]{23, 18, 21, 14, 22}, 5);
                        break;
                    case ARCHIVE:
                        p.drawRoundRect(3, 5, 26, 7, 3, 3);
                        p.drawPolyline(new int[]{5, 5, 27, 27}, new int[]{12, 27, 27, 12}, 4);
                        p.drawLine(13, 17, 19, 17);
                        break;
                    case LOCK:
                        p.drawRoundRect(6, 14, 20, 14, 4, 4);
                        p.drawArc(10, 3, 12, 20, 0, 180);
                        p.drawLine(16, 20, 16, 22);
                        break;
                    case ARROW:
                        p.drawLine(4, 16, 27, 16);
                        p.drawPolyline(new int[]{18, 27, 18}, new int[]{7, 16, 25}, 3);
                        break;
                    case DOWN:
                        p.drawPolyline(new int[]{6, 16, 26}, new int[]{11, 21, 11}, 3);
                        break;
                }
                p.dispose();
            }
        };
    }

    enum Action { PRIMARY, CHOOSE, SEGMENT }

    static JButton button(Action role) {
        JButton b = new JButton();
        b.setUI(new BasicButtonUI() {
            public void paint(Graphics g, JComponent component) {
                Graphics2D p = smooth(g);
                ButtonModel m = b.getModel();
                boolean primary = role == Action.PRIMARY, segment = role == Action.SEGMENT;
                boolean down = m.isPressed() && m.isArmed();
                Color fill = primary ? GREEN : segment && !m.isSelected() ? TRACK : WHITE;
                Color ink = primary ? WHITE : segment && !m.isSelected() ? MUTED : GREEN;
                if (!m.isEnabled()) {
                    if (primary) fill = new Color(0xDCE6E1);
                    ink = MUTED;
                } else if (down || m.isRollover()) {
                    fill = primary ? (down ? new Color(0x00493F) : new Color(0x005C52)) : (down ? new Color(0xCAE7DE) : MINT);
                }
                int w = b.getWidth(), h = b.getHeight();
                rounded(p, w, h, fill, primary || segment && !m.isSelected() ? null : LINE, segment ? 7 : 9);
                if (b.hasFocus()) {
                    p.setStroke(new BasicStroke(2));
                    p.setColor(primary ? WHITE : GREEN);
                    p.drawRoundRect(3, 3, w - 7, h - 7, px(12), px(12));
                }
                p.setColor(ink);
                p.setFont(b.getFont());
                FontMetrics fm = p.getFontMetrics();
                int x = (w - fm.stringWidth(b.getText()) - (primary ? px(30) : 0)) / 2;
                p.drawString(b.getText(), x, (h + fm.getAscent() - fm.getDescent()) / 2);
                if (primary) icon(Mark.ARROW, 20, ink).paintIcon(b, p, w - x - px(20), (h - px(20)) / 2);
                p.dispose();
            }
        });
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorder(null);
        b.setRolloverEnabled(true);
        b.setFont(type(role == Action.PRIMARY ? 16 : 14, true));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(px(86), px(role == Action.PRIMARY ? 52 : 44)));
        return b;
    }

    static void stylePicker(JComboBox<Language> picker) {
        picker.setUI(new BasicComboBoxUI() {
            protected JButton createArrowButton() {
                JButton arrow = new JButton(icon(Mark.DOWN, 15, INK));
                arrow.setContentAreaFilled(false);
                arrow.setBorder(null);
                return arrow;
            }
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean focus) { }
            public void paint(Graphics g, JComponent c) {
                Graphics2D p = smooth(g);
                rounded(p, c.getWidth(), c.getHeight(), WHITE, c.hasFocus() ? GREEN : LINE, 9);
                super.paint(p, c);
                p.dispose();
            }
        });
        picker.setBorder(null);
        picker.setOpaque(false);
    }

    static final class Meter extends JComponent {
        Audit.Report report;
        Meter() { setPreferredSize(new Dimension(1, px(6))); }
        protected void paintComponent(Graphics g) {
            Graphics2D p = smooth(g);
            int w = getWidth(), h = getHeight();
            p.clip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, h, h));
            p.setColor(TRACK);
            p.fillRect(0, 0, w, h);
            if (report != null && report.count(0) > 0) {
                int left = 0, sum = 0;
                for (int i = 0; i < 3; i++) {
                    sum += report.count(i + 1);
                    int end = (int) Math.round(w * (double) sum / report.count(0));
                    p.setColor(STATUS[i]);
                    p.fillRect(left, 0, end - left, h);
                    left = end;
                }
            }
            p.dispose();
        }
    }

    static final class ResultCell extends JPanel implements ListCellRenderer<Audit.Row> {
        final JLabel filename = label(16, true, INK), badge = label(12, true, GREEN);
        final JPanel details = panel(new GridLayout(0, 1, 0, px(3)));
        private final JLabel parent = label(12, false, MUTED);
        private final JPanel chip = box(new BorderLayout(), MINT, null, 7);
        Language language;

        ResultCell() {
            super(new BorderLayout(px(12), 0));
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE), pad(14, 3)));
            JPanel header = panel(new BorderLayout(px(12), 0));
            header.add(filename);
            badge.setBorder(pad(4, 9));
            chip.add(badge);
            header.add(chip, BorderLayout.EAST);
            JPanel info = panel(new BorderLayout(0, px(3)));
            info.add(header, BorderLayout.NORTH);
            info.add(parent);
            info.add(details, BorderLayout.SOUTH);
            add(info);
            JLabel photo = new JLabel(icon(Mark.PHOTO, 21, MUTED));
            photo.setVerticalAlignment(SwingConstants.TOP);
            photo.setBorder(new EmptyBorder(px(3), 0, 0, 0));
            add(photo, BorderLayout.WEST);
        }

        public Component getListCellRendererComponent(JList<? extends Audit.Row> list, Audit.Row row,
                                                       int index, boolean selected, boolean focus) {
            setBackground(selected || focus ? MINT : WHITE);
            filename.setText(row.filename());
            parent.setText(row.parent());
            parent.setVisible(!row.parent().isEmpty());
            badge.setText(language.badge(row));
            badge.setForeground(STATUS[row.kind()]);
            chip.setBackground(TINT[row.kind()]);
            details.setVisible(!row.paths.isEmpty());
            while (details.getComponentCount() > row.paths.size()) details.remove(details.getComponentCount() - 1);
            for (int i = 0; i < row.paths.size(); i++) {
                if (i == details.getComponentCount()) {
                    JPanel line = panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                    line.add(label(14, false, MUTED));
                    line.add(label(14, true, INK));
                    details.add(line);
                }
                JPanel line = (JPanel) details.getComponent(i);
                String path = row.candidate(i);
                int split = row.emphasis(i);
                ((JLabel) line.getComponent(0)).setText(path.substring(0, split));
                ((JLabel) line.getComponent(1)).setText(path.substring(split));
            }
            return this;
        }
    }
}
