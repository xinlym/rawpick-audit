package cn.mccv.rawpick;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.StyleSpan;
import static cn.mccv.rawpick.Studio.*;
import android.graphics.Typeface;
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
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Uri[] roots = new Uri[2];
    private final Button[] choose = new Button[2], filters = new Button[3];
    private final TextView[] paths = new TextView[2], folders = new TextView[2];
    private Button start;
    private TextView title, status, summary, empty;
    private final TextView[] metrics = new TextView[4], counts = new TextView[4];
    private final TextView[] full = new TextView[2];
    private LinearLayout placeholder;
    private Meter meter;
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

    private Button button(int fill, int edge, View.OnClickListener click) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setTextSize(fill == TEAL ? 16 : 14);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(fill == TEAL ? WHITE : TEAL);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setStateListAnimator(null);
        b.setBackground(control(fill, dp(8), edge));
        b.setPadding(dp(4), dp(6), dp(4), dp(6));
        b.setMinHeight(dp(fill == TEAL ? 50 : 44));
        b.setMinimumHeight(dp(fill == TEAL ? 50 : 44));
        b.setOnClickListener(click);
        return b;
    }

    private LinearLayout.LayoutParams flex() { return new LinearLayout.LayoutParams(0, WRAP, 1); }

    private void add(LinearLayout parent, View view, int gap) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(MATCH, WRAP);
        p.topMargin = dp(gap);
        parent.addView(view, p);
    }

    private LinearLayout folder(int i) {
        LinearLayout section = box(true), row = box(false), detail = box(true);
        section.setPadding(dp(12), dp(10), dp(10), dp(10));
        row.addView(new Symbol(this, i == 0 ? Mark.PHOTO : Mark.ARCHIVE), dp(22), dp(22));
        detail.setMinimumHeight(dp(46));
        folders[i] = label("", 12, MUTED, false);
        paths[i] = label("", 15, INK, true);
        paths[i].setSingleLine(true);
        paths[i].setEllipsize(TextUtils.TruncateAt.START);
        add(detail, folders[i], 0);
        add(detail, paths[i], 2);
        row.addView(detail, flex());
        choose[i] = button(WHITE, LINE, v -> open(i));
        row.addView(choose[i], dp(78), WRAP);
        add(section, row, 0);
        full[i] = label("", 13, MUTED, false);
        full[i].setTextIsSelectable(true);
        full[i].setVisibility(View.GONE);
        add(section, full[i], 6);
        detail.setBackground(control(WHITE, dp(6), 0));
        detail.setPadding(dp(10), 0, dp(6), 0);
        detail.setFocusable(true);
        detail.setOnClickListener(v -> {
            if (roots[i] == null) {
                open(i);
            } else {
                full[i].setVisibility(full[i].getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
            }
        });
        return section;
    }

    private LinearLayout heading() {
        LinearLayout bar = box(false);
        bar.addView(new Symbol(this, Mark.BRAND), dp(34), dp(34));
        title = label("", 22, INK, true);
        title.setPadding(dp(10), 0, dp(4), 0);
        bar.addView(title, flex());
        picker = new Spinner(this, Spinner.MODE_DROPDOWN);
        picker.setBackground(control(WHITE, dp(9), LINE));
        picker.setPadding(0, 0, 0, 0);
        picker.setPaddingRelative(0, 0, 0, 0);
        picker.setMinimumHeight(dp(44));
        picker.setDropDownWidth(dp(184));
        picker.setAdapter(new ArrayAdapter<Language>(this, android.R.layout.simple_spinner_item, Language.values()) {
            @Override public View getView(int i, View recycled, ViewGroup parent) {
                LinearLayout item = box(false);
                item.setLayoutParams(new AbsListView.LayoutParams(MATCH, WRAP));
                item.setMinimumHeight(dp(44));
                item.setPadding(dp(10), 0, dp(8), 0);
                TextView text = label(getItem(i).compact(language), 14, INK, true);
                text.setMaxLines(1);
                text.setAutoSizeTextTypeUniformWithConfiguration(9, 14, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
                item.addView(text, flex());
                item.addView(new Symbol(MainActivity.this, Mark.DOWN), dp(16), dp(16));
                return item;
            }
            @Override public View getDropDownView(int i, View recycled, ViewGroup parent) {
                TextView option = label(getItem(i).label(language), 15, INK, false);
                option.setMinHeight(dp(48));
                option.setGravity(Gravity.CENTER_VERTICAL);
                option.setPadding(dp(12), dp(6), dp(12), dp(6));
                if (choice == getItem(i)) option.setBackgroundColor(MINT);
                return option;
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
        bar.addView(picker, dp(114), WRAP);
        return bar;
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        settings = getSharedPreferences("rawpick", MODE_PRIVATE);
        choice = Language.load(settings.getString("language", null));
        language = choice.resolve(getResources().getConfiguration().getLocales().get(0));
        getWindow().setStatusBarColor(PAPER);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        list = new ListView(this);
        list.setBackgroundColor(PAPER);
        list.setItemsCanFocus(true);
        list.setSelector(android.R.color.transparent);
        // Keep the scrollable header and last row clear of Android 15 system bars.
        list.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        list.setDivider(null);
        list.setDividerHeight(0);
        LinearLayout header = box(true);
        header.setPadding(dp(14), dp(10), dp(14), dp(10));
        add(header, heading(), 0);
        LinearLayout sources = box(true);
        sources.setBackground(surface(WHITE, dp(12), LINE));
        add(sources, folder(0), 0);
        View divider = new View(this);
        divider.setBackgroundColor(LINE);
        LinearLayout.LayoutParams rule = new LinearLayout.LayoutParams(MATCH, 1);
        rule.leftMargin = dp(44);
        rule.rightMargin = dp(12);
        sources.addView(divider, rule);
        add(sources, folder(1), 0);
        add(header, sources, 14);
        start = button(TEAL, 0, v -> scan());
        add(header, start, 12);
        status = label("", 13, MUTED, false);
        add(header, status, 7);
        summary = label("", 18, INK, true);
        add(header, summary, 18);
        LinearLayout statistics = box(true), columns = box(false);
        statistics.setBackground(surface(WHITE, dp(12), LINE));
        statistics.setPadding(dp(8), dp(12), dp(8), dp(12));
        for (int i = 0; i < 4; i++) {
            LinearLayout column = box(true);
            metrics[i] = label("", 12, MUTED, false);
            counts[i] = label("", 22, i == 0 ? INK : STATUS[i - 1], true);
            metrics[i].setGravity(Gravity.CENTER);
            counts[i].setGravity(Gravity.CENTER);
            counts[i].setMaxLines(1);
            counts[i].setAutoSizeTextTypeUniformWithConfiguration(10, 22, 1, android.util.TypedValue.COMPLEX_UNIT_SP);
            add(column, metrics[i], 0);
            add(column, counts[i], 1);
            columns.addView(column, flex());
        }
        add(statistics, columns, 0);
        meter = new Meter(this);
        meter.setBackground(surface(TRACK, dp(3), 0));
        meter.setClipToOutline(true);
        LinearLayout.LayoutParams track = new LinearLayout.LayoutParams(MATCH, dp(5));
        track.setMargins(dp(6), dp(9), dp(6), 0);
        statistics.addView(meter, track);
        add(header, statistics, 8);
        LinearLayout bar = box(false);
        bar.setPadding(dp(3), dp(3), dp(3), dp(3));
        bar.setBackground(surface(0xffe6e7e1, dp(10), LINE));
        for (int i = 0; i < filters.length; i++) {
            final int index = i;
            filters[i] = button(Color.TRANSPARENT, 0, v -> filter(index));
            bar.addView(filters[i], flex());
        }
        add(header, bar, 10);
        placeholder = box(true);
        placeholder.setGravity(Gravity.CENTER);
        placeholder.setPadding(0, dp(24), 0, dp(24));
        placeholder.setBackground(surface(WHITE, dp(12), LINE));
        placeholder.addView(new Symbol(this, Mark.EMPTY), dp(44), dp(44));
        empty = label("", 15, MUTED, true);
        empty.setGravity(Gravity.CENTER);
        add(placeholder, empty, 10);
        add(header, placeholder, 10);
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
        picker.setContentDescription(language.text(Key.LANGUAGE) + ": " + choice.label(language));
        ((BaseAdapter) picker.getAdapter()).notifyDataSetChanged();
        for (int i = 0; i < choose.length; i++) {
            folders[i].setText(language.folder(i));
            choose[i].setText(language.text(Key.CHOOSE));
            choose[i].setContentDescription(language.text(Key.CHOOSE) + " · " + language.folder(i));
            if (roots[i] == null) paths[i].setText(language.text(Key.UNSET));
            paths[i].setTextColor(roots[i] == null ? MUTED : INK);
        }
        for (int i = 0; i < filters.length; i++) filters[i].setText(language.filter(i));
        updateStatus();
        empty.setText(busy ? language.text(Key.BUSY) : language.empty(currentFilter));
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
        int cut = Math.max(id.lastIndexOf('/'), id.indexOf(':'));
        paths[i].setText(cut + 1 < id.length() ? id.substring(cut + 1) : id);
        paths[i].setTextColor(INK);
        paths[i].setTooltipText(id);
        full[i].setText(id);
        full[i].setVisibility(View.GONE);
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (result != RESULT_OK || code < 0 || code > 1 || busy) return;
        try {
            setRoot(code, data.getData());
            refresh(null, ready() ? Key.SELECTED : Key.READY);
        } catch (RuntimeException e) {
            roots[code] = null;
            full[code].setVisibility(View.GONE);
            paths[code].setTooltipText(null);
            paths[code].setTextColor(MUTED);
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
        summary.setText(language.text(Key.RESULTS));
        for (int i = 0; i < counts.length; i++) {
            metrics[i].setText(language.metric(i));
            counts[i].setText(String.valueOf(report == null ? 0 : report.count(i)));
        }
        meter.report = report;
        meter.invalidate();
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
        list.setSelection(0);
    }

    private void filter(int which) {
        currentFilter = which;
        for (int i = 0; i < filters.length; i++) {
            filters[i].setEnabled(report != null);
            filters[i].setSelected(i == which);
            filters[i].setTextColor(i == which ? TEAL : MUTED);
        }
        adapter.rows = report == null ? Collections.emptyList() : report.filtered(which);
        empty.setText(busy ? language.text(Key.BUSY) : language.empty(which));
        placeholder.setVisibility(adapter.rows.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.notifyDataSetChanged();
    }

    private final class Rows extends BaseAdapter {
        List<Audit.Row> rows = Collections.emptyList();
        public int getCount() { return rows.size(); }
        public Audit.Row getItem(int i) { return rows.get(i); }
        public long getItemId(int i) { return i; }
        public boolean isEnabled(int i) { return false; }
        public boolean areAllItemsEnabled() { return false; }
        public View getView(int i, View recycled, ViewGroup parent) {
            ResultCell cell = recycled == null ? new ResultCell() : (ResultCell) recycled;
            cell.bind(getItem(i));
            return cell;
        }
    }

    private final class ResultCell extends LinearLayout {
        private final TextView file = label("", 16, INK, true);
        private final TextView badge = label("", 12, TEAL, true);
        private final TextView folder = label("", 12, MUTED, false);
        private final LinearLayout details = box(true);

        ResultCell() {
            super(MainActivity.this);
            setOrientation(VERTICAL);
            setPadding(dp(14), 0, dp(14), dp(7));
            LinearLayout card = box(true), top = box(false);
            card.setPadding(dp(13), dp(12), dp(13), dp(12));
            card.setBackground(surface(WHITE, dp(11), LINE));
            file.setPadding(0, 0, dp(8), 0);
            top.addView(file, flex());
            badge.setPadding(dp(8), dp(4), dp(8), dp(4));
            badge.setMaxWidth(dp(112));
            top.addView(badge, WRAP, WRAP);
            add(card, top, 0);
            add(card, folder, 2);
            add(card, details, 0);
            add(this, card, 0);
        }

        void bind(Audit.Row row) {
            file.setText(row.filename());
            folder.setText(row.parent());
            folder.setVisibility(row.parent().isEmpty() ? GONE : VISIBLE);
            badge.setText(language.badge(row));
            badge.setTextColor(STATUS[row.kind()]);
            badge.setBackground(surface(TINT[row.kind()], dp(6), 0));
            while (details.getChildCount() > row.paths.size()) details.removeViewAt(details.getChildCount() - 1);
            for (int i = 0; i < row.paths.size(); i++) {
                if (i == details.getChildCount()) add(details, label("", 14, MUTED, false), 5);
                SpannableString line = new SpannableString(row.candidate(i));
                if (row.emphasis(i) < line.length()) line.setSpan(new StyleSpan(Typeface.BOLD),
                        row.emphasis(i), line.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ((TextView) details.getChildAt(i)).setText(line);
            }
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
