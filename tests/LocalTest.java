import java.io.IOException;
import java.nio.file.*;
import java.util.Collections;

public class LocalTest {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory(Paths.get("."), "原片 test ");
        Path dir = root.resolve("卡"), file = dir.resolve("a.JPG"), link = root.resolve("alias");
        try {
            Files.createDirectory(dir);
            Files.createFile(file);
            try {
                DesktopApp.files(file);
                throw new AssertionError("not a folder");
            } catch (IOException expected) { }
            if (!System.getProperty("os.name").startsWith("Windows")) {
                Files.createSymbolicLink(link, dir.getFileName());
                try {
                    DesktopApp.files(link);
                    throw new AssertionError("symlink root");
                } catch (IOException expected) { }
            }
            if (!DesktopApp.files(root).equals(Collections.singletonList("卡/a.JPG")))
                throw new AssertionError("nested files or link handling");
            System.out.println("LocalTest OK");
        } finally {
            for (Path path : new Path[]{link, file, dir, root}) Files.deleteIfExists(path);
        }
    }
}
