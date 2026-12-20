import cn.mccv.rawpick.Audit;
import cn.mccv.rawpick.Language;
import cn.mccv.rawpick.Language.Key;
import java.nio.file.*;
import java.util.*;
import static cn.mccv.rawpick.Language.*;

/** Headless: no UI, system preference changes or photo files. */
public class LanguageTest {
    private static void eq(Object expected, Object actual) {
        if (!expected.equals(actual)) throw new AssertionError(expected + " != " + actual);
    }

    public static void main(String[] args) throws Exception {
        eq(AUTO, load(null));
        eq(EN, load("unsupported").resolve(Locale.JAPAN));
        eq(EN, AUTO.resolve(Locale.FRANCE));
        eq(EN, AUTO.resolve(Locale.ROOT));
        eq(EN, AUTO.resolve(null));
        eq(JA, AUTO.resolve(Locale.JAPAN));
        eq(ZH_CN, AUTO.resolve(Locale.CHINA));
        for (String tag : Arrays.asList("zh", "zh-SG", "zh-Hans-TW"))
            eq(ZH_CN, AUTO.resolve(Locale.forLanguageTag(tag)));
        for (String tag : Arrays.asList("zh-TW", "zh-HK", "zh-MO", "zh-Hant-CN"))
            eq(ZH_TW, AUTO.resolve(Locale.forLanguageTag(tag)));
        eq(EN, EN.resolve(Locale.JAPAN));
        eq(EN, AUTO.resolve(Locale.US));

        Path dir = Files.createTempDirectory(Paths.get("."), "lang-");
        Path setting = dir.resolve("choice");
        try {
            eq(AUTO, Language.read(setting));
            for (Language language : new Language[]{EN, ZH_CN, ZH_TW, JA, AUTO}) {
                language.save(setting);
                eq(language, Language.read(setting));
                eq(language, load(language.code));
            }
            eq(JA, Language.read(setting).resolve(Locale.JAPAN));
        } finally {
            Files.deleteIfExists(setting);
            Files.delete(dir);
        }
        Audit.Report r = Audit.check(Arrays.asList("a.jpg", "b.jpg", "c.jpg"),
                Arrays.asList("a.nef", "c.cr3", "folder/c.cr3"));
        eq(Key.REVIEW, r.status());
        eq(Key.DONE, Audit.check(Arrays.asList("a.jpg"), Arrays.asList("a.nef")).status());
        try {
            Audit.check(Collections.emptyList(), Collections.emptyList());
            throw new AssertionError("missing error");
        } catch (java.io.IOException ex) {
            eq(Key.NO_JPEG, Language.error(ex));
        }
        String[] start = {"Check files", "开始核对", "開始核對", "照合開始"};
        String[] missing = {"Missing", "缺失", "缺失", "未検出"};
        String[] multiple = {"Multiple", "重名", "重名", "重複"};
        int i = 0;
        for (Language lang : new Language[]{EN, ZH_CN, ZH_TW, JA}) {
            for (Key key : Key.values()) eq(false, lang.text(key).trim().isEmpty());
            eq(start[i], lang.text(Key.START));
            eq(missing[i], lang.filter(1));
            eq(multiple[i], lang.filter(2));
            eq(true, lang.summary(r).contains(missing[i] + " 1"));
            eq(lang.text(Key.MATCHED), lang.badge(r.rows.get(0)));
            eq(missing[i], lang.badge(r.rows.get(1)));
            eq(multiple[i], lang.badge(r.rows.get(2)));
            eq(lang.text(Key.TOTAL), lang.metric(0));
            eq(multiple[i], lang.metric(3));
            eq(true, lang.text(Key.NO_JPEG).contains("JPEG"));
            i++;
        }
        eq(Key.FAILED, Language.error(new SecurityException("system message")));
        eq(Key.LOOP, Language.error(new Language.Failure(Key.LOOP)));
        eq("System default", AUTO.label(EN));
        eq("Auto", AUTO.compact(EN));
        eq("日本語", JA.compact(EN));
        System.out.println("LanguageTest OK");
    }
}
