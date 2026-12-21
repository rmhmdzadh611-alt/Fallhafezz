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
    private String currentInterpretation = "";
    private boolean interpretationVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loadGhazalsFromAssets();

        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.parseColor("#F5EFE6"));
        scrollView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(44, 60, 44, 60);

        TextView titleView = new TextView(this);
        titleView.setText("دیوان و فال حافظ");
        titleView.setTextSize(26f);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(Color.parseColor("#2A1E14"));
        titleView.setGravity(Gravity.CENTER);
        titleView.setPadding(0, 0, 0, 12);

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
        poemTitle.setPadding(0, 0, 0, 24);

        TextView poemBody = new TextView(this);
        poemBody.setTextSize(19f);
        poemBody.setLineSpacing(18f, 1.3f);
        poemBody.setTextColor(Color.parseColor("#1E1813"));
        poemBody.setGravity(Gravity.CENTER);

        card.addView(poemTitle);
        card.addView(poemBody);

        // تعبیر اول: بازشدنی با دکمه
        GradientDrawable interpBg = new GradientDrawable();
        interpBg.setColor(Color.parseColor("#EFE5D6"));
        interpBg.setCornerRadius(24f);
        interpBg.setStroke(2, Color.parseColor("#C7B296"));

        TextView interpretationView = new TextView(this);
        interpretationView.setTextSize(16f);
        interpretationView.setLineSpacing(12f, 1.25f);
        interpretationView.setTextColor(Color.parseColor("#3B291A"));
        interpretationView.setGravity(Gravity.CENTER);
        interpretationView.setBackground(interpBg);
        interpretationView.setPadding(28, 28, 28, 28);
        interpretationView.setVisibility(View.GONE);

        // تعبیر دوم: همیشه باز
        GradientDrawable fixedBg = new GradientDrawable();
        fixedBg.setColor(Color.parseColor("#FAF5EC"));
        fixedBg.setCornerRadius(24f);
        fixedBg.setStroke(2, Color.parseColor("#D9C8B2"));

        TextView fixedInterpretationView = new TextView(this);
        fixedInterpretationView.setText("تعبیر کوتاه / راهنمای نیت: با آرامش تصمیم بگیرید.");
        fixedInterpretationView.setTextSize(14f);
        fixedInterpretationView.setLineSpacing(10f, 1.2f);
        fixedInterpretationView.setTextColor(Color.parseColor("#5A4633"));
        fixedInterpretationView.setGravity(Gravity.CENTER);
        fixedInterpretationView.setBackground(fixedBg);
        fixedInterpretationView.setPadding(24, 20, 24, 20);

        LinearLayout interpHolder = new LinearLayout(this);
        interpHolder.setOrientation(LinearLayout.VERTICAL);
        interpHolder.setPadding(0, 20, 0, 0);

        LinearLayout.LayoutParams fixedParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        fixedParams.setMargins(0, 14, 0, 0);

        interpHolder.addView(interpretationView);
        interpHolder.addView(fixedInterpretationView, fixedParams);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setPadding(0, 24, 0, 12);

        Button nextBtn = createStyledButton("گرفتن فال جدید", "#6B4423", "#FFFFFF");
        row1.addView(nextBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout rowInterp = new LinearLayout(this);
        rowInterp.setOrientation(LinearLayout.HORIZONTAL);
        rowInterp.setPadding(0, 0, 0, 12);

        Button interpBtn = createStyledButton("تعبیر فال", "#8C5A2B", "#FFFFFF");
        rowInterp.addView(interpBtn, new LinearLayout.LayoutParams(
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

        root.addView(titleView);
        root.addView(subtitleView);
        root.addView(card);
        root.addView(interpHolder);
        root.addView(row1);
        root.addView(rowInterp);
        root.addView(row2);

        scrollView.addView(root);
        setContentView(scrollView);

        renderRandomGhazal(poemTitle, poemBody, interpretationView, fixedInterpretationView, interpBtn);

        nextBtn.setOnClickListener(v ->
                renderRandomGhazal(poemTitle, poemBody, interpretationView, fixedInterpretationView, interpBtn));

        interpBtn.setOnClickListener(v -> {
            if (currentInterpretation.isEmpty()) {
                Toast.makeText(this, "تعبیر این غزل ثبت نشده است", Toast.LENGTH_SHORT).show();
                return;
            }
            interpretationVisible = !interpretationVisible;
            interpretationView.setVisibility(interpretationVisible ? View.VISIBLE : View.GONE);
            interpBtn.setText(interpretationVisible ? "مخفی کردن تعبیر" : "تعبیر فال");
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
                        String interp = p.optString("Interpretation", p.optString("interpretation", ""));
                        item.put("interpretation", interp);
                        String summary = p.optString("Summary", p.optString("summary", p.optString("note", "")));
                        item.put("summary", summary);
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

    private void renderRandomGhazal(
            TextView titleView,
            TextView bodyView,
            TextView interpretationView,
            TextView fixedInterpretationView,
            Button interpBtn
    ) {
        if (ghazals.length() == 0) {
            titleView.setText("خطا در بارگذاری");
            bodyView.setText("فایل hafez_full.json یا hafez_ghazals.json در پوشه assets یافت نشد یا ساختار آن معتبر نیست.");
            currentShareText = "";
            currentInterpretation = "";
            interpretationVisible = false;
            interpretationView.setVisibility(View.GONE);
            fixedInterpretationView.setText("راهنمای نیت: فایل غزل‌ها را در پوشه assets بررسی کنید.");
            interpBtn.setText("تعبیر فال");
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
        String interp = "";
        String summary = "";
        if (obj != null) {
            interp = obj.optString("interpretation", obj.optString("fal", ""));
            summary = obj.optString("summary", obj.optString("note", ""));
        }

        titleView.setText(title);
        bodyView.setText(text);

        currentInterpretation = interp.trim();
        interpretationView.setText(currentInterpretation);

        String fixedText = summary.trim();
        if (fixedText.isEmpty()) {
            fixedText = "تعبیر کوتاه / راهنمای نیت: با آرامش تصمیم بگیرید.";
        }
        fixedInterpretationView.setText(fixedText);

        interpretationVisible = false;
        interpretationView.setVisibility(View.GONE);
        interpBtn.setText("تعبیر فال");

        currentShareText = title + "\n\n" + text;
    }
}
