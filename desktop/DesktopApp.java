import cn.mccv.rawpick.Audit;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;

public final class DesktopApp extends JFrame {
    static List<String> files(Path root) throws IOException {
        root = root.toAbsolutePath();
        Path current = root.getRoot();
        for (Path part : root) {
            current = current.resolve(part);
            if (!Files.readAttributes(current, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS).isDirectory())
                throw new IOException("请选择实际文件夹，不要选择链接。");
        }
        final Path base = root;
        List<String> paths = new ArrayList<>();
        Files.walkFileTree(base, new SimpleFileVisitor<Path>() {
            public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) {
                if (attrs.isRegularFile())
                    paths.add(base.relativize(path).toString().replace(File.separatorChar, '/'));
                return FileVisitResult.CONTINUE;
            }
        });
        return paths;
    }

    private static final Color INK = new Color(0x172E3A), TEAL = new Color(0x006C60),
            LIGHT = new Color(0xF1F6F6), MUTED = new Color(0x506473), WHITE = Color.WHITE;
    private static Font font;
    private static int unit;
    final JButton[] choose = new JButton[2], filters = new JButton[3];
    final JTextField[] paths = new JTextField[2];
    final JButton start = new JButton("开始核对");
    final JLabel status = new JLabel(Audit.READY), summary = new JLabel("核对结果");
    final JList<Audit.Row> results = new JList<>();
    private final Path[] roots = new Path[2];
    private Audit.Report report;
    private final JLabel empty = new JLabel("核对后将在这里显示结果", SwingConstants.CENTER);
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);

    static void theme() {
        Font system = UIManager.getFont("Label.font");
        int size = Math.max(15, system.getSize() + 2);
        // JDK 9+ normally scales Swing coordinates. Older Windows JREs need DPI units.
        if (System.getProperty("java.specification.version").equals("1.8") && File.separator.equals("\\"))
            size = Math.max(size, Math.round(15f * Toolkit.getDefaultToolkit().getScreenResolution() / 96));
        font = new Font(Font.DIALOG, Font.PLAIN, size);
        for (String name : new String[]{"Microsoft YaHei UI", "PingFang SC", "Noto Sans CJK SC", "WenQuanYi Zen Hei"}) {
            Font candidate = new Font(name, Font.PLAIN, size);
            if (!candidate.getFamily().equals(Font.DIALOG) && candidate.canDisplayUpTo("原片核对") < 0) {
                font = candidate;
                break;
            }
        }
        unit = Math.max(46, size * 3);
        for (Object key : new ArrayList<>(UIManager.getDefaults().keySet()))
            if (key.toString().endsWith(".font")) UIManager.put(key, new FontUIResource(font));
    }

    private static JPanel panel(LayoutManager layout, Color color) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(color);
        return panel;
    }

    private static void style(JButton button, boolean active) {
        // Native Aqua buttons may ignore custom foreground/background combinations.
        button.setUI(new BasicButtonUI());
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBackground(active ? TEAL : WHITE);
        button.setForeground(active ? WHITE : TEAL);
        button.setFont(font.deriveFont(Font.BOLD));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(0, 16, 0, 16));
        button.setPreferredSize(new Dimension(Math.max(unit * 2, button.getPreferredSize().width), unit));
    }

    private JPanel folder(int index, String name) {
        JPanel row = panel(new BorderLayout(12, 0), WHITE);
        JLabel label = new JLabel(name);
        label.setForeground(INK);
        label.setFont(font.deriveFont(Font.BOLD));
        label.setBorder(new EmptyBorder(0, 14, 0, 0));
        label.setPreferredSize(new Dimension(unit * 3, unit));
        row.add(label, BorderLayout.WEST);
        JTextField path = paths[index] = new JTextField("尚未选择");
        path.setEditable(false);
        path.setBackground(WHITE);
        path.setForeground(MUTED);
        path.setBorder(null);
        row.add(path);
        JButton button = choose[index] = new JButton("选择");
        style(button, false);
        button.getAccessibleContext().setAccessibleName("选择" + name);
        button.addActionListener(e -> select(index));
        row.add(button, BorderLayout.EAST);
        return row;
    }

    DesktopApp() {
        super("原片核对");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel page = panel(new BorderLayout(0, 12), LIGHT);
        page.setBorder(new EmptyBorder(16, 24, 22, 24));
        setContentPane(page);
        JPanel top = panel(new GridLayout(0, 1, 0, 8), LIGHT);
        JPanel heading = panel(new BorderLayout(), LIGHT);
        JLabel title = new JLabel("原片核对");
        title.setForeground(INK);
        title.setFont(font.deriveFont(Font.BOLD, font.getSize2D() * 1.7f));
        heading.add(title, BorderLayout.WEST);
        JLabel tag = new JLabel("仅核对文件名  /  本地只读");
        tag.setForeground(MUTED);
        heading.add(tag, BorderLayout.EAST);
        top.add(heading);
        top.add(folder(0, "选片 · JPEG"));
        top.add(folder(1, "原片 · RAW"));
        style(start, true);
        start.addActionListener(e -> scan());
        top.add(start);
        status.setForeground(MUTED);
        top.add(status);
        summary.setForeground(INK);
        summary.setFont(font.deriveFont(Font.BOLD));
        top.add(summary);
        JPanel controls = panel(new GridLayout(1, 3, 6, 0), LIGHT);
        for (int i = 0; i < filters.length; i++) {
            final int filter = i;
            filters[i] = new JButton(Audit.FILTERS[i]);
            style(filters[i], false);
            filters[i].addActionListener(e -> filter(filter));
            controls.add(filters[i]);
        }
        top.add(controls);
        page.add(top, BorderLayout.NORTH);
        empty.setForeground(MUTED);
        body.setBackground(WHITE);
        body.add(empty, "empty");
        JTextArea cell = new JTextArea();
        cell.setFont(font);
        cell.setBorder(new EmptyBorder(10, 14, 10, 14));
        results.setCellRenderer((list, row, index, selected, focus) -> {
            cell.setText(row.toString());
            cell.setForeground(row.kind() == 1 ? new Color(0xAC3535) :
                    row.kind() == 2 ? new Color(0x905006) : TEAL);
            cell.setBackground(selected ? new Color(0xDEF2EF) : index % 2 == 0 ? WHITE : LIGHT);
            return cell;
        });
        JScrollPane scroll = new JScrollPane(results);
        scroll.setBorder(null);
        body.add(scroll, "rows");
        page.add(body);
        refresh(null, Audit.READY, false);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setMinimumSize(new Dimension(12 * unit, Math.min(screen.height - 60, unit * 10 + 90)));
        setSize(Math.min(screen.width - 40, 18 * unit), Math.min(screen.height - 60, 16 * unit));
        setLocationRelativeTo(null);
    }

    private void select(int index) {
        JFileChooser dialog = new JFileChooser(roots[index] == null ? null : roots[index].toFile());
        dialog.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        dialog.setAcceptAllFileFilterUsed(false);
        dialog.setDialogTitle(index == 0 ? "选择选片文件夹" : "选择原片文件夹");
        if (dialog.showDialog(this, "选择文件夹") != JFileChooser.APPROVE_OPTION
                || dialog.getSelectedFile() == null) return;
        roots[index] = dialog.getSelectedFile().toPath();
        paths[index].setText(roots[index].toString());
        paths[index].setToolTipText(paths[index].getText());
        refresh(null, ready() ? "已选择两个文件夹，可以开始核对。" : Audit.READY, false);
    }

    private boolean ready() { return roots[0] != null && roots[1] != null; }

    private void filter(int which) {
        for (int i = 0; i < filters.length; i++) {
            filters[i].setBackground(i == which ? new Color(0xCDECE6) : WHITE);
            filters[i].setEnabled(report != null);
        }
        List<Audit.Row> rows = report == null ? java.util.Collections.emptyList() : report.filtered(which);
        results.setModel(new AbstractListModel<Audit.Row>() {
            public int getSize() { return rows.size(); }
            public Audit.Row getElementAt(int i) { return rows.get(i); }
        });
        empty.setText(report == null ? "核对后将在这里显示结果" : "没有" + Audit.FILTERS[which] + "项");
        cards.show(body, rows.isEmpty() ? "empty" : "rows");
        if (!rows.isEmpty()) results.scrollRectToVisible(new Rectangle(0, 0, 1, 1));
    }

    private void refresh(Audit.Report next, String message, boolean busy) {
        report = next;
        status.setText(message);
        summary.setText(next == null ? "核对结果" : next.summary());
        for (JButton button : choose) button.setEnabled(!busy);
        start.setEnabled(!busy && ready());
        start.setBackground(start.isEnabled() ? TEAL : new Color(0xD3E3E2));
        start.setText(busy ? "正在核对…" : "开始核对");
        filter(0);
    }

    private void scan() {
        refresh(null, Audit.BUSY, true);
        new SwingWorker<Audit.Report, Void>() {
            protected Audit.Report doInBackground() throws IOException {
                return Audit.check(files(roots[0]), files(roots[1]));
            }
            protected void done() {
                try {
                    Audit.Report r = get();
                    refresh(r, r.status(), false);
                } catch (ExecutionException e) {
                    Throwable t = e.getCause();
                    refresh(null, t.getClass() == IOException.class ? t.getMessage() : Audit.FAILED, false);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    refresh(null, Audit.FAILED, false);
                }
            }
        }.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            theme();
            new DesktopApp().setVisible(true);
        });
    }
}
