package cn.mccv.rawpick;

import cn.mccv.rawpick.Language.Key;
import java.io.IOException;
import java.util.*;

/** Input paths are relative to their own root, with '/' separators. */
public final class Audit {
    private static final Set<String> JPEG = new HashSet<>(Arrays.asList("jpg", "jpeg"));
    private static final Set<String> RAW = new HashSet<>(Arrays.asList(
        "3fr", "arw", "cr2", "cr3", "crw", "dng", "erf", "fff", "iiq", "kdc", "mef",
        "mos", "mrw", "nef", "nrw", "orf", "pef", "raf", "raw", "rw2", "rwl", "sr2", "srf", "srw", "x3f"));

    // Full, context-independent folding (including expansions and final sigma).
    private static String fold(String text) {
        StringBuilder key = new StringBuilder(text.length());
        for (int i = 0; i < text.length();) {
            int c = text.codePointAt(i);
            i += Character.charCount(c);
            if (c < 128) key.append((char) Character.toLowerCase(c));
            else if (c == 0x131) key.appendCodePoint(c); // dotless i
            else if (c == 0x1e9e) key.append("ss");
            else key.append(new String(Character.toChars(c)).toUpperCase(Locale.ROOT).toLowerCase(Locale.ROOT));
        }
        return key.toString();
    }

    private static String stem(String path, Set<String> types) {
        int start = path.lastIndexOf('/') + 1, dot = path.lastIndexOf('.');
        if (dot <= start || !types.contains(fold(path.substring(dot + 1)))) return null;
        return fold(path.substring(start, dot));
    }

    private static List<String> distinguish(List<String> paths) {
        Map<String, Integer> counts = new HashMap<>();
        for (String path : paths) {
            for (int at = path.length(); at >= 0;) {
                at = path.lastIndexOf('/', at - 1);
                counts.merge(path.substring(at + 1), 1, Integer::sum);
            }
        }
        List<String> labels = new ArrayList<>();
        for (String path : paths) {
            int at = path.lastIndexOf('/');
            while (at >= 0 && counts.get(path.substring(at + 1)) > 1)
                at = path.lastIndexOf('/', at - 1);
            String suffix = path.substring(at + 1);
            labels.add(counts.get(suffix) == 1 ? suffix : "./" + path);
        }
        return labels;
    }

    public static final class Row {
        public final String pick;
        public final List<String> paths, hints;

        Row(String pick, List<String> paths, List<String> hints) {
            this.pick = pick;
            this.paths = paths;
            this.hints = hints;
        }

        public int kind() { return paths.isEmpty() ? 1 : paths.size() == 1 ? 0 : 2; }

        public String filename() { return pick.substring(pick.lastIndexOf('/') + 1); }
        public String parent() { return pick.substring(0, Math.max(0, pick.lastIndexOf('/'))); }

        // Highlight the distinguishing suffix in place; keep the root anchor when needed.
        public String candidate(int i) {
            return !hints.isEmpty() && hints.get(i).startsWith("./") ? hints.get(i) : paths.get(i);
        }

        public int emphasis(int i) {
            return candidate(i).length() - (hints.isEmpty() ? 0 : hints.get(i).length());
        }
    }

    public static final class Report {
        public final List<Row> rows = new ArrayList<>();
        public int unique, missing, ambiguous;

        public int count(int metric) {
            return metric == 0 ? rows.size() : metric == 1 ? unique : metric == 2 ? missing : ambiguous;
        }

        public List<Row> filtered(int filter) {
            if (filter == 0) return rows;
            List<Row> result = new ArrayList<>();
            for (Row row : rows) if (row.kind() == filter) result.add(row);
            return result;
        }

        public Key status() {
            return missing + ambiguous == 0 ? Key.DONE : Key.REVIEW;
        }
    }

    public static Report check(List<String> picks, List<String> archive) throws IOException {
        Map<String, List<String>> index = new HashMap<>();
        for (String path : archive) {
            String key = stem(path, RAW);
            if (key != null) index.computeIfAbsent(key, k -> new ArrayList<>()).add(path);
        }
        Report report = new Report();
        Map<String, List<String>> hints = new HashMap<>();
        for (String pick : picks) {
            String key = stem(pick, JPEG);
            if (key == null) continue;
            List<String> paths = index.getOrDefault(key, Collections.emptyList());
            if (paths.isEmpty()) report.missing++;
            else if (paths.size() == 1) report.unique++;
            else {
                report.ambiguous++;
                hints.computeIfAbsent(key, k -> {
                    paths.sort(Audit::compare);
                    return distinguish(paths);
                });
            }
            report.rows.add(new Row(pick, paths, hints.getOrDefault(key, Collections.emptyList())));
        }
        if (report.rows.isEmpty()) throw new Language.Failure(Key.NO_JPEG);
        report.rows.sort((a, b) -> compare(a.pick, b.pick));
        return report;
    }

    // Python sorts by Unicode code point, not UTF-16 code unit.
    private static int compare(String a, String b) {
        for (int i = 0; i < a.length() && i < b.length();) {
            int c = a.codePointAt(i), d = b.codePointAt(i);
            if (c != d) return c - d;
            i += Character.charCount(c);
        }
        return a.length() - b.length();
    }
}
