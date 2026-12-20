package cn.mccv.rawpick;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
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
import cn.mccv.rawpick.Language.Key;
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
    private final TextView[] paths = new TextView[2], folders = new TextView[2];
    private Button start;
    private TextView title, tag, languageLabel, status, summary, empty;
    private Spinner picker;
    private SharedPreferences settings;
    private Language choice, language;
    private Key message;
    private int currentFilter;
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

    private Button button(View.OnClickListener click) {
        Button b = new Button(this);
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

    private LinearLayout folder(int i) {
        LinearLayout row = box(false), detail = box(true);
        row.setBackground(surface(WHITE));
        row.setPadding(dp(12), dp(6), dp(4), dp(6));
        folders[i] = label("", 15, INK, true);
        detail.addView(folders[i]);
        paths[i] = label("", 13, MUTED, false);
        HorizontalScrollView strip = new HorizontalScrollView(this);
        strip.addView(paths[i], WRAP, WRAP);
        detail.addView(strip, MATCH, WRAP);
        row.addView(detail, new LinearLayout.LayoutParams(0, WRAP, 1));
        choose[i] = button(v -> open(i));
        row.addView(choose[i], dp(88), WRAP);
        return row;
    }

    private LinearLayout languageBar() {
        LinearLayout bar = box(false);
        bar.setBackground(surface(WHITE));
        bar.setPadding(dp(12), 0, dp(4), 0);
        languageLabel = label("", 14, INK, true);
        bar.addView(languageLabel, new LinearLayout.LayoutParams(0, WRAP, 1));
        picker = new Spinner(this, Spinner.MODE_DROPDOWN);
        picker.setMinimumHeight(dp(48));
        picker.setAdapter(new ArrayAdapter<Language>(this, android.R.layout.simple_spinner_item, Language.values()) {
            @Override public View getView(int i, View recycled, ViewGroup parent) {
                TextView item = recycled == null ? label("", 15, TEAL, false) : (TextView) recycled;
                item.setMinHeight(dp(48));
                item.setGravity(Gravity.CENTER_VERTICAL);
                item.setPadding(dp(6), 0, dp(6), 0);
                item.setText(getItem(i).label(language));
                return item;
            }
            @Override public View getDropDownView(int i, View recycled, ViewGroup parent) {
                return getView(i, recycled, parent);
            }
        });
        picker.setSelection(choice.ordinal());
        picker.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(AdapterView<?> parent) { }
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Language selected = (Language) parent.getItemAtPosition(position);
                if (choice == selected) return;
                choice = selected;
                settings.edit().putString("language", choice.code).apply();
                translate();
            }
        });
        bar.addView(picker, new LinearLayout.LayoutParams(0, WRAP, 2));
        return bar;
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        settings = getSharedPreferences("rawpick", MODE_PRIVATE);
        choice = Language.load(settings.getString("language", null));
        language = choice.resolve(getResources().getConfiguration().getLocales().get(0));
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
        title = label("", 25, INK, true);
        tag = label("", 13, MUTED, false);
        add(header, title, 0);
        add(header, tag, 2);
        add(header, languageBar(), 10);
        add(header, folder(0), 10);
        add(header, folder(1), 8);
        start = button(v -> scan());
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
            filters[i] = button(v -> filter(index));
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
        refresh(null, ready() ? Key.SELECTED : Key.READY);
        translate();
    }

    @Override public void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        translate();
    }

    private void translate() {
        language = choice.resolve(getResources().getConfiguration().getLocales().get(0));
        title.setText(language.text(Key.TITLE));
        setTitle(title.getText());
        tag.setText(language.text(Key.TAG));
        languageLabel.setText(language.text(Key.LANGUAGE));
        picker.setContentDescription(languageLabel.getText());
        ((BaseAdapter) picker.getAdapter()).notifyDataSetChanged();
        for (int i = 0; i < choose.length; i++) {
            folders[i].setText(language.folder(i));
            choose[i].setText(language.text(Key.CHOOSE));
            choose[i].setContentDescription(language.text(Key.CHOOSE) + " · " + language.folder(i));
            if (roots[i] == null) paths[i].setText(language.text(Key.UNSET));
        }
        for (int i = 0; i < filters.length; i++) filters[i].setText(language.filter(i));
        updateStatus();
        empty.setText(language.empty(currentFilter));
        adapter.notifyDataSetChanged();
    }

    private void open(int i) {
        if (busy) return;
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(pick, i);
        } catch (RuntimeException e) {
            refresh(null, Key.PICKER);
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
            refresh(null, ready() ? Key.SELECTED : Key.READY);
        } catch (RuntimeException e) {
            roots[code] = null;
            paths[code].setText(language.text(Key.UNSET));
            refresh(null, Key.FAILED);
        }
    }

    private boolean ready() { return roots[0] != null && roots[1] != null; }

    private void scan() {
        if (busy || !ready()) return;
        final Uri picks = roots[0], archive = roots[1];
        refresh(null, Key.BUSY);
        worker.execute(() -> {
            try {
                Audit.Report r = Audit.check(new Documents(getContentResolver(), picks).scan(),
                                             new Documents(getContentResolver(), archive).scan());
                finishScan(r, r.status());
            } catch (IOException | RuntimeException e) {
                finishScan(null, Language.error(e));
            }
        });
    }

    private void finishScan(Audit.Report r, Key state) {
        runOnUiThread(() -> {
            if (!isDestroyed() && !isFinishing()) refresh(r, state);
        });
    }

    private void updateStatus() {
        status.setText(language.text(message));
        summary.setText(report == null ? language.text(Key.RESULTS) : language.summary(report));
        start.setText(language.text(busy ? Key.BUSY : Key.START));
    }

    private void refresh(Audit.Report r, Key state) {
        busy = state == Key.BUSY;
        report = r;
        message = state;
        updateStatus();
        for (Button b : choose) b.setEnabled(!busy);
        start.setEnabled(!busy && ready());
        start.setAlpha(start.isEnabled() ? 1f : .55f);
        filter(0);
    }

    private void filter(int which) {
        currentFilter = which;
        for (int i = 0; i < filters.length; i++) {
            filters[i].setEnabled(report != null);
            filters[i].setSelected(i == which);
            filters[i].setBackground(surface(i == which ? 0xffcdece6 : WHITE));
        }
        adapter.rows = report == null ? Collections.emptyList() : report.filtered(which);
        empty.setText(language.empty(which));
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
            cell.setText(language.row(row));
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
