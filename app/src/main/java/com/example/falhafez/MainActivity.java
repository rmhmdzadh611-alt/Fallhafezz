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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadGhazalsFromAssets();

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#F5EFE6"));
        scrollView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scrollView.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setPadding(44, 60, 44, 60);

        // ---------------- صفحه اول (نیت و شروع) ----------------
        GradientDrawable welcomeCardBg = new GradientDrawable();
        welcomeCardBg.setColor(Color.parseColor("#FFFDF9"));
        welcomeCardBg.setCornerRadius(32f);
        welcomeCardBg.setStroke(3, Color.parseColor("#D9C8B2"));

        LinearLayout welcomeSection = new LinearLayout(this);
        welcomeSection.setOrientation(LinearLayout.VERTICAL);
        welcomeSection.setBackground(welcomeCardBg);
        welcomeSection.setPadding(40, 52, 40, 52);
        welcomeSection.setGravity(Gravity.CENTER);

        TextView welcomeTitle = new TextView(this);
        welcomeTitle.setText("فال حافظ");
        welcomeTitle.setTextSize(30f);
        welcomeTitle.setTypeface(Typeface.DEFAULT_BOLD);
        welcomeTitle.setTextColor(Color.parseColor("#2A1E14"));
        welcomeTitle.setGravity(Gravity.CENTER);
        welcomeTitle.setPadding(0, 0, 0, 14);

        TextView welcomeSubtitle = new TextView(this);
        welcomeSubtitle.setText("نیت کنید، دمی درنگ نمایید و فال خود را بگویید.");
        welcomeSubtitle.setTextSize(16f);
        welcomeSubtitle.setLineSpacing(10f, 1.25f);
        welcomeSubtitle.setTextColor(Color.parseColor("#6E5A47"));
        welcomeSubtitle.setGravity(Gravity.CENTER);
        welcomeSubtitle.setTextDirection(View.TEXT_DIRECTION_RTL);
        welcomeSubtitle.setPadding(0, 0, 0, 12);

        TextView countHint = new TextView(this);
        countHint.setText("تعداد غزل‌های موجود: " + ghazals.length());
        countHint.setTextSize(13f);
        countHint.setTextColor(Color.parseColor("#8A735C"));
        countHint.setGravity(Gravity.CENTER);
        countHint.setPadding(0, 0, 0, 32);

        Button startBtn = createStyledButton("شروع و گرفتن فال", "#6B4423", "#FFFFFF");

        welcomeSection.addView(welcomeTitle);
        welcomeSection.addView(welcomeSubtitle);
        welcomeSection.addView(countHint);
        welcomeSection.addView(startBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // ---------------- صفحه فال (شعر و دکمه‌ها) ----------------
        LinearLayout falSection = new LinearLayout(this);
        falSection.setOrientation(LinearLayout.VERTICAL);
        falSection.setVisibility(View.GONE);

        TextView titleView = new TextView(this);
        titleView.setText("دیوان و فال حافظ");
        titleView.setTextSize(26f);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(Color.parseColor("#2A1E14"));
        titleView.setGravity(Gravity.CENTER);
        titleView.setPadding(0, 0, 0, 10);

        TextView subtitleView = new TextView(this);
        subtitleView.setText("تعداد غزل‌های موجود: " + ghazals.length());
        subtitleView.setTextSize(14f);
        subtitleView.setTextColor(Color.parseColor("#6E5A47"));
        subtitleView.setGravity(Gravity.CENTER);
        subtitleView.setPadding(0, 0, 0, 28);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.parseColor("#FFFDF9"));
        cardBg.setCornerRadius(32f);
        cardBg.setStroke(3, Color.parseColor("#D9C8B2"));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(cardBg);
        card.setPadding(36, 40, 36, 40);

        TextView poemTitle = new TextView(this);
        poemTitle.setTextSize(18f);
        poemTitle.setTypeface(Typeface.DEFAULT_BOLD);
        poemTitle.setTextColor(Color.parseColor("#7A4922"));
        poemTitle.setGravity(Gravity.CENTER);
        poemTitle.setTextDirection(View.TEXT_DIRECTION_RTL);
        poemTitle.setPadding(0, 0, 0, 24);

        TextView poemBody = new TextView(this);
        poemBody.setTextSize(19f);
        poemBody.setLineSpacing(18f, 1.3f);
        poemBody.setTextColor(Color.parseColor("#1E1813"));
        poemBody.setGravity(Gravity.CENTER);
        poemBody.setTextDirection(View.TEXT_DIRECTION_RTL);

        card.addView(poemTitle);
        card.addView(poemBody);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setPadding(0, 28, 0, 12);

        Button nextBtn = createStyledButton("گرفتن فال جدید", "#6B4423", "#FFFFFF");
        row1.addView(nextBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);

        Button copyBtn = createStyledButton("کپی غزل", "#E3D6C3", "#2A1E14");
        Button shareBtn = createStyledButton("اشتراک‌گذاری", "#D3C0A5", "#2A1E14");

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

        Button homeBtn = createStyledButton("بازگشت به صفحه اول", "#EFE6D8", "#4A3525");
        row3.addView(homeBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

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

        startBtn.setOnClickListener(v -> {
            welcomeSection.setVisibility(View.GONE);
            falSection.setVisibility(View.VISIBLE);
            renderRandomGhazal(poemTitle, poemBody);
            scrollView.post(() -> scrollView.fullScroll(View.FOCUS_UP));
        });

        nextBtn.setOnClickListener(v -> {
            renderRandomGhazal(poemTitle, poemBody);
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

    private Button createStyledButton(String text, String bgHex, String textHex) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextSize(15f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(Color.parseColor(textHex));
        btn.setAllCaps(false);
        btn.setPadding(24, 28, 24, 28);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(bgHex));
        bg.setCornerRadius(24f);
        btn.setBackground(bg);
        return btn;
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

    private void renderRandomGhazal(TextView titleView, TextView bodyView) {
        if (ghazals.length() == 0) {
            titleView.setText("خطا در بارگذاری");
            bodyView.setText("فایل hafez_full.json یا hafez_ghazals.json در پوشه assets یافت نشد یا ساختار آن معتبر نیست.");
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
        titleView.setText(title);
        bodyView.setText(text);
        currentShareText = title + "\n\n" + text;
    }
}
