package org.oppo.drawergroups;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

/** Settings UI for OPPO Drawer Groups. */
public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private boolean worldReadable;

    private TextView spacingValueView;
    private SeekBar spacingSeekBar;
    private RadioGroup groupCountRadio;
    private RadioButton radio1;
    private RadioButton radio3;
    private RadioButton radio5;
    private boolean updatingUi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        boolean[] wr = new boolean[1];
        prefs = Prefs.openWritablePrefs(this, wr);
        worldReadable = wr[0];

        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        int bgColor = dark ? 0xFF111315 : 0xFFF4F6F8;
        int cardColor = dark ? 0xFF1E2226 : 0xFFFFFFFF;
        int textPrimary = dark ? 0xFFF1F3F5 : 0xFF181B1F;
        int textSecondary = dark ? 0xFF9AA3AE : 0xFF5F6873;
        int accent = dark ? 0xFF4C8DFF : 0xFF2563EB;
        int chipBg = dark ? 0xFF2B3036 : 0xFFEEF2F6;

        getWindow().setStatusBarColor(bgColor);
        getWindow().setNavigationBarColor(bgColor);
        if (!dark) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        } else {
            getWindow().getDecorView().setSystemUiVisibility(0);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bgColor);
        scroll.setFitsSystemWindows(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, dp(24), pad, dp(28));
        scroll.addView(root);

        // Header
        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextColor(textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("ColorOS / OxygenOS 应用抽屉字母导航设置");
        subtitle.setTextColor(textSecondary);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        subtitle.setPadding(0, dp(4), 0, dp(18));
        root.addView(subtitle);

        // Card 1: Letter bar spacing
        LinearLayout spacingCard = createCard(cardColor);
        root.addView(spacingCard, cardLayoutParams());

        LinearLayout spacingHeader = new LinearLayout(this);
        spacingHeader.setOrientation(LinearLayout.HORIZONTAL);
        spacingHeader.setGravity(Gravity.CENTER_VERTICAL);
        spacingCard.addView(spacingHeader);

        TextView spacingTitle = new TextView(this);
        spacingTitle.setText("右侧字母栏间距");
        spacingTitle.setTextColor(textPrimary);
        spacingTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        spacingTitle.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        spacingHeader.addView(spacingTitle, titleLp);

        spacingValueView = new TextView(this);
        spacingValueView.setTextColor(accent);
        spacingValueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        spacingValueView.setTypeface(Typeface.DEFAULT_BOLD);
        spacingHeader.addView(spacingValueView);

        TextView spacingDesc = new TextView(this);
        spacingDesc.setText("调整右侧 A–Z 快速滑动字母栏的间距（物理像素 px，原厂为 4px，当前模块默认 8px）。");
        spacingDesc.setTextColor(textSecondary);
        spacingDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        spacingDesc.setPadding(0, dp(6), 0, dp(12));
        spacingCard.addView(spacingDesc);

        spacingSeekBar = new SeekBar(this);
        spacingSeekBar.setMax(Prefs.MAX_SPACING_PX);
        spacingCard.addView(spacingSeekBar);

        LinearLayout presetRow = new LinearLayout(this);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        presetRow.setPadding(0, dp(12), 0, 0);
        spacingCard.addView(presetRow);

        int[] presets = {4, 8, 12, 16};
        String[] presetLabels = {"4px 原厂", "8px 默认", "12px", "16px"};
        for (int i = 0; i < presets.length; i++) {
            final int pxVal = presets[i];
            Button btn = new Button(this);
            btn.setText(presetLabels[i]);
            btn.setAllCaps(false);
            btn.setTextColor(textPrimary);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            btn.setBackground(roundedBg(chipBg, dp(8)));
            btn.setPadding(dp(8), dp(6), dp(8), dp(6));
            btn.setMinimumHeight(0);
            btn.setMinHeight(dp(34));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = dp(8);
            btn.setOnClickListener(v -> applySpacing(pxVal, true));
            presetRow.addView(btn, lp);
        }

        // Card 2: Simultaneous letter group count
        LinearLayout groupCard = createCard(cardColor);
        root.addView(groupCard, cardLayoutParams());

        TextView groupTitle = new TextView(this);
        groupTitle.setText("同时显示字母个数");
        groupTitle.setTextColor(textPrimary);
        groupTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        groupTitle.setTypeface(Typeface.DEFAULT_BOLD);
        groupCard.addView(groupTitle);

        TextView groupDesc = new TextView(this);
        groupDesc.setText("点击右侧字母索引时，抽屉内同时显示的字母分组数量（当前选中字母及其相邻非空分组）。");
        groupDesc.setTextColor(textSecondary);
        groupDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        groupDesc.setPadding(0, dp(6), 0, dp(10));
        groupCard.addView(groupDesc);

        groupCountRadio = new RadioGroup(this);
        groupCountRadio.setOrientation(RadioGroup.VERTICAL);
        groupCard.addView(groupCountRadio);

        radio1 = makeRadio("1 个（仅显示当前选中字母）", 1001, textPrimary);
        radio3 = makeRadio("3 个（当前 + 前后各 1 组，默认）", 1003, textPrimary);
        radio5 = makeRadio("5 个（当前 + 前后各 2 组）", 1005, textPrimary);
        groupCountRadio.addView(radio1);
        groupCountRadio.addView(radio3);
        groupCountRadio.addView(radio5);

        // Card 3: Status & Reset
        LinearLayout infoCard = createCard(cardColor);
        root.addView(infoCard, cardLayoutParams());

        TextView statusText = new TextView(this);
        String modeLabel = worldReadable ? "XSharedPreferences（已启用跨进程可读）" : "ContentProvider 回退模式";
        statusText.setText("配置存储：" + modeLabel + "\n提示：修改会自动保存。字母分组数量在下次点击字母时立即生效；字母栏间距在桌面重建视图或重启桌面后生效。");
        statusText.setTextColor(textSecondary);
        statusText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        statusText.setLineSpacing(dp(3), 1f);
        infoCard.addView(statusText);

        Button saveRestartBtn = new Button(this);
        saveRestartBtn.setText("保存设置并重启桌面");
        saveRestartBtn.setAllCaps(false);
        saveRestartBtn.setTextColor(Color.WHITE);
        saveRestartBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        saveRestartBtn.setTypeface(Typeface.DEFAULT_BOLD);
        saveRestartBtn.setBackground(roundedBg(accent, dp(10)));
        LinearLayout.LayoutParams saveRestartLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        saveRestartLp.topMargin = dp(14);
        saveRestartBtn.setOnClickListener(v -> saveAndRestartLauncher(saveRestartBtn));
        infoCard.addView(saveRestartBtn, saveRestartLp);

        Button resetBtn = new Button(this);
        resetBtn.setText("恢复默认设置（8px / 3 个）");
        resetBtn.setAllCaps(false);
        resetBtn.setTextColor(textPrimary);
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        resetBtn.setBackground(roundedBg(chipBg, dp(10)));
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        resetLp.topMargin = dp(10);
        resetBtn.setOnClickListener(v -> {
            applySpacing(Prefs.DEFAULT_SPACING_PX, true);
            applyGroupCount(Prefs.DEFAULT_GROUP_COUNT, true);
            Toast.makeText(this, "已恢复默认设置", Toast.LENGTH_SHORT).show();
        });
        infoCard.addView(resetBtn, resetLp);

        setContentView(scroll);

        // Load saved preferences
        int savedSpacing = Prefs.sanitizeSpacingPx(prefs.getInt(Prefs.KEY_SPACING_PX, Prefs.DEFAULT_SPACING_PX));
        int savedGroupCount = Prefs.sanitizeGroupCount(prefs.getInt(Prefs.KEY_GROUP_COUNT, Prefs.DEFAULT_GROUP_COUNT));
        applySpacing(savedSpacing, false);
        applyGroupCount(savedGroupCount, false);

        spacingSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && !updatingUi) {
                    applySpacing(progress, true);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        groupCountRadio.setOnCheckedChangeListener((group, checkedId) -> {
            if (updatingUi) return;
            int count = Prefs.DEFAULT_GROUP_COUNT;
            if (checkedId == 1001) count = 1;
            else if (checkedId == 1005) count = 5;
            applyGroupCount(count, true);
        });
    }

    private void applySpacing(int px, boolean save) {
        int clamped = Prefs.sanitizeSpacingPx(px);
        updatingUi = true;
        spacingSeekBar.setProgress(clamped);
        String suffix = clamped == Prefs.DEFAULT_SPACING_PX ? " (默认)" : (clamped == 4 ? " (原厂)" : "");
        spacingValueView.setText(clamped + " px" + suffix);
        updatingUi = false;
        if (save) {
            prefs.edit().putInt(Prefs.KEY_SPACING_PX, clamped).apply();
        }
    }

    private void applyGroupCount(int count, boolean save) {
        int valid = Prefs.sanitizeGroupCount(count);
        updatingUi = true;
        if (valid == 1) groupCountRadio.check(1001);
        else if (valid == 5) groupCountRadio.check(1005);
        else groupCountRadio.check(1003);
        updatingUi = false;
        if (save) {
            prefs.edit().putInt(Prefs.KEY_GROUP_COUNT, valid).apply();
        }
    }

    private int getSelectedGroupCount() {
        int checkedId = groupCountRadio.getCheckedRadioButtonId();
        if (checkedId == 1001) return 1;
        if (checkedId == 1005) return 5;
        return Prefs.DEFAULT_GROUP_COUNT;
    }

    private void saveAndRestartLauncher(Button btn) {
        int spacing = Prefs.sanitizeSpacingPx(spacingSeekBar.getProgress());
        int groupCount = getSelectedGroupCount();
        prefs.edit()
                .putInt(Prefs.KEY_SPACING_PX, spacing)
                .putInt(Prefs.KEY_GROUP_COUNT, groupCount)
                .commit();

        btn.setEnabled(false);
        btn.setText("正在重启系统桌面...");
        new Thread(() -> {
            boolean ok = false;
            try {
                Process p = new ProcessBuilder("su", "-c", "am force-stop com.android.launcher").start();
                ok = p.waitFor() == 0;
            } catch (Throwable ignored) {}
            final boolean success = ok;
            runOnUiThread(() -> {
                btn.setEnabled(true);
                btn.setText("保存设置并重启桌面");
                if (success) {
                    Toast.makeText(this, "设置已保存，系统桌面已重启", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "设置已保存；重启桌面需要 Root 权限（请在 KernelSU 中授权或手动重启）", Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    private RadioButton makeRadio(String text, int id, int textColor) {
        RadioButton rb = new RadioButton(this);
        rb.setId(id);
        rb.setText(text);
        rb.setTextColor(textColor);
        rb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        rb.setPadding(dp(6), dp(8), dp(6), dp(8));
        return rb;
    }

    private LinearLayout createCard(int color) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedBg(color, dp(16)));
        int p = dp(16);
        card.setPadding(p, p, p, p);
        return card;
    }

    private LinearLayout.LayoutParams cardLayoutParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14);
        return lp;
    }

    private GradientDrawable roundedBg(int color, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radiusPx);
        return d;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }
}
