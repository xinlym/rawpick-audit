import cn.mccv.rawpick.Audit;
import cn.mccv.rawpick.Language;
import cn.mccv.rawpick.Language.Key;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.FontUIResource;

public final class DesktopApp extends JFrame {
    static List<String> files(Path root) throws IOException {
        root = root.toAbsolutePath();
        Path current = root.getRoot();
        for (Path part : root) {
            current = current.resolve(part);
            if (!Files.readAttributes(current, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS).isDirectory())
                throw new Language.Failure(Key.NOT_FOLDER);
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

    private static Font font;
    final JButton[] choose = new JButton[2], filters = new JButton[3];
    final JTextField[] paths = new JTextField[2];
    final JLabel[] leaves = new JLabel[2], counts = new JLabel[4];
    final JButton start = Studio.button(Studio.Action.PRIMARY);
    final JTextArea status = new JTextArea(3, 1);
    final JComboBox<Language> language = new JComboBox<>(Language.values());
    private final JLabel title = Studio.label(23, true, Studio.INK), tag = Studio.label(13, false, Studio.MUTED);
    private final JLabel sources = Studio.label(19, true, Studio.INK), summary = Studio.label(19, true, Studio.INK);
    private final JLabel[] folders = new JLabel[2], metrics = new JLabel[4];
    private final Studio.Meter meter = new Studio.Meter();
    private final Studio.ResultCell renderer = new Studio.ResultCell();
    private Language ui;
    private Key state;
    private int activeFilter;
    final JList<Audit.Row> results = new JList<>();
    private final Path[] roots = new Path[2];
    private Audit.Report report;
    final JLabel empty = Studio.label(16, true, Studio.MUTED);
    private final CardLayout cards = new CardLayout();
    private final JPanel body = Studio.panel(cards);

    private static int px(int value) { return Studio.px(value); }

    static void theme() {
        Font system = UIManager.getFont("Label.font");
        int size = Math.max(15, system.getSize() + 2);
        // JDK 9+ normally scales Swing coordinates. Older Windows JREs need DPI units.
        if (System.getProperty("java.specification.version").equals("1.8") && File.separator.equals("\\"))
            size = Math.max(size, Math.round(15f * Toolkit.getDefaultToolkit().getScreenResolution() / 96));
        font = new Font(Font.DIALOG, Font.PLAIN, size);
        for (String name : new String[]{"Microsoft YaHei UI", "PingFang SC", "Noto Sans CJK SC", "Noto Sans CJK JP", "Yu Gothic UI", "Hiragino Sans"}) {
            Font candidate = new Font(name, Font.PLAIN, size);
            if (!candidate.getFamily().equals(Font.DIALOG) && candidate.canDisplayUpTo("原片核对繁體日本語フォルダ") < 0) {
                font = candidate;
                break;
            }
        }
        Studio.base = font;
        for (Object key : new ArrayList<>(UIManager.getDefaults().keySet()))
            if (key.toString().endsWith(".font")) UIManager.put(key, new FontUIResource(font));
    }

    private JPanel folder(int index) {
        JPanel group = Studio.panel(new BorderLayout(0, px(10)));
        JLabel label = folders[index] = Studio.label(14, true, Studio.INK);
        label.setIcon(Studio.icon(index == 0 ? Studio.Mark.PHOTO : Studio.Mark.ARCHIVE, 21, Studio.GREEN));
        label.setIconTextGap(px(9));
        group.add(label, BorderLayout.NORTH);
        JPanel row = Studio.box(new BorderLayout(px(10), 0), Studio.WHITE, Studio.LINE, 10);
        row.setBorder(Studio.pad(12, 12));
        JPanel info = Studio.panel(new BorderLayout(0, px(4)));
        leaves[index] = Studio.label(16, true, Studio.INK);
        leaves[index].setPreferredSize(new Dimension(1, px(24)));
        info.add(leaves[index], BorderLayout.NORTH);
        JTextField path = paths[index] = new JTextField(1);
        path.setEditable(false);
        path.setBackground(Studio.WHITE);
        path.setFont(Studio.type(12, false));
        path.setForeground(Studio.MUTED);
        path.setBorder(new EmptyBorder(1, 1, 1, 1));
        path.setPreferredSize(new Dimension(1, px(18)));
        path.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) { path.setBorder(BorderFactory.createLineBorder(Studio.GREEN)); }
            public void focusLost(java.awt.event.FocusEvent e) { path.setBorder(new EmptyBorder(1, 1, 1, 1)); }
        });
        info.add(path);
        row.add(info);
        JButton button = choose[index] = Studio.button(Studio.Action.CHOOSE);
        button.addActionListener(e -> {
            try {
                select(index);
            } catch (SecurityException | InvalidPathException ex) {
                refresh(null, Key.PICKER);
            }
        });
        row.add(button, BorderLayout.EAST);
        group.add(row);
        return group;
    }

    DesktopApp() {
        this(Paths.get(System.getProperty("user.home"), ".rawpick-language"));
    }

    DesktopApp(Path setting) {
        Language choice = Language.read(setting);
        ui = choice.resolve(Locale.getDefault(Locale.Category.DISPLAY));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel page = new JPanel(new BorderLayout(0, px(22))) {
            public void paint(Graphics g) {
                Graphics2D copy = (Graphics2D) g.create();
                copy.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                super.paint(copy);
                copy.dispose();
            }
        };
        page.setBackground(Studio.PAPER);
        page.setBorder(Studio.pad(22, 26));
        setContentPane(page);
        JPanel heading = Studio.panel(new BorderLayout(px(12), 0));
        title.setIcon(Studio.icon(Studio.Mark.BRAND, 40, Studio.GREEN));
        title.setIconTextGap(px(12));
        heading.add(title, BorderLayout.WEST);
        Studio.stylePicker(language);
        language.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                Language lang = (Language) value;
                String text = lang == null ? "" : index < 0 ? lang.compact(DesktopApp.this.ui) : lang.label(DesktopApp.this.ui);
                super.getListCellRendererComponent(list, text, index, selected, focus);
                setBorder(Studio.pad(0, 10));
                setPreferredSize(new Dimension(px(160), px(44)));
                setOpaque(index >= 0);
                setForeground(Studio.INK);
                setBackground(selected ? Studio.MINT : Studio.WHITE);
                return this;
            }
        });
        language.setPreferredSize(new Dimension(px(170), px(44)));
        language.setSelectedItem(choice);
        language.addActionListener(e -> {
            Language selected = (Language) language.getSelectedItem();
            ui = selected.resolve(Locale.getDefault(Locale.Category.DISPLAY));
            translate();
            try {
                selected.save(setting);
            } catch (IOException | SecurityException ex) {
                JOptionPane.showMessageDialog(this, ui.text(Key.SAVE_FAILED), getTitle(), JOptionPane.WARNING_MESSAGE);
            }
        });
        heading.add(language, BorderLayout.EAST);
        page.add(heading, BorderLayout.NORTH);
        JPanel work = Studio.panel(new BorderLayout(px(22), 0));
        work.add(inputs(), BorderLayout.WEST);
        work.add(output());
        page.add(work);
        refresh(null, Key.READY);
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(screen.width, px(870)), Math.min(screen.height, px(610))));
        setSize(Math.min(screen.width, px(1100)), Math.min(screen.height, px(730)));
        setLocationRelativeTo(null);
    }

    private JPanel inputs() {
        JPanel side = Studio.box(new BorderLayout(), Studio.WHITE, Studio.LINE, 15);
        side.setBorder(Studio.pad(22, 20));
        side.setPreferredSize(new Dimension(px(332), 1));
        JPanel stack = Studio.panel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridwidth = GridBagConstraints.REMAINDER;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        stack.add(sources, c);
        c.insets = new Insets(px(24), 0, 0, 0);
        stack.add(folder(0), c);
        stack.add(folder(1), c);
        start.addActionListener(e -> scan());
        stack.add(start, c);
        status.setFont(Studio.type(14, false));
        status.setOpaque(false);
        status.setEditable(false);
        status.setFocusable(false);
        status.setLineWrap(true);
        status.setWrapStyleWord(true);
        status.setBorder(null);
        c.insets.top = px(12);
        stack.add(status, c);
        JPanel top = new JPanel(new BorderLayout()) {
            public Dimension getPreferredSize() {
                return new Dimension(1, super.getPreferredSize().height);
            }
        };
        top.setOpaque(false);
        top.add(stack, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(top, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(px(18));
        side.add(scroll);
        tag.setIcon(Studio.icon(Studio.Mark.LOCK, 17, Studio.MUTED));
        tag.setIconTextGap(px(8));
        tag.setBorder(new EmptyBorder(px(14), 0, 0, 0));
        side.add(tag, BorderLayout.SOUTH);
        return side;
    }

    private JPanel output() {
        JPanel area = Studio.box(new BorderLayout(0, px(10)), Studio.WHITE, Studio.LINE, 15);
        area.setBorder(Studio.pad(22, 24));
        JPanel overview = Studio.panel(new BorderLayout(0, px(18)));
        overview.add(summary, BorderLayout.NORTH);
        JPanel stats = Studio.panel(new BorderLayout(0, px(14)));
        JPanel columns = Studio.panel(new GridLayout(1, 4, px(6), 0));
        for (int i = 0; i < 4; i++) {
            JPanel metric = Studio.panel(new BorderLayout(0, px(3)));
            metrics[i] = Studio.label(13, false, Studio.MUTED);
            counts[i] = Studio.label(27, true, i == 0 ? Studio.INK : Studio.STATUS[i - 1]);
            metric.add(metrics[i], BorderLayout.NORTH);
            metric.add(counts[i]);
            columns.add(metric);
        }
        stats.add(columns);
        stats.add(meter, BorderLayout.SOUTH);
        overview.add(stats);
        JPanel bar = Studio.box(new GridLayout(1, 3, px(3), 0), Studio.TRACK, null, 10);
        bar.setBorder(Studio.pad(4, 4));
        for (int i = 0; i < filters.length; i++) {
            final int index = i;
            filters[i] = Studio.button(Studio.Action.SEGMENT);
            filters[i].addActionListener(e -> filter(index));
            bar.add(filters[i]);
        }
        overview.add(bar, BorderLayout.SOUTH);
        area.add(overview, BorderLayout.NORTH);
        empty.setIcon(Studio.icon(Studio.Mark.EMPTY, 60, Studio.MINT));
        empty.setHorizontalAlignment(SwingConstants.CENTER);
        empty.setHorizontalTextPosition(SwingConstants.CENTER);
        empty.setVerticalTextPosition(SwingConstants.BOTTOM);
        empty.setIconTextGap(px(16));
        body.add(empty, "empty");
        results.setBackground(Studio.WHITE);
        results.setCellRenderer(renderer);
        JScrollPane scroll = new JScrollPane(results);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Studio.WHITE);
        body.add(scroll, "rows");
        area.add(body);
        return area;
    }

    private void select(int index) {
        JFileChooser dialog = new JFileChooser(roots[index] == null ? null : roots[index].toFile());
        dialog.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        dialog.setAcceptAllFileFilterUsed(false);
        dialog.setDialogTitle(ui.folder(index));
        if (dialog.showDialog(this, ui.text(Key.CHOOSE)) != JFileChooser.APPROVE_OPTION
                || dialog.getSelectedFile() == null) return;
        roots[index] = dialog.getSelectedFile().toPath();
        paths[index].setText(roots[index].toString());
        paths[index].setCaretPosition(0);
        paths[index].setToolTipText(paths[index].getText());
        leaves[index].setToolTipText(paths[index].getText());
        refresh(null, ready() ? Key.SELECTED : Key.READY);
    }

    private boolean ready() { return roots[0] != null && roots[1] != null; }

    private void filter(int which) {
        activeFilter = which;
        for (int i = 0; i < filters.length; i++) {
            filters[i].setText(ui.filter(i));
            filters[i].setSelected(i == which);
            filters[i].setEnabled(report != null);
        }
        List<Audit.Row> rows = report == null ? java.util.Collections.emptyList() : report.filtered(which);
        results.setModel(new AbstractListModel<Audit.Row>() {
            public int getSize() { return rows.size(); }
            public Audit.Row getElementAt(int i) { return rows.get(i); }
        });
        empty.setText(state == Key.BUSY ? ui.text(state) : ui.empty(which));
        cards.show(body, rows.isEmpty() ? "empty" : "rows");
        if (!rows.isEmpty()) results.scrollRectToVisible(new Rectangle(0, 0, 1, 1));
    }

    private void refresh(Audit.Report next, Key message) {
        report = next;
        state = message;
        activeFilter = 0;
        translate();
    }

    private void translate() {
        boolean busy = state == Key.BUSY;
        setTitle(ui.text(Key.TITLE));
        title.setText(getTitle());
        renderer.language = ui;
        sources.setText(ui.text(Key.FOLDERS));
        tag.setText(ui.text(Key.TAG));
        language.setToolTipText(ui.text(Key.LANGUAGE));
        language.getAccessibleContext().setAccessibleName(ui.text(Key.LANGUAGE));
        language.repaint();
        for (int i = 0; i < choose.length; i++) {
            folders[i].setText(ui.folder(i));
            Path root = roots[i];
            leaves[i].setText(root == null ? ui.text(Key.UNSET) :
                    (root.getFileName() == null ? root : root.getFileName()).toString());
            leaves[i].setForeground(root == null ? Studio.MUTED : Studio.INK);
            paths[i].setVisible(root != null);
            choose[i].setEnabled(!busy);
            choose[i].setText(ui.text(Key.CHOOSE));
            choose[i].getAccessibleContext().setAccessibleName(ui.text(Key.CHOOSE) + " · " + ui.folder(i));
        }
        status.setText(ui.text(state));
        status.setForeground(state == Key.DONE ? Studio.GREEN : state == Key.REVIEW ? Studio.STATUS[2] :
                busy || state == Key.READY || state == Key.SELECTED ? Studio.MUTED : Studio.STATUS[1]);
        summary.setText(ui.text(Key.RESULTS));
        summary.setToolTipText(report == null ? null : ui.summary(report));
        for (int i = 0; i < 4; i++) {
            metrics[i].setText(ui.metric(i));
            String number = String.valueOf(report == null ? 0 : report.count(i));
            counts[i].setText(number);
            counts[i].setFont(Studio.type(Math.min(27, 128 / number.length()), true));
            counts[i].getAccessibleContext().setAccessibleName(ui.metric(i) + " " + counts[i].getText());
        }
        meter.report = report;
        meter.repaint();
        start.setEnabled(!busy && ready());
        start.setText(ui.text(busy ? Key.BUSY : Key.START));
        filter(activeFilter);
    }

    private void scan() {
        refresh(null, Key.BUSY);
        new SwingWorker<Audit.Report, Void>() {
            protected Audit.Report doInBackground() throws IOException {
                return Audit.check(files(roots[0]), files(roots[1]));
            }
            protected void done() {
                try {
                    Audit.Report r = get();
                    refresh(r, r.status());
                } catch (ExecutionException e) {
                    refresh(null, Language.error(e.getCause()));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    refresh(null, Key.STOPPED);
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
