package com.yosep.fmm27legendeditor;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final int REQ_OPEN_FMS = 1001;
    private static final int REQ_SAVE_FMS = 1002;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private byte[] saveBytes;
    private FmsPatcher.SaveInfo saveInfo;
    private List<LegendCatalog.Legend> legends;
    private String currentFilter = "ALL";
    private String currentSearch = "";
    private int selectedBirthYear = 2007; // 18-19 thn in FM 27 (2026)

    private TextView tvStatus;
    private TextView tvSelectedCount;
    private Button btnOpen;
    private Button btnExport;
    private LinearLayout listContainer;
    private Button btnAge18, btnAge19, btnAge20;
    private Button[] filterButtons;

    // Color Palette — Dark Pitch Emerald & Gold
    private static final int BG_DARK = 0xFF0D1419;
    private static final int BG_CARD = 0xFF152028;
    private static final int BG_CARD_ALT = 0xFF1A2933;
    private static final int ACCENT_GREEN = 0xFF10B981;
    private static final int ACCENT_GOLD = 0xFFF59E0B;
    private static final int TEXT_MAIN = 0xFFF1F5F9;
    private static final int TEXT_MUTED = 0xFF94A3B8;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        legends = LegendCatalog.createDefaultLegends();
        buildUi();
        renderLegendList();
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    private GradientDrawable roundedBg(int color, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(dp(radiusDp));
        return gd;
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG_DARK);
        root.setPadding(dp(14), dp(14), dp(14), dp(14));

        // === HEADER ===
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setBackground(roundedBg(BG_CARD, 14));
        header.setPadding(dp(16), dp(14), dp(16), dp(14));

        TextView title = new TextView(this);
        title.setText("FMM27 LEGEND EDITOR");
        title.setTextColor(ACCENT_GOLD);
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Era Keemasan 2006–2021 • Prime • Umur Muda • Free Agent");
        sub.setTextColor(TEXT_MUTED);
        sub.setTextSize(12);
        header.addView(sub);

        tvStatus = new TextView(this);
        tvStatus.setText("Belum ada file save (.fms) dibuka. Tekan tombol di bawah untuk memilih file save dari HP.");
        tvStatus.setTextColor(TEXT_MAIN);
        tvStatus.setTextSize(13);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.topMargin = dp(10);
        tvStatus.setLayoutParams(stLp);
        header.addView(tvStatus);

        // Action Buttons Row (Open + Add Custom)
        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams arLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        arLp.topMargin = dp(12);
        actionRow.setLayoutParams(arLp);

        btnOpen = makeButton("1. Buka Save (.fms)", ACCENT_GREEN, Color.BLACK);
        btnOpen.setOnClickListener(v -> openFmsPicker());
        LinearLayout.LayoutParams boLp = new LinearLayout.LayoutParams(0, dp(44), 1.4f);
        boLp.rightMargin = dp(8);
        actionRow.addView(btnOpen, boLp);

        Button btnAddCustom = makeButton("+ Legend Custom", BG_CARD_ALT, ACCENT_GOLD);
        btnAddCustom.setOnClickListener(v -> showAddCustomDialog());
        LinearLayout.LayoutParams bcLp = new LinearLayout.LayoutParams(0, dp(44), 1.0f);
        actionRow.addView(btnAddCustom, bcLp);

        header.addView(actionRow);
        root.addView(header);

        // === AGE SELECTOR & SEARCH ===
        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.topMargin = dp(10);
        controls.setLayoutParams(cLp);

        // Age row
        LinearLayout ageRow = new LinearLayout(this);
        ageRow.setOrientation(LinearLayout.HORIZONTAL);
        ageRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView ageLbl = new TextView(this);
        ageLbl.setText("Umur Legend:");
        ageLbl.setTextColor(TEXT_MUTED);
        ageLbl.setTextSize(12);
        ageRow.addView(ageLbl);

        btnAge18 = makeSmallPill("18–19 thn", true);
        btnAge19 = makeSmallPill("19–20 thn", false);
        btnAge20 = makeSmallPill("20–21 thn", false);
        btnAge18.setOnClickListener(v -> setAgePreset(2007));
        btnAge19.setOnClickListener(v -> setAgePreset(2006));
        btnAge20.setOnClickListener(v -> setAgePreset(2005));
        ageRow.addView(btnAge18);
        ageRow.addView(btnAge19);
        ageRow.addView(btnAge20);
        controls.addView(ageRow);

        // Filter & Select All Row
        LinearLayout filterRow = new LinearLayout(this);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams frLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        frLp.topMargin = dp(8);
        filterRow.setLayoutParams(frLp);

        String[] filters = { "ALL", "FW", "MF", "DF", "GK" };
        filterButtons = new Button[filters.length];
        for (int i = 0; i < filters.length; i++) {
            final String f = filters[i];
            Button fb = makeSmallPill(f, i == 0);
            fb.setOnClickListener(v -> {
                currentFilter = f;
                updateFilterButtons();
                renderLegendList();
            });
            filterButtons[i] = fb;
            filterRow.addView(fb);
        }
        controls.addView(filterRow);

        // Search + Select All / Clear Row
        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srLp.topMargin = dp(8);
        searchRow.setLayoutParams(srLp);

        EditText etSearch = new EditText(this);
        etSearch.setHint("Cari legend (Neymar, Ronaldinho, Pirlo...)");
        etSearch.setHintTextColor(TEXT_MUTED);
        etSearch.setTextColor(TEXT_MAIN);
        etSearch.setTextSize(13);
        etSearch.setSingleLine(true);
        etSearch.setBackground(roundedBg(BG_CARD, 10));
        etSearch.setPadding(dp(12), dp(8), dp(12), dp(8));
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearch = s.toString().trim().toLowerCase(Locale.ROOT);
                renderLegendList();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        LinearLayout.LayoutParams esLp = new LinearLayout.LayoutParams(0, dp(40), 1f);
        esLp.rightMargin = dp(6);
        searchRow.addView(etSearch, esLp);

        Button btnAll = makeSmallPill("Semua", false);
        btnAll.setOnClickListener(v -> {
            for (LegendCatalog.Legend l : legends) l.selected = true;
            renderLegendList();
        });
        Button btnNone = makeSmallPill("Kosongkan", false);
        btnNone.setOnClickListener(v -> {
            for (LegendCatalog.Legend l : legends) l.selected = false;
            renderLegendList();
        });
        searchRow.addView(btnAll);
        searchRow.addView(btnNone);
        controls.addView(searchRow);

        tvSelectedCount = new TextView(this);
        tvSelectedCount.setTextColor(ACCENT_GREEN);
        tvSelectedCount.setTextSize(12);
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scLp.topMargin = dp(6);
        tvSelectedCount.setLayoutParams(scLp);
        controls.addView(tvSelectedCount);

        root.addView(controls);

        // === SCROLLABLE LEGEND LIST ===
        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        svLp.topMargin = dp(6);
        svLp.bottomMargin = dp(10);
        scroll.setLayoutParams(svLp);

        listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listContainer);
        root.addView(scroll);

        // === EXPORT BUTTON ===
        btnExport = makeButton("2. Suntikkan & Export Save (.fms)", ACCENT_GOLD, Color.BLACK);
        btnExport.setEnabled(false);
        btnExport.setAlpha(0.45f);
        btnExport.setOnClickListener(v -> startExportFms());
        root.addView(btnExport, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

        setContentView(root);
    }

    private Button makeButton(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(fg);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextSize(14);
        b.setBackground(roundedBg(bg, 10));
        return b;
    }

    private Button makeSmallPill(String text, boolean active) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(11);
        b.setPadding(dp(10), dp(4), dp(10), dp(4));
        b.setMinimumHeight(0);
        b.setMinHeight(dp(30));
        b.setMinimumWidth(0);
        b.setMinWidth(dp(44));
        stylePill(b, active);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(30));
        lp.leftMargin = dp(6);
        b.setLayoutParams(lp);
        return b;
    }

    private void stylePill(Button b, boolean active) {
        b.setBackground(roundedBg(active ? ACCENT_GREEN : BG_CARD_ALT, 16));
        b.setTextColor(active ? Color.BLACK : TEXT_MAIN);
    }

    private void setAgePreset(int birthYear) {
        selectedBirthYear = birthYear;
        stylePill(btnAge18, birthYear == 2007);
        stylePill(btnAge19, birthYear == 2006);
        stylePill(btnAge20, birthYear == 2005);
    }

    private void updateFilterButtons() {
        String[] filters = { "ALL", "FW", "MF", "DF", "GK" };
        for (int i = 0; i < filters.length; i++) {
            stylePill(filterButtons[i], filters[i].equals(currentFilter));
        }
    }

    private void renderLegendList() {
        listContainer.removeAllViews();
        int selCount = 0;
        for (LegendCatalog.Legend l : legends) {
            if (l.selected) selCount++;
        }
        tvSelectedCount.setText("Terpilih: " + selCount + " / " + legends.size() + " Legend (Semua Free Agent • Prime)");

        for (final LegendCatalog.Legend leg : legends) {
            if (!"ALL".equals(currentFilter) && !currentFilter.equals(leg.roleTag)) continue;
            if (!currentSearch.isEmpty()) {
                String hay = (leg.displayName + " " + leg.posLabel + " " + leg.nationName).toLowerCase(Locale.ROOT);
                if (!hay.contains(currentSearch)) continue;
            }

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(roundedBg(BG_CARD, 10));
            row.setPadding(dp(10), dp(8), dp(12), dp(8));
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rLp.bottomMargin = dp(6);
            row.setLayoutParams(rLp);

            final CheckBox cb = new CheckBox(this);
            cb.setChecked(leg.selected);
            cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                leg.selected = isChecked;
                int c = 0;
                for (LegendCatalog.Legend x : legends) if (x.selected) c++;
                tvSelectedCount.setText("Terpilih: " + c + " / " + legends.size() + " Legend (Semua Free Agent • Prime)");
            });
            row.addView(cb);

            LinearLayout infoCol = new LinearLayout(this);
            infoCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            icLp.leftMargin = dp(6);
            infoCol.setLayoutParams(icLp);

            TextView tvName = new TextView(this);
            tvName.setText(leg.displayName);
            tvName.setTextColor(TEXT_MAIN);
            tvName.setTextSize(14);
            tvName.setTypeface(Typeface.DEFAULT_BOLD);
            infoCol.addView(tvName);

            TextView tvMeta = new TextView(this);
            tvMeta.setText(leg.posLabel + " • " + leg.nationName + " • " + leg.height + "cm");
            tvMeta.setTextColor(TEXT_MUTED);
            tvMeta.setTextSize(11);
            infoCol.addView(tvMeta);
            row.addView(infoCol);

            TextView tvRating = new TextView(this);
            tvRating.setText("CA " + leg.ca + "\nPA " + leg.pa);
            tvRating.setTextColor(ACCENT_GOLD);
            tvRating.setTextSize(11);
            tvRating.setTypeface(Typeface.DEFAULT_BOLD);
            tvRating.setGravity(Gravity.END);
            row.addView(tvRating);

            row.setOnClickListener(v -> cb.setChecked(!cb.isChecked()));
            listContainer.addView(row);
        }
    }

    private void showAddCustomDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18), dp(12), dp(18), dp(4));

        final EditText etName = new EditText(this);
        etName.setHint("Nama Pemain (misal: Adriano / Zinedine Zidane)");
        form.addView(etName);

        final Spinner spPos = new Spinner(this);
        String[] posChoices = { "ST (Striker)", "AML/AMR (Winger)", "AMC (Playmaker)", "MC (Midfielder)", "DM (Defensive Mid)", "DC (Center Back)", "DL/DR (Fullback)", "GK (Goalkeeper)" };
        spPos.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, posChoices));
        form.addView(spPos);

        final Spinner spNat = new Spinner(this);
        final String[] natNames = { "Brazil", "Argentina", "Portugal", "France", "Spain", "Italy", "England", "Germany", "Netherlands", "Belgium", "Croatia", "Uruguay" };
        final int[] natIds = { 189, 187, 162, 143, 170, 150, 139, 145, 158, 131, 135, 195 };
        spNat.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, natNames));
        form.addView(spNat);

        final EditText etCa = new EditText(this);
        etCa.setHint("CA Prime (150–198, default 188)");
        etCa.setInputType(InputType.TYPE_CLASS_NUMBER);
        etCa.setText("188");
        form.addView(etCa);

        new AlertDialog.Builder(this)
                .setTitle("Tambah Legend Custom")
                .setView(form)
                .setPositiveButton("Tambah", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (name.length() < 3) {
                        Toast.makeText(this, "Nama minimal 3 huruf", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int ca = 188;
                    try { ca = Math.max(120, Math.min(198, Integer.parseInt(etCa.getText().toString().trim()))); } catch (Exception ignored) {}
                    int pa = Math.min(200, ca + 6);
                    int pi = spPos.getSelectedItemPosition();
                    int ni = spNat.getSelectedItemPosition();

                    String role = "FW", posLbl = "ST";
                    byte[] tpl = LegendCatalog.TPL_ST_COMPLETE;
                    int[] pos15 = new int[15];
                    for (int i = 0; i < 15; i++) pos15[i] = 1;
                    if (pi == 0) { role = "FW"; posLbl = "ST"; pos15[12] = 20; tpl = LegendCatalog.TPL_ST_COMPLETE; }
                    else if (pi == 1) { role = "FW"; posLbl = "AML/AMR"; pos15[9] = 20; pos15[11] = 20; tpl = LegendCatalog.TPL_WF_SPEED; }
                    else if (pi == 2) { role = "MF"; posLbl = "AMC"; pos15[10] = 20; pos15[7] = 16; tpl = LegendCatalog.TPL_CAM; }
                    else if (pi == 3) { role = "MF"; posLbl = "MC"; pos15[7] = 20; pos15[10] = 15; tpl = LegendCatalog.TPL_CM_B2B; }
                    else if (pi == 4) { role = "MF"; posLbl = "DM"; pos15[5] = 20; pos15[7] = 16; tpl = LegendCatalog.TPL_DM; }
                    else if (pi == 5) { role = "DF"; posLbl = "DC"; pos15[3] = 20; tpl = LegendCatalog.TPL_CB; }
                    else if (pi == 6) { role = "DF"; posLbl = "DL/DR"; pos15[2] = 20; pos15[4] = 20; tpl = LegendCatalog.TPL_FB; }
                    else { role = "GK"; posLbl = "GK"; pos15[0] = 20; tpl = LegendCatalog.TPL_GK; }

                    LegendCatalog.Legend custom = new LegendCatalog.Legend(
                            name, "", "", name, role, posLbl, natIds[ni], natNames[ni],
                            ca, pa, 182, 77, 15, 20, pos15, tpl, 120);
                    legends.add(0, custom);
                    renderLegendList();
                    Toast.makeText(this, "Ditambahkan: " + name, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void openFmsPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, REQ_OPEN_FMS);
    }

    private void startExportFms() {
        if (saveBytes == null || saveInfo == null) return;
        int sel = 0;
        for (LegendCatalog.Legend l : legends) if (l.selected) sel++;
        if (sel == 0) {
            Toast.makeText(this, "Pilih minimal 1 legend dulu!", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/octet-stream");
        intent.putExtra(Intent.EXTRA_TITLE, "fmm_save_1.fms");
        startActivityForResult(intent, REQ_SAVE_FMS);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();

        if (requestCode == REQ_OPEN_FMS) {
            loadFmsUri(uri);
        } else if (requestCode == REQ_SAVE_FMS) {
            exportFmsUri(uri);
        }
    }

    private void loadFmsUri(final Uri uri) {
        tvStatus.setText("Membaca & menganalisis file save (.fms)... Mohon tunggu ±2 detik.");
        btnOpen.setEnabled(false);
        btnExport.setEnabled(false);
        btnExport.setAlpha(0.45f);

        executor.execute(() -> {
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                if (is == null) throw new Exception("Tidak bisa membuka stream file.");
                ByteArrayOutputStream bos = new ByteArrayOutputStream(80 * 1024 * 1024);
                byte[] buf = new byte[65536];
                int n;
                while ((n = is.read(buf)) != -1) bos.write(buf, 0, n);
                final byte[] raw = bos.toByteArray();
                final FmsPatcher.SaveInfo info = FmsPatcher.analyze(raw);

                mainHandler.post(() -> {
                    saveBytes = raw;
                    saveInfo = info;
                    tvStatus.setText(String.format(Locale.US,
                            "SIAP! Klub: %s | Total Pemain: %,d | Slot Free Agent: %,d (%.1f MB)",
                            info.managerClub, info.playerCount, info.freeAgentSlots.size(), raw.length / 1048576.0));
                    btnOpen.setEnabled(true);
                    btnExport.setEnabled(true);
                    btnExport.setAlpha(1.0f);
                    Toast.makeText(this, "Save FM 27 terbaca sempurna!", Toast.LENGTH_SHORT).show();
                });
            } catch (final Exception e) {
                mainHandler.post(() -> {
                    tvStatus.setText("Gagal membaca save: " + e.getMessage());
                    btnOpen.setEnabled(true);
                });
            }
        });
    }

    private void exportFmsUri(final Uri uri) {
        tvStatus.setText("Menyuntikkan Legend & menyimpan file save (.fms)...");
        btnExport.setEnabled(false);
        btnOpen.setEnabled(false);

        executor.execute(() -> {
            try {
                // Work on a fresh copy so user can re-export if desired
                byte[] outBytes = saveBytes.clone();
                FmsPatcher.SaveInfo freshInfo = FmsPatcher.analyze(outBytes);
                final FmsPatcher.InjectResult res = FmsPatcher.injectLegends(outBytes, freshInfo, legends, selectedBirthYear);

                try (OutputStream os = getContentResolver().openOutputStream(uri, "w")) {
                    if (os == null) throw new Exception("Gagal membuka file tujuan untuk menulis.");
                    os.write(outBytes);
                    os.flush();
                }

                mainHandler.post(() -> {
                    tvStatus.setText("BERHASIL! " + res.injectedCount + " Legend disuntikkan sebagai Free Agent muda Prime. Salin file hasil ke folder game FM 27 Mobile lalu Load Game!");
                    btnExport.setEnabled(true);
                    btnOpen.setEnabled(true);

                    StringBuilder sb = new StringBuilder();
                    sb.append("Berhasil menyuntikkan ").append(res.injectedCount).append(" Legend!\n");
                    if (res.skippedCount > 0) sb.append("Dilewati: ").append(res.skippedCount).append("\n");
                    sb.append("\nContoh yang masuk (Free Agent):\n");
                    int show = Math.min(12, res.details.size());
                    for (int i = 0; i < show; i++) sb.append("• ").append(res.details.get(i)).append("\n");
                    if (res.details.size() > show) sb.append("... dan ").append(res.details.size() - show).append(" legend lainnya.");

                    new AlertDialog.Builder(this)
                            .setTitle("Export Save Selesai!")
                            .setMessage(sb.toString())
                            .setPositiveButton("Mantap!", null)
                            .show();
                });
            } catch (final Exception e) {
                mainHandler.post(() -> {
                    tvStatus.setText("Gagal export: " + e.getMessage());
                    btnExport.setEnabled(true);
                    btnOpen.setEnabled(true);
                });
            }
        });
    }
}
