package cn.mccv.rawpick;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** Store the choice, not the resolved system language. */
public enum Language {
    AUTO("auto", ""), EN("en", "English"), ZH_CN("zh-Hans", "简体中文"),
    ZH_TW("zh-Hant", "繁體中文"), JA("ja", "日本語");

    public final String code;
    private final String name;

    Language(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static Language load(String code) {
        if (code == null) return AUTO;
        for (Language choice : values()) if (choice.code.equals(code)) return choice;
        return EN;
    }

    public Language resolve(Locale system) {
        if (this != AUTO) return this;
        if (system == null) return EN;
        if ("ja".equals(system.getLanguage())) return JA;
        if (!"zh".equals(system.getLanguage())) return EN;
        if ("Hant".equals(system.getScript())) return ZH_TW;
        if ("Hans".equals(system.getScript())) return ZH_CN;
        String region = system.getCountry();
        return "TW".equals(region) || "HK".equals(region) || "MO".equals(region) ? ZH_TW : ZH_CN;
    }

    public static Language read(Path file) {
        try {
            return load(new String(Files.readAllBytes(file), StandardCharsets.UTF_8).trim());
        } catch (IOException | SecurityException ignored) {
            return AUTO;
        }
    }

    public void save(Path file) throws IOException {
        Files.write(file, code.getBytes(StandardCharsets.UTF_8));
    }

    public enum Key {
        TITLE("RawPick", "原片核对", "原片核對", "原版照合"),
        LANGUAGE("Language", "语言", "語言", "言語"),
        SYSTEM("System default", "跟随系统", "跟隨系統", "システム設定"),
        TAG("File names only · Read-only", "仅核对文件名 · 只读", "僅核對檔名 · 唯讀", "ファイル名のみ · 読み取り専用"),
        PICKS("JPEG picks", "选片 · JPEG", "選片 · JPEG", "選択済み JPEG"),
        ARCHIVE("RAW archive", "原片 · RAW", "原片 · RAW", "RAW の保存先"),
        CHOOSE("Choose", "选择", "選擇", "選択"),
        UNSET("No folder selected", "尚未选择", "尚未選擇", "未選択"),
        START("Check files", "开始核对", "開始核對", "照合開始"),
        BUSY("Checking files…", "正在核对…", "正在核對…", "照合中…"),
        RESULTS("Results", "核对结果", "核對結果", "照合結果"),
        READY("Choose both folders to compare file names.", "选择两个文件夹，只核对文件名。",
                "選擇兩個資料夾，僅核對檔名。", "ファイル名を照合するフォルダを 2 つ選んでください。"),
        SELECTED("Both folders selected. Ready to check.", "已选择两个文件夹，可以开始核对。",
                "已選擇兩個資料夾，可以開始核對。", "両方のフォルダを選択しました。照合を開始できます。"),
        DONE("Done. All picks matched.", "核对完成，全部匹配。", "核對完成，全部相符。", "照合完了。すべて一致しました。"),
        REVIEW("Done. Review missing or multiple matches.", "核对完成，请复核缺失和重名项。",
                "核對完成，請檢查缺失和重名項目。", "照合完了。未検出・重複の項目を確認してください。"),
        ALL("All", "全部", "全部", "すべて"),
        TOTAL("Total", "总计", "總計", "合計"),
        MATCHED("Matched", "匹配", "相符", "一致"),
        ORIGINAL("RAW", "原片", "原片", "原本"),
        MISSING("Missing", "缺失", "缺失", "未検出"),
        MULTIPLE("Multiple", "重名", "重名", "重複"),
        EMPTY("Results will appear here.", "核对后将在这里显示结果", "核對結果會顯示在這裡", "ここに照合結果が表示されます。"),
        NONE_MISSING("No missing files.", "没有缺失项", "沒有缺失項目", "未検出の項目はありません。"),
        NONE_MULTIPLE("No multiple matches.", "没有重名项", "沒有重名項目", "重複する項目はありません。"),
        FAILED("Scan failed. Check access or choose another folder.", "无法完整读取，请检查权限或重选文件夹。",
                "無法完整讀取，請檢查權限或重選資料夾。", "読み取れません。権限を確認するか、フォルダを選び直してください。"),
        PICKER("Cannot open the folder picker. Check system settings.", "无法打开文件夹选择器，请检查系统设置。",
                "無法開啟資料夾選擇器，請檢查系統設定。", "フォルダ選択画面を開けません。システム設定を確認してください。"),
        NO_JPEG("No JPEG picks found. Choose another folder.", "选片文件夹中没有 JPEG，请重新选择。",
                "選片資料夾中沒有 JPEG，請重新選擇。", "JPEG がありません。別のフォルダを選んでください。"),
        NOT_FOLDER("Select a folder, not a link.", "请选择实际文件夹，不要选择链接。",
                "請選擇實際資料夾，而非連結。", "リンクではなくフォルダを選んでください。"),
        PARTIAL("Folder not fully loaded. Try again later.", "文件夹尚未完整加载，请稍后重试。",
                "資料夾尚未完整載入，請稍後重試。", "読み込みが完了していません。後でもう一度お試しください。"),
        INVALID("Incomplete or duplicate entries. Choose another folder.", "文件信息缺失或重名，请更换文件夹。",
                "檔案資訊缺失或重名，請更換資料夾。", "項目に欠落または重複があります。別のフォルダを選んでください。"),
        LOOP("Repeated folder or loop detected. Choose another folder.", "发现重复或循环目录，请更换文件夹。",
                "發現重複或循環目錄，請更換資料夾。", "フォルダが重複または循環しています。別のフォルダを選んでください。"),
        STOPPED("Check stopped.", "已停止核对", "已停止核對", "照合を停止しました。"),
        SAVE_FAILED("Language changed for this session only.", "语言设置未保存，仅本次有效。",
                "語言設定未儲存，僅本次有效。", "言語設定を保存できません。今回のみ適用します。");

        private final String[] translations;
        Key(String en, String cn, String tw, String ja) {
            translations = new String[]{en, cn, tw, ja};
        }
    }

    public String text(Key key) {
        return key.translations[(this == AUTO ? EN : this).ordinal() - 1];
    }

    public String label(Language resolved) { return this == AUTO ? resolved.text(Key.SYSTEM) : name; }
    public String folder(int slot) { return text(slot == 0 ? Key.PICKS : Key.ARCHIVE); }
    public String filter(int index) { return text(index == 0 ? Key.ALL : index == 1 ? Key.MISSING : Key.MULTIPLE); }
    public String empty(int index) { return text(index == 0 ? Key.EMPTY : index == 1 ? Key.NONE_MISSING : Key.NONE_MULTIPLE); }

    public String summary(Audit.Report r) {
        return text(Key.TOTAL) + " " + r.rows.size() + "   " + text(Key.MATCHED) + " " + r.unique
                + "   " + filter(1) + " " + r.missing + "   " + filter(2) + " " + r.ambiguous;
    }

    public String row(Audit.Row row) {
        if (row.kind() == 0) return text(Key.MATCHED) + "    " + row.pick + "\n" + text(Key.ORIGINAL) + "    " + row.paths.get(0);
        if (row.kind() == 1) return filter(1) + "    " + row.pick;
        StringBuilder s = new StringBuilder(filter(2)).append("    ").append(row.pick);
        for (int i = 0; i < row.paths.size(); i++)
            s.append("\n  •  ").append(row.paths.get(i)).append("  [").append(row.hints.get(i)).append(']');
        return s.toString();
    }

    public static final class Failure extends IOException {
        private final Key reason;
        public Failure(Key reason) {
            super(EN.text(reason));
            this.reason = reason;
        }
    }

    public static Key error(Throwable cause) {
        return cause instanceof Failure ? ((Failure) cause).reason : Key.FAILED;
    }
}
