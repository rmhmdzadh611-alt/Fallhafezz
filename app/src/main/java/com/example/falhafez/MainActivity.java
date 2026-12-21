package com.example.falhafez;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private JSONArray ghazals = new JSONArray();
    private final Random random = new Random();
    private int lastIndex = -1;
    private String currentShareText = "";
    private boolean isDarkMode = false;

    // ویوهایی که با تغییر تم به‌روز می‌شوند
    private ScrollView scrollView;
    private LinearLayout welcomeSection;
    private TextView welcomeTitle;
    private TextView welcomeSubtitle;
    private TextView countHint;
    private Button startBtn;
    private Button themeWelcomeBtn;

    private TextView titleView;
    private TextView subtitleView;
    private LinearLayout card;
    private TextView poemTitle;
    private TextView poemBody;
    private Button nextBtn;
    private Button copyBtn;
    private Button shareBtn;
    private Button themeFalBtn;
    private Button homeBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadGhazalsFromAssets();

        scrollView = new ScrollView(this);
        scrollView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scrollView.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setPadding(44, 60, 44, 60);

        // ---------------- صفحه اول (نیت و شروع) ----------------
        welcomeSection = new LinearLayout(this);
        welcomeSection.setOrientation(LinearLayout.VERTICAL);
        welcomeSection.setPadding(40, 52, 40, 52);
        welcomeSection.setGravity(Gravity.CENTER);

        welcomeTitle = new TextView(this);
        welcomeTitle.setText("فال حافظ");
        welcomeTitle.setTextSize(30f);
        welcomeTitle.setTypeface(Typeface.DEFAULT_BOLD);
        welcomeTitle.setGravity(Gravity.CENTER);
        welcomeTitle.setPadding(0, 0, 0, 14);

        welcomeSubtitle = new TextView(this);
        welcomeSubtitle.setText("نیت کنید، دمی درنگ نمایید و فال خود را بگویید.");
        welcomeSubtitle.setTextSize(16f);
        welcomeSubtitle.setLineSpacing(10f, 1.25f);
        welcomeSubtitle.setGravity(Gravity.CENTER);
        welcomeSubtitle.setTextDirection(View.TEXT_DIRECTION_RTL);
        welcomeSubtitle.setPadding(0, 0, 0, 12);

        countHint = new TextView(this);
        countHint.setText("تعداد غزل‌های موجود: " + ghazals.length());
        countHint.setTextSize(13f);
        countHint.setGravity(Gravity.CENTER);
        countHint.setPadding(0, 0, 0, 32);

        startBtn = createStyledButton("شروع و گرفتن فال");
        themeWelcomeBtn = createStyledButton("حالت شب");

        LinearLayout.LayoutParams welcomeThemeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        welcomeThemeParams.setMargins(0, 14, 0, 0);

        welcomeSection.addView(welcomeTitle);
        welcomeSection.addView(welcomeSubtitle);
        welcomeSection.addView(countHint);
        welcomeSection.addView(startBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        welcomeSection.addView(themeWelcomeBtn, welcomeThemeParams);

        // ---------------- صفحه فال (شعر و دکمه‌ها) ----------------
        LinearLayout falSection = new LinearLayout(this);
        falSection.setOrientation(LinearLayout.VERTICAL);
        falSection.setVisibility(View.GONE);

        titleView = new TextView(this);
        titleView.setText("دیوان و فال حافظ");
        titleView.setTextSize(26f);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setGravity(Gravity.CENTER);
        titleView.setPadding(0, 0, 0, 10);

        subtitleView = new TextView(this);
        subtitleView.setText("تعداد غزل‌های موجود: " + ghazals.length());
        subtitleView.setTextSize(14f);
        subtitleView.setGravity(Gravity.CENTER);
        subtitleView.setPadding(0, 0, 0, 28);

        card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(36, 40, 36, 40);

        poemTitle = new TextView(this);
        poemTitle.setTextSize(18f);
        poemTitle.setTypeface(Typeface.DEFAULT_BOLD);
        poemTitle.setGravity(Gravity.CENTER);
        poemTitle.setTextDirection(View.TEXT_DIRECTION_RTL);
        poemTitle.setPadding(0, 0, 0, 24);

        poemBody = new TextView(this);
        poemBody.setTextSize(19f);
        poemBody.setLineSpacing(18f, 1.3f);
        poemBody.setGravity(Gravity.CENTER);
        poemBody.setTextDirection(View.TEXT_DIRECTION_RTL);

        card.addView(poemTitle);
        card.addView(poemBody);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setPadding(0, 28, 0, 12);

        nextBtn = createStyledButton("گرفتن فال جدید");
        row1.addView(nextBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);

        copyBtn = createStyledButton("کپی غزل");
        shareBtn = createStyledButton("اشتراک‌گذاری");

        LinearLayout.LayoutParams halfLeft = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        halfLeft.setMargins(0, 0, 10, 0);

        LinearLayout.LayoutParams halfRight = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        halfRight.setMargins(10, 0, 0, 0);

        row2.addView(copyBtn, halfLeft);
        row2.addView(shareBtn, halfRight);

        LinearLayout row3 = new LinearLayout(this);
        row3.setOrientation(LinearLayout.HORIZONTAL);
        row3.setPadding(0, 12, 0, 0);

        themeFalBtn = createStyledButton("حالت شب");
        LinearLayout.LayoutParams row3Left = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row3Left.setMargins(0, 0, 10, 0);

        homeBtn = createStyledButton("بازگشت به صفحه اول");
        LinearLayout.LayoutParams row3Right = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row3Right.setMargins(10, 0, 0, 0);

        row3.addView(themeFalBtn, row3Left);
        row3.addView(homeBtn, row3Right);

        falSection.addView(titleView);
        falSection.addView(subtitleView);
        falSection.addView(card);
        falSection.addView(row1);
        falSection.addView(row2);
        falSection.addView(row3);

        root.addView(welcomeSection);
        root.addView(falSection);

        scrollView.addView(root);
        setContentView(scrollView);

        applyTheme();

        View.OnClickListener toggleTheme = v -> {
            isDarkMode = !isDarkMode;
            applyTheme();
        };
        themeWelcomeBtn.setOnClickListener(toggleTheme);
        themeFalBtn.setOnClickListener(toggleTheme);

        startBtn.setOnClickListener(v -> {
            welcomeSection.setVisibility(View.GONE);
            falSection.setVisibility(View.VISIBLE);
            renderRandomGhazal();
            scrollView.post(() -> scrollView.fullScroll(View.FOCUS_UP));
        });

        nextBtn.setOnClickListener(v -> {
            renderRandomGhazal();
            scrollView.post(() -> scrollView.fullScroll(View.FOCUS_UP));
        });

        homeBtn.setOnClickListener(v -> {
            falSection.setVisibility(View.GONE);
            welcomeSection.setVisibility(View.VISIBLE);
            scrollView.post(() -> scrollView.fullScroll(View.FOCUS_UP));
        });

        copyBtn.setOnClickListener(v -> {
            if (currentShareText.isEmpty()) return;
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Fal Hafez", currentShareText));
                Toast.makeText(this, "غزل کپی شد", Toast.LENGTH_SHORT).show();
            }
        });

        shareBtn.setOnClickListener(v -> {
            if (currentShareText.isEmpty()) return;
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, currentShareText);
            startActivity(Intent.createChooser(intent, "اشتراک‌گذاری غزل"));
        });
    }

    private void applyTheme() {
        int bgColor = isDarkMode ? Color.parseColor("#14110F") : Color.parseColor("#F5EFE6");
        int cardColor = isDarkMode ? Color.parseColor("#1F1A17") : Color.parseColor("#FFFDF9");
        int strokeColor = isDarkMode ? Color.parseColor("#3D3229") : Color.parseColor("#D9C8B2");
        int primaryText = isDarkMode ? Color.parseColor("#F3E9DC") : Color.parseColor("#2A1E14");
        int secondaryText = isDarkMode ? Color.parseColor("#B8A592") : Color.parseColor("#6E5A47");
        int accentText = isDarkMode ? Color.parseColor("#E3A869") : Color.parseColor("#7A4922");
        int bodyText = isDarkMode ? Color.parseColor("#EDE3D5") : Color.parseColor("#1E1813");

        int primaryBtnBg = isDarkMode ? Color.parseColor("#A46A38") : Color.parseColor("#6B4423");
        int secondaryBtnBg = isDarkMode ? Color.parseColor("#2E2620") : Color.parseColor("#E3D6C3");
        int secondaryBtnText = isDarkMode ? Color.parseColor("#F3E9DC") : Color.parseColor("#2A1E14");
        int softBtnBg = isDarkMode ? Color.parseColor("#26201B") : Color.parseColor("#EFE6D8");
        int softBtnText = isDarkMode ? Color.parseColor("#DFCBB4") : Color.parseColor("#4A3525");

        scrollView.setBackgroundColor(bgColor);

        welcomeSection.setBackground(createCardDrawable(cardColor, strokeColor));
        welcomeTitle.setTextColor(primaryText);
        welcomeSubtitle.setTextColor(secondaryText);
        countHint.setTextColor(secondaryText);

        titleView.setTextColor(primaryText);
        subtitleView.setTextColor(secondaryText);
        card.setBackground(createCardDrawable(cardColor, strokeColor));
        poemTitle.setTextColor(accentText);
        poemBody.setTextColor(bodyText);

        styleButton(startBtn, primaryBtnBg, Color.WHITE);
        styleButton(nextBtn, primaryBtnBg, Color.WHITE);
        styleButton(copyBtn, secondaryBtnBg, secondaryBtnText);
        styleButton(shareBtn, secondaryBtnBg, secondaryBtnText);
        styleButton(homeBtn, softBtnBg, softBtnText);

        String themeLabel = isDarkMode ? "حالت روز" : "حالت شب";
        themeWelcomeBtn.setText(themeLabel);
        themeFalBtn.setText(themeLabel);
        styleButton(themeWelcomeBtn, softBtnBg, softBtnText);
        styleButton(themeFalBtn, softBtnBg, softBtnText);
    }

    private GradientDrawable createCardDrawable(int bgColor, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(bgColor);
        drawable.setCornerRadius(32f);
        drawable.setStroke(3, strokeColor);
        return drawable;
    }

    private Button createStyledButton(String text) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextSize(15f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setAllCaps(false);
        btn.setPadding(24, 28, 24, 28);
        return btn;
    }

    private void styleButton(Button btn, int bgColor, int textColor) {
        btn.setTextColor(textColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(24f);
        btn.setBackground(bg);
    }

    private void loadGhazalsFromAssets() {
        try (InputStream is = openGhazalStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }

            String raw = sb.toString().trim();
            if (raw.startsWith("\uFEFF")) {
                raw = raw.substring(1).trim();
            }

            if (raw.startsWith("{")) {
                JSONObject rootObj = new JSONObject(raw);
                JSONArray poems = rootObj.optJSONArray("Poems");
                JSONArray normalized = new JSONArray();
                if (poems != null) {
                    for (int i = 0; i < poems.length(); i++) {
                        JSONObject p = poems.optJSONObject(i);
                        if (p == null) continue;
                        JSONObject item = new JSONObject();
                        item.put("id", p.optInt("Id", i + 1));
                        item.put("title", p.optString("Title", "غزل شماره " + (i + 1)));
                        String plain = p.optString("PlainText", "")
                                .replace("\r\n", "\n")
                                .replace("\r", "\n")
                                .trim();
                        item.put("text", plain);
                        normalized.put(item);
                    }
                }
                ghazals = normalized;
            } else {
                ghazals = new JSONArray(raw);
            }
        } catch (Exception e) {
            ghazals = new JSONArray();
        }
    }

    private InputStream openGhazalStream() throws Exception {
        try {
            return getAssets().open("hafez_full.json");
        } catch (Exception ignored) {
            return getAssets().open("hafez_ghazals.json");
        }
    }

    private void renderRandomGhazal() {
        if (ghazals.length() == 0) {
            poemTitle.setText("خطا در بارگذاری");
            poemBody.setText("فایل hafez_full.json یا hafez_ghazals.json در پوشه assets یافت نشد یا ساختار آن معتبر نیست.");
            currentShareText = "";
            return;
        }

        int idx = random.nextInt(ghazals.length());
        if (ghazals.length() > 1 && idx == lastIndex) {
            idx = (idx + 1) % ghazals.length();
        }
        lastIndex = idx;

        JSONObject obj = ghazals.optJSONObject(idx);
        String title = obj != null ? obj.optString("title", "غزل شماره " + (idx + 1)) : "غزل";
        String text = obj != null ? obj.optString("text", "") : "";
        poemTitle.setText(title);
        poemBody.setText(text);
        currentShareText = title + "\n\n" + text;
    }
}
