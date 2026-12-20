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
        });
        until(() -> app.start.isEnabled());
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory(Paths.get("."), "demo ");
        Path picks = root.resolve("精选"), raw = root.resolve("原片"), empty = root.resolve("空目录");
        String[] names = {"精选/山谷.JPG", "精选/湖面.jpeg", "精选/日落.jpg", "原片/山谷.NEF",
                          "原片/卡一/日落.cr3", "原片/卡二/日落.cr3"};
        try {
            Files.createDirectory(empty);
            for (String name : names) {
                Path f = root.resolve(name);
                Files.createDirectories(f.getParent());
                Files.createFile(f);
            }
            SwingUtilities.invokeAndWait(() -> {
                DesktopApp.theme();
                app = new DesktopApp();
                app.setVisible(true);
                check(!app.start.isEnabled(), "initial state");
                check(app.start.getHeight() >= 44 && app.choose[0].getHeight() >= 44, "button size");
            });
            pick(0, picks);
            pick(1, raw);
            runAudit();
            SwingUtilities.invokeAndWait(() -> {
                check(app.results.getModel().getSize() == 3, "all");
                check(app.summary.getText().contains("匹配 1   缺失 1   重名 1"), "summary");
                for (int i : new int[]{1, 2}) {
                    app.filters[i].doClick();
                    check(app.results.getModel().getSize() == 1 &&
                          app.results.getModel().getElementAt(0).kind() == i, "filter");
                }
                app.filters[0].doClick();
            });
            if (args.length > 0) {
                Robot robot = new Robot();
                robot.waitForIdle();
                BufferedImage shot = robot.createScreenCapture(app.getBounds());
                ImageIO.write(shot, "png", new File(args[0]));
            }
            pick(0, empty);
            SwingUtilities.invokeAndWait(() -> check(app.results.getModel().getSize() == 0, "stale rows"));
            runAudit();
            SwingUtilities.invokeAndWait(() -> check(app.status.getText().contains("JPEG"), "empty"));
            pick(0, picks);
            runAudit();
            SwingUtilities.invokeAndWait(() -> check(app.results.getModel().getSize() == 3, "recovery"));
            System.out.println("DesktopTest OK");
        } finally {
            SwingUtilities.invokeAndWait(() -> { for (Window w : Window.getWindows()) w.dispose(); });
            for (String name : names) Files.deleteIfExists(root.resolve(name));
            for (Path p : new Path[]{raw.resolve("卡一"), raw.resolve("卡二"), raw, picks, empty, root})
                Files.deleteIfExists(p);
        }
    }
}
