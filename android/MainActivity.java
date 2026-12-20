package cn.mccv.rawpick;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MainActivity extends Activity {
    private static final int INK = 0xff172e3a, MUTED = 0xff506473, TEAL = 0xff006c60,
            LIGHT = 0xfff1f6f6, WHITE = Color.WHITE;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Uri[] roots = new Uri[2];
    private final Button[] choose = new Button[2], filters = new Button[3];
    private final TextView[] paths = new TextView[2];
    private Button start;
    private TextView status, summary, empty;
    private ListView list;
    private final Rows adapter = new Rows();
    private Audit.Report report;
    private boolean busy;

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    private LinearLayout box(boolean vertical) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    private TextView label(String s, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(size);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }

    private GradientDrawable surface(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(10));
        return drawable;
    }

    private Button button(String title, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(title);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(TEAL);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(dp(48));
        b.setMinimumHeight(dp(48));
        b.setPadding(dp(6), dp(6), dp(6), dp(6));
        b.setBackground(surface(WHITE));
        b.setStateListAnimator(null);
        b.setOnClickListener(click);
        return b;
    }

    private void add(LinearLayout parent, View view, int gap) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(MATCH, WRAP);
        p.topMargin = dp(gap);
        parent.addView(view, p);
    }

    private LinearLayout folder(int i, String name) {
        LinearLayout row = box(false), detail = box(true);
        row.setBackground(surface(WHITE));
        row.setPadding(dp(12), dp(6), dp(4), dp(6));
        detail.addView(label(name, 15, INK, true));
        paths[i] = label("尚未选择", 13, MUTED, false);
        HorizontalScrollView strip = new HorizontalScrollView(this);
        strip.addView(paths[i], WRAP, WRAP);
        detail.addView(strip, MATCH, WRAP);
        row.addView(detail, new LinearLayout.LayoutParams(0, WRAP, 1));
        choose[i] = button("选择", v -> open(i));
        choose[i].setContentDescription("选择" + name);
        row.addView(choose[i], dp(76), WRAP);
        return row;
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(LIGHT);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        list = new ListView(this);
        list.setBackgroundColor(LIGHT);
        // Keep the scrollable header and last row clear of Android 15 system bars.
        list.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        list.setDivider(null);
        list.setDividerHeight(dp(4));
        LinearLayout header = box(true);
        header.setPadding(dp(14), dp(12), dp(14), dp(4));
        add(header, label("原片核对", 25, INK, true), 0);
        add(header, label("仅核对文件名  /  本地只读", 13, MUTED, false), 2);
        add(header, folder(0, "选片 · JPEG"), 14);
        add(header, folder(1, "原片 · RAW"), 8);
        start = button("开始核对", v -> scan());
        start.setTextColor(WHITE);
        start.setBackground(surface(TEAL));
        add(header, start, 12);
        status = label("", 14, MUTED, false);
        add(header, status, 10);
        summary = label("", 15, INK, true);
        add(header, summary, 16);
        LinearLayout bar = box(false);
        for (int i = 0; i < filters.length; i++) {
            final int index = i;
            filters[i] = button(Audit.FILTERS[i], v -> filter(index));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, WRAP, 1);
            if (i != 0) p.leftMargin = dp(6);
            bar.addView(filters[i], p);
        }
        add(header, bar, 10);
        empty = label("", 14, MUTED, false);
        empty.setGravity(Gravity.CENTER);
        add(header, empty, 20);
        list.addHeaderView(header, null, false);
        list.setAdapter(adapter);
        setContentView(list);
        if (saved != null) {
            for (int i = 0; i < 2; i++) {
                String value = saved.getString("root" + i);
                if (value != null) setRoot(i, Uri.parse(value));
            }
        }
        refresh(null, ready() ? "已选择两个文件夹，可以开始核对。" : Audit.READY, false);
    }

    private void open(int i) {
        if (busy) return;
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(pick, i);
        } catch (RuntimeException e) {
            refresh(null, "无法打开系统文件选择器，请检查系统设置。", false);
        }
    }

    private void setRoot(int i, Uri uri) {
        String id = DocumentsContract.getTreeDocumentId(uri);
        if (id == null || id.isEmpty()) throw new IllegalArgumentException();
        roots[i] = uri;
        paths[i].setText(id);
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (result != RESULT_OK || code < 0 || code > 1 || busy) return;
        try {
            setRoot(code, data.getData());
            refresh(null, ready() ? "已选择两个文件夹，可以开始核对。" : Audit.READY, false);
        } catch (RuntimeException e) {
            roots[code] = null;
            paths[code].setText("尚未选择");
            refresh(null, Audit.FAILED, false);
        }
    }

    private boolean ready() { return roots[0] != null && roots[1] != null; }

    private void scan() {
        if (busy || !ready()) return;
        final Uri picks = roots[0], archive = roots[1];
        refresh(null, Audit.BUSY, true);
        worker.execute(() -> {
            try {
                Audit.Report r = Audit.check(new Documents(getContentResolver(), picks).scan(),
                                             new Documents(getContentResolver(), archive).scan());
                finishScan(r, r.status());
            } catch (IOException e) {
                finishScan(null, e.getMessage());
            } catch (RuntimeException e) {
                finishScan(null, Audit.FAILED);
            }
        });
    }

    private void finishScan(Audit.Report r, String message) {
        runOnUiThread(() -> {
            if (!isDestroyed() && !isFinishing()) refresh(r, message, false);
        });
    }

    private void refresh(Audit.Report r, String message, boolean scanning) {
        busy = scanning;
        report = r;
        status.setText(message);
        summary.setText(r == null ? "核对结果" : r.summary());
        for (Button b : choose) b.setEnabled(!busy);
        start.setEnabled(!busy && ready());
        start.setAlpha(start.isEnabled() ? 1f : .55f);
        start.setText(busy ? "正在核对…" : "开始核对");
        filter(0);
    }

    private void filter(int which) {
        for (int i = 0; i < filters.length; i++) {
            filters[i].setEnabled(report != null);
            filters[i].setSelected(i == which);
            filters[i].setBackground(surface(i == which ? 0xffcdece6 : WHITE));
        }
        adapter.rows = report == null ? Collections.emptyList() : report.filtered(which);
        empty.setText(report == null ? "核对后将在这里显示结果" : "没有" + Audit.FILTERS[which] + "项");
        empty.setVisibility(adapter.rows.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.notifyDataSetChanged();
        list.setSelection(0);
    }

    private final class Rows extends BaseAdapter {
        List<Audit.Row> rows = Collections.emptyList();
        public int getCount() { return rows.size(); }
        public Audit.Row getItem(int i) { return rows.get(i); }
        public long getItemId(int i) { return i; }
        public boolean isEnabled(int i) { return false; }
        public boolean areAllItemsEnabled() { return false; }
        public View getView(int i, View recycled, ViewGroup parent) {
            TextView cell = recycled == null ? label("", 15, INK, false) : (TextView) recycled;
            cell.setBackgroundColor(WHITE);
            cell.setPadding(dp(18), dp(12), dp(18), dp(12));
            Audit.Row row = getItem(i);
            cell.setTextColor(row.kind() == 1 ? 0xffac3535 : row.kind() == 2 ? 0xff905006 : TEAL);
            cell.setText(row.toString());
            return cell;
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        for (int i = 0; i < 2; i++) if (roots[i] != null) state.putString("root" + i, roots[i].toString());
    }

    @Override protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}
