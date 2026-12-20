package cn.mccv.rawpick;

import java.io.IOException;
import java.util.*;

/** Walk opaque document IDs. Never return a partial or ambiguous namespace. */
public interface TreeScan {
    interface Children {
        void child(String id, String name, boolean directory) throws IOException;
    }

    void query(String parent, Children add) throws IOException;

    static void requireComplete(boolean loading, boolean error, int count, int total) throws IOException {
        if (loading || error || count < 0 || (total != -1 && total != count))
            throw new Language.Failure(Language.Key.PARTIAL);
    }

    default List<String> files(String root) throws IOException {
        Map<String, String> directories = new HashMap<>();
        Deque<String> todo = new ArrayDeque<>();
        directories.put(root, "");
        todo.push(root);
        List<String> files = new ArrayList<>();
        while (!todo.isEmpty()) {
            if (Thread.currentThread().isInterrupted()) throw new Language.Failure(Language.Key.STOPPED);
            String id = todo.pop(), prefix = directories.get(id);
            Set<String> names = new HashSet<>();
            query(id, (child, name, dir) -> {
                if (child == null || child.isEmpty() || name == null || name.isEmpty()
                        || name.equals(".") || name.equals("..") || name.contains("/") || !names.add(name))
                    throw new Language.Failure(Language.Key.INVALID);
                if (dir) {
                    if (directories.put(child, prefix + name + "/") != null)
                        throw new Language.Failure(Language.Key.LOOP);
                    todo.push(child);
                } else files.add(prefix + name);
            });
        }
        return files;
    }
}
