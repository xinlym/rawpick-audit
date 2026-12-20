import cn.mccv.rawpick.Language;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.concurrent.FutureTask;
import java.util.function.BooleanSupplier;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Real Swing dialogs, buttons and worker. Optional argument: screenshot filename. */
public class DesktopTest {
    private static DesktopApp app;

    static void check(boolean valid, String label) {
        if (!valid) throw new AssertionError(label);
    }

    static void until(BooleanSupplier condition) throws Exception {
        long end = System.nanoTime() + 15000000000L;
        while (System.nanoTime() < end) {
            FutureTask<Boolean> task = new FutureTask<>(condition::getAsBoolean);
            SwingUtilities.invokeLater(task);
            if (task.get()) return;
            Thread.sleep(40);
        }
        throw new AssertionError("Swing timeout");
    }

    static JFileChooser chooser(Container root) {
        if (root instanceof JFileChooser) return (JFileChooser) root;
        for (Component child : root.getComponents()) {
            if (!(child instanceof Container)) continue;
            JFileChooser found = chooser((Container) child);
            if (found != null) return found;
        }
        return null;
    }

    static void pick(int slot, Path dir) throws Exception {
        SwingUtilities.invokeLater(() -> app.choose[slot].doClick());
        until(() -> {
            for (Window w : app.getOwnedWindows()) {
                if (!w.isShowing()) continue;
                JFileChooser dialog = chooser(w);
                if (dialog == null) continue;
                dialog.setSelectedFile(dir.toAbsolutePath().normalize().toFile());
                dialog.approveSelection();
                return true;
            }
            return false;
        });
        until(() -> dir.toAbsolutePath().normalize().toString().equals(app.paths[slot].getText()));
    }

    static void runAudit() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            check(app.start.isEnabled(), "not ready");
            app.start.doClick();
            check(!app.choose[0].isEnabled() && !app.start.isEnabled(), "busy controls");
            app.language.setSelectedItem(Language.JA);
            check(app.status.getText().equals(Language.JA.text(Language.Key.BUSY)), "switch while busy");
            app.language.setSelectedItem(Language.EN);
            check(!app.start.isEnabled() && app.start.getText().equals("Checking files…"), "still busy");
        });
        until(() -> app.start.isEnabled());
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory(Paths.get("."), "demo ");
        Path picks = root.resolve("Picks"), raw = root.resolve("Archive"), empty = root.resolve("Empty");
        Path setting = root.resolve("language");
        String[] names = {"Picks/Lake.JPG", "Picks/River.jpeg", "Picks/Sunset.jpg", "Archive/Lake.NEF",
                          "Archive/Card A/Sunset.cr3", "Archive/Card B/Sunset.cr3"};
        try {
            Files.createDirectory(empty);
            for (String name : names) {
                Path f = root.resolve(name);
                Files.createDirectories(f.getParent());
                Files.createFile(f);
            }
            SwingUtilities.invokeAndWait(() -> {
                DesktopApp.theme();
                app = new DesktopApp(setting);
                app.setVisible(true);
                check(app.language.getSelectedItem() == Language.AUTO, "first launch");
                app.language.setSelectedItem(Language.ZH_TW);
                DesktopApp reopened = new DesktopApp(setting);
                check(reopened.language.getSelectedItem() == Language.ZH_TW &&
                        reopened.start.getText().equals("開始核對"), "restore on restart");
                reopened.dispose();
                app.language.setSelectedItem(Language.EN);
                check(app.start.getText().equals("Check files"), "English");
                check(!app.start.isEnabled(), "initial state");
                check(app.empty.isShowing() && app.empty.getIcon() != null, "illustrated empty state");
                check(app.start.getLocationOnScreen().x + app.start.getWidth() <
                        app.filters[0].getLocationOnScreen().x, "two separate work areas");
                check(app.start.getHeight() >= 44 && app.choose[0].getHeight() >= 44 &&
                        app.filters[1].getHeight() >= 44 && app.language.getHeight() >= 44, "control size");
            });
            pick(0, picks);
            pick(1, raw);
            runAudit();
            SwingUtilities.invokeAndWait(() -> {
                check(app.results.getModel().getSize() == 3, "all");
                check(app.leaves[0].getText().equals("Picks") && app.leaves[1].getText().equals("Archive"), "folder ends");
                check(app.counts[0].getText().equals("3"), "total");
                for (int i = 1; i < 4; i++) check(app.counts[i].getText().equals("1"), "count");
                Rectangle before = app.filters[2].getBounds();
                for (int i : new int[]{1, 2}) {
                    app.filters[i].doClick();
                    app.validate();
                    check(app.filters[i].isSelected() && app.filters[2].getBounds().equals(before), "stable segments");
                    check(app.results.getModel().getSize() == 1 &&
                          app.results.getModel().getElementAt(0).kind() == i, "filter");
                }
                for (Language lang : new Language[]{Language.ZH_CN, Language.ZH_TW, Language.JA, Language.EN}) {
                    app.language.setSelectedItem(lang);
                    check(app.filters[2].getText().equals(lang.filter(2)), "translated filter");
                    check(app.status.getText().equals(lang.text(Language.Key.REVIEW)), "translated status");
                    check(app.results.getModel().getSize() == 1, "filter retained");
                    Studio.ResultCell cell = (Studio.ResultCell) app.results.getCellRenderer().getListCellRendererComponent(
                            app.results, app.results.getModel().getElementAt(0), 0, false, false);
                    check(cell.badge.getText().equals(lang.filter(2)), "translated badge");
                    check(cell.filename.getText().equals("Sunset.jpg"), "file title");
                    check(cell.details.getComponentCount() == 2, "one line per candidate");
                    JPanel first = (JPanel) cell.details.getComponent(0);
                    JLabel prefix = (JLabel) first.getComponent(0), hint = (JLabel) first.getComponent(1);
                    check((prefix.getText() + hint.getText()).equals("Card A/Sunset.cr3") &&
                            hint.getFont().isBold(), "one path with distinguishing suffix emphasized");
                    check(Language.read(setting) == lang, "saved language");
                }
                app.filters[0].doClick();
                check(app.results.getModel().getSize() == 3, "all retained");
            });
            if (args.length > 0) {
                Robot robot = new Robot();
                robot.waitForIdle();
                BufferedImage shot = robot.createScreenCapture(app.getBounds());
                ImageIO.write(shot, "png", new File(args[0]));
            }
            pick(0, empty);
            SwingUtilities.invokeAndWait(() -> check(app.results.getModel().getSize() == 0 &&
                    app.counts[0].getText().equals("0"), "stale rows or statistics"));
            runAudit();
            SwingUtilities.invokeAndWait(() -> {
                check(app.status.getText().contains("No JPEG"), "empty");
                app.language.setSelectedItem(Language.JA);
                check(app.status.getText().equals(Language.JA.text(Language.Key.NO_JPEG)), "translated error");
                app.language.setSelectedItem(Language.AUTO);
                check(Language.read(setting) == Language.AUTO, "restore system");
            });
            pick(0, picks);
            runAudit();
            SwingUtilities.invokeAndWait(() -> check(app.results.getModel().getSize() == 3, "recovery"));
            pick(1, empty);
            runAudit();
            SwingUtilities.invokeAndWait(() -> {
                app.filters[2].doClick();
                check(app.empty.isShowing() && app.empty.getText().equals(Language.EN.empty(2)), "empty filter");
                check(app.counts[2].getText().equals("3"), "filter retained overall counts");
                app.filters[0].doClick();
                check(app.results.isShowing() && app.results.getModel().getSize() == 3, "restore results");
            });
            System.out.println("DesktopTest OK");
        } finally {
            SwingUtilities.invokeAndWait(() -> { for (Window w : Window.getWindows()) w.dispose(); });
            for (String name : names) Files.deleteIfExists(root.resolve(name));
            for (Path p : new Path[]{raw.resolve("Card A"), raw.resolve("Card B"), raw, picks, empty, setting, root})
                Files.deleteIfExists(p);
        }
    }
}
