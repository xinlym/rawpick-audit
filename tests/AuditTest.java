import cn.mccv.rawpick.Audit;
import cn.mccv.rawpick.TreeScan;
import java.io.IOException;
import java.util.*;

public class AuditTest {
    static void eq(Object want, Object got) {
        if (!want.equals(got)) throw new AssertionError("expected " + want + ", got " + got);
    }

    static void reject(TreeScan tree) throws Exception {
        try {
            tree.files("root");
            throw new AssertionError("unsafe tree accepted");
        } catch (IOException expected) {
            eq(true, expected.getMessage() != null);
        }
    }

    public static void main(String[] args) throws Exception {
        Audit.Report r = Audit.check(Arrays.asList("相册/Straße.1.JpeG", "other.txt"),
                                     Arrays.asList("卡/STRASSE.1.NEf", "Straße.1.xmp"));
        eq(1, r.unique);
        eq("卡/STRASSE.1.NEf", r.rows.get(0).paths.get(0));

        r = Audit.check(Arrays.asList("z.jpg", "a/z.JPG", ".jpg", "ı.jpg"),
                        Arrays.asList("z.png", "i.arw"));
        eq(3, r.missing);
        eq("a/z.JPG", r.rows.get(0).pick);
        eq(0, r.unique);

        r = Audit.check(Arrays.asList("x.jpg", "b/x.jpeg"), Arrays.asList(
            "old/day/x.cr3", "old/night/x.cr3", "day/x.cr3", "sub/X.ARW"));
        eq(2, r.ambiguous);
        eq(Arrays.asList("day/x.cr3", "old/day/x.cr3", "old/night/x.cr3", "sub/X.ARW"),
           r.rows.get(0).paths);
        eq(Arrays.asList("./day/x.cr3", "old/day/x.cr3", "night/x.cr3", "X.ARW"),
           r.rows.get(1).hints);

        eq(1, Audit.check(Arrays.asList("x.jpg"), Collections.emptyList()).missing);
        try {
            Audit.check(Collections.emptyList(), Collections.emptyList());
            throw new AssertionError("empty picks accepted");
        } catch (IOException expected) {
            eq(true, expected.getMessage().contains("JPEG"));
        }

        TreeScan ok = (id, add) -> {
            if (id.equals("root")) add.child("1", "卡", true);
            else add.child("2", "A.NEF", false);
        };
        eq(Arrays.asList("卡/A.NEF"), ok.files("root"));
        reject((id, add) -> add.child("root", "loop", true));
        reject((id, add) -> add.child("1", null, false));
        reject((id, add) -> { add.child("1", "x", false); add.child("2", "x", false); });
        reject((id, add) -> { add.child("1", "x", false); throw new IOException("partial"); });
        reject((id, add) -> TreeScan.requireComplete(true, false, 0, -1));
        reject((id, add) -> TreeScan.requireComplete(false, true, 2, 2));
        reject((id, add) -> TreeScan.requireComplete(false, false, 1, 3));
        TreeScan.requireComplete(false, false, 0, -1);
        TreeScan.requireComplete(false, false, 3, 3);

        r = Audit.check(Arrays.asList("a.jpg", "b.jpg", "c.jpg"),
                        Arrays.asList("a.nef", "c.arw", "c.dng"));
        eq(3, r.filtered(0).size());
        eq("b.jpg", r.filtered(1).get(0).pick);
        eq(1, r.filtered(2).size());
        eq(Arrays.asList("c.arw", "c.dng"), r.filtered(2).get(0).paths);
        eq(1, r.unique);
        eq(1, r.ambiguous);
        eq(1, r.missing);
        eq(3, r.count(0));
        for (int i = 1; i <= 3; i++) eq(1, r.count(i));
        Audit.Row detail = Audit.check(Arrays.asList("旅程/day/x.jpg"), Arrays.asList(
                "x.nef", "day/x.nef", "card/night/x.nef")).rows.get(0);
        eq("x.jpg", detail.filename());
        eq("旅程/day", detail.parent());
        eq("card/night/x.nef", detail.candidate(0));
        eq(5, detail.emphasis(0));
        eq("day/x.nef", detail.candidate(1));
        eq(0, detail.emphasis(1));
        eq("./x.nef", detail.candidate(2));
        eq(0, detail.emphasis(2));
        eq("", r.rows.get(0).parent());
        eq("a.nef", r.rows.get(0).candidate(0));
        eq(5, r.rows.get(0).emphasis(0));
        System.out.println("AuditTest OK");
    }
}
