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
            throw new IOException("文件夹尚未完整加载，请稍后重试。");
    }

    default List<String> files(String root) throws IOException {
        Map<String, String> directories = new HashMap<>();
        Deque<String> todo = new ArrayDeque<>();
        directories.put(root, "");
        todo.push(root);
        List<String> files = new ArrayList<>();
        while (!todo.isEmpty()) {
            if (Thread.currentThread().isInterrupted()) throw new IOException("已停止核对");
            String id = todo.pop(), prefix = directories.get(id);
            Set<String> names = new HashSet<>();
            query(id, (child, name, dir) -> {
                if (child == null || child.isEmpty() || name == null || name.isEmpty()
                        || name.equals(".") || name.equals("..") || name.contains("/") || !names.add(name))
                    throw new IOException("文件信息缺失或重名，请更换文件夹。");
                if (dir) {
                    if (directories.put(child, prefix + name + "/") != null)
                        throw new IOException("发现重复或循环目录，请更换文件夹。");
                    todo.push(child);
                } else files.add(prefix + name);
            });
        }
        return files;
    }
}
