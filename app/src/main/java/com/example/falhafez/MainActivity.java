package com.example.falhafez;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Space;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "falhafez_prefs";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_COLOR_PALETTE = "btn_color_palette";

    private static final String[][] COLOR_PALETTES = {
            {"قرمز", "#B83A3A", "#F2D8D8", "#4A1515"},
            {"سبز", "#2E7D5B", "#D8EFE4", "#133B2A"},
            {"آبی", "#2F659E", "#D8E6F5", "#132D4A"},
            {"خاکستری", "#5C636A", "#E2E5E8", "#23272B"},
            {"زرد", "#F2CB05", "#FFF4B8", "#4A3B00"}
    };

    private static class GhazalItem {
        final int index;
        final int id;
        final String title;
        final String text;

        GhazalItem(int index, int id, String title, String text) {
            this.index = index;
            this.id = id;
            this.title = title;
            this.text = text;
        }
    }

    private final List<GhazalItem> ghazals = new ArrayList<>();
    private final Random random = new Random();
    private int lastIndex = -1;
    private String currentShareText = "";
    private boolean isDarkMode = false;
    private int paletteIndex = 0;
    private boolean readingFromDivan = false;
    private int savedDivanScrollY = 0;
    private String activeSearchQuery = "";

    private FrameLayout screenContainer;
    private LinearLayout topBar;
    private TextView topSectionLabel;
    private TextView themeIconBtn;
    private TextView settingsIconBtn;
    private TextView backIconBtn;

    private ScrollView scrollView;
    private LinearLayout welcomeSection;
    private LinearLayout falSection;
    private LinearLayout divanSection;
    private LinearLayout settingsSection;

    private FrameLayout stickySearchBar;
    private EditText searchInput;
    private Button searchBtn;

    private TextView welcomeSubtitle;
    private Button startBtn;
    private Button openDivanWelcomeBtn;

    private LinearLayout card;
    private TextView poemTitle;
    private TextView poemBody;
    private FrameLayout rowNav;
    private Button prevGhazalBtn;
    private Button nextGhazalBtn;
    private LinearLayout rowFal;
    private Button randomFalBtn;
    private LinearLayout rowDivan;
    private Button openDivanBtn;
    private Button copyBtn;
    private Button shareBtn;

    private TextView divanTitle;
    private LinearLayout divanListContainer;

    private TextView settingsTitle;
    private final Button[] paletteButtons = new Button[COLOR_PALETTES.length];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false);
        paletteIndex = prefs.getInt(KEY_COLOR_PALETTE, 0);
        if (paletteIndex < 0 || paletteIndex >= COLOR_PALETTES.length) {
            paletteIndex = 0;
        }

        loadGhazalsFromAssets();

        screenContainer = new FrameLayout(this);
        screenContainer.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout mainColumn = new LinearLayout(this);
        mainColumn.setOrientation(LinearLayout.VERTICAL);

        // نوار بالای ثابت
        topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(36, 32, 36, 20);

        backIconBtn = createIconBadge("→");
        backIconBtn.setVisibility(View.INVISIBLE);

        topSectionLabel = new TextView(this);
        topSectionLabel.setText("");
        topSectionLabel.setTextSize(15f);
        topSectionLabel.setTypeface(Typeface.DEFAULT_BOLD);
        topSectionLabel.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);

        settingsIconBtn = createIconBadge("⚙");
        themeIconBtn = createIconBadge("☾");

        LinearLayout.LayoutParams rightBadgeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rightBadgeParams.setMargins(10, 0, 0, 0);

        topBar.addView(backIconBtn);
        topBar.addView(topSectionLabel, labelParams);
        topBar.addView(settingsIconBtn, rightBadgeParams);
        topBar.addView(themeIconBtn);

        scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        LinearLayout contentWrapper = new LinearLayout(this);
        contentWrapper.setOrientation(LinearLayout.VERTICAL);
        contentWrapper.setGravity(Gravity.CENTER_VERTICAL);
        contentWrapper.setPadding(44, 24, 44, 180);

        // ---------------- صفحه اول (نیت و شروع) ----------------
        welcomeSection = new LinearLayout(this);
        welcomeSection.setOrientation(LinearLayout.VERTICAL);
        welcomeSection.setPadding(40, 52, 40, 52);
        welcomeSection.setGravity(Gravity.CENTER);

        welcomeSubtitle = new TextView(this);
        welcomeSubtitle.setText("نیت کنید و کلیک کنید");
        welcomeSubtitle.setTextSize(16f);
        welcomeSubtitle.setLineSpacing(10f, 1.25f);
        welcomeSubtitle.setGravity(Gravity.CENTER);
        welcomeSubtitle.setTextDirection(View.TEXT_DIRECTION_RTL);
        welcomeSubtitle.setPadding(0, 0, 0, 32);

        startBtn = createStyledButton("فال گرفتن");
        openDivanWelcomeBtn = createStyledButton("دیوان حافظ (لیست غزل‌ها)");

        welcomeSection.addView(welcomeSubtitle);
        welcomeSection.addView(startBtn, fullWidthParams(0));
        welcomeSection.addView(openDivanWelcomeBtn, fullWidthParams(14));

        // ---------------- صفحه خوانش غزل / فال ----------------
        falSection = new LinearLayout(this);
        falSection.setOrientation(LinearLayout.VERTICAL);
        falSection.setVisibility(View.GONE);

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

        // دکمه‌های دایره‌ای قبلی/بعدی چسبیده به گوشه‌های پایینی غزل (فقط در دیوان)
        rowNav = new FrameLayout(this);
        rowNav.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        rowNav.setPadding(0, 12, 0, 0);
        rowNav.setVisibility(View.GONE);

        prevGhazalBtn = createCircleNavButton("→");
        nextGhazalBtn = createCircleNavButton("←");

        FrameLayout.LayoutParams prevLp = new FrameLayout.LayoutParams(124, 124, Gravity.START | Gravity.BOTTOM);
        FrameLayout.LayoutParams nextLp = new FrameLayout.LayoutParams(124, 124, Gravity.END | Gravity.BOTTOM);

        rowNav.addView(prevGhazalBtn, prevLp);
        rowNav.addView(nextGhazalBtn, nextLp);

        randomFalBtn = createStyledButton("گرفتن فال جدید");
        openDivanBtn = createStyledButton("دیوان حافظ");
        copyBtn = createStyledButton("کپی غزل");
        shareBtn = createStyledButton("اشتراک‌گذاری");

        rowFal = new LinearLayout(this);
        rowFal.setOrientation(LinearLayout.HORIZONTAL);
        rowFal.setPadding(0, 20, 0, 12);
        rowFal.addView(randomFalBtn, fullWidthParams(0));

        rowDivan = new LinearLayout(this);
        rowDivan.setOrientation(LinearLayout.HORIZONTAL);
        rowDivan.setPadding(0, 20, 0, 12);
        rowDivan.setVisibility(View.GONE);
        rowDivan.addView(openDivanBtn, fullWidthParams(0));

        LinearLayout rowShare = new LinearLayout(this);
        rowShare.setOrientation(LinearLayout.HORIZONTAL);
        rowShare.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        Space shareGap = new Space(this);
        LinearLayout.LayoutParams gapLp = new LinearLayout.LayoutParams(24, 1);
        rowShare.addView(copyBtn, halfParams(0, 0, 0, 0));
        rowShare.addView(shareGap, gapLp);
        rowShare.addView(shareBtn, halfParams(0, 0, 0, 0));

        falSection.addView(card);
        falSection.addView(rowNav);
        falSection.addView(rowFal);
        falSection.addView(rowDivan);
        falSection.addView(rowShare);

        // ---------------- بخش دیوان حافظ ----------------
        divanSection = new LinearLayout(this);
        divanSection.setOrientation(LinearLayout.VERTICAL);
        divanSection.setVisibility(View.GONE);

        divanTitle = new TextView(this);
        divanTitle.setText("دیوان حافظ");
        divanTitle.setTextSize(24f);
        divanTitle.setTypeface(Typeface.DEFAULT_BOLD);
        divanTitle.setGravity(Gravity.CENTER);
        divanTitle.setPadding(0, 0, 0, 20);

        divanListContainer = new LinearLayout(this);
        divanListContainer.setOrientation(LinearLayout.VERTICAL);

        divanSection.addView(divanTitle);
        divanSection.addView(divanListContainer);

        // ---------------- تنظیمات رنگ دکمه‌ها ----------------
        settingsSection = new LinearLayout(this);
        settingsSection.setOrientation(LinearLayout.VERTICAL);
        settingsSection.setPadding(40, 48, 40, 48);
        settingsSection.setVisibility(View.GONE);

        settingsTitle = new TextView(this);
        settingsTitle.setText("انتخاب رنگ دکمه‌ها");
        settingsTitle.setTextSize(22f);
        settingsTitle.setTypeface(Typeface.DEFAULT_BOLD);
        settingsTitle.setGravity(Gravity.CENTER);
        settingsTitle.setPadding(0, 0, 0, 28);

        settingsSection.addView(settingsTitle);

        for (int i = 0; i < COLOR_PALETTES.length; i++) {
            final int idx = i;
            Button pBtn = createStyledButton(COLOR_PALETTES[i][0]);
            pBtn.setOnClickListener(v -> {
                paletteIndex = idx;
                prefs.edit().putInt(KEY_COLOR_PALETTE, paletteIndex).apply();
                applyTheme();
                Toast.makeText(this, "رنگ دکمه‌ها تغییر کرد", Toast.LENGTH_SHORT).show();
            });
            paletteButtons[i] = pBtn;
            settingsSection.addView(pBtn, fullWidthParams(i == 0 ? 0 : 12));
        }

        contentWrapper.addView(welcomeSection);
        contentWrapper.addView(falSection);
        contentWrapper.addView(divanSection);
        contentWrapper.addView(settingsSection);

        scrollView.addView(contentWrapper);

        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);

        mainColumn.addView(topBar);
        mainColumn.addView(scrollView, scrollParams);

        // نوار جست‌وجوی ثابت در پایین دیوان (فقط با دکمه جستجو می‌کند)
        stickySearchBar = new FrameLayout(this);
        stickySearchBar.setPadding(36, 16, 36, 28);
        stickySearchBar.setVisibility(View.GONE);

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);

        searchInput = new EditText(this);
        searchInput.setHint("نام یا شماره غزل (مثلاً: دل یا ۱۲)...");
        searchInput.setTextSize(15f);
        searchInput.setTextDirection(View.TEXT_DIRECTION_RTL);
        searchInput.setSingleLine(true);
        searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchInput.setPadding(28, 22, 28, 22);

        searchBtn = createStyledButton("جستجو");
        searchBtn.setPadding(34, 22, 34, 22);

        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        LinearLayout.LayoutParams searchBtnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        searchBtnLp.setMargins(14, 0, 0, 0);

        searchRow.addView(searchInput, inputLp);
        searchRow.addView(searchBtn, searchBtnLp);

        stickySearchBar.addView(searchRow, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));

        FrameLayout.LayoutParams stickyParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);

        screenContainer.addView(mainColumn, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        screenContainer.addView(stickySearchBar, stickyParams);

        setContentView(screenContainer);

        rebuildDivanList("");
        applyTheme();
        updateTopBarState();

        themeIconBtn.setOnClickListener(v -> {
            isDarkMode = !isDarkMode;
            prefs.edit().putBoolean(KEY_DARK_MODE, isDarkMode).apply();
            applyTheme();
            updateTopBarState();
        });

        settingsIconBtn.setOnClickListener(v -> {
            showSection(settingsSection);
            scrollTop();
        });

        backIconBtn.setOnClickListener(v -> handleBackNavigation());

        startBtn.setOnClickListener(v -> {
            readingFromDivan = false;
            showSection(falSection);
            renderRandomGhazal();
            scrollTop();
        });

        openDivanWelcomeBtn.setOnClickListener(v -> {
            readingFromDivan = false;
            showSection(divanSection);
            resetDivanScroll();
        });

        openDivanBtn.setOnClickListener(v -> {
            readingFromDivan = false;
            showSection(divanSection);
            resetDivanScroll();
        });

        prevGhazalBtn.setOnClickListener(v -> renderPreviousGhazal());
        nextGhazalBtn.setOnClickListener(v -> renderNextGhazal());

        randomFalBtn.setOnClickListener(v -> {
            readingFromDivan = false;
            updateFalActionsVisibility();
            renderRandomGhazal();
            scrollTop();
        });

        searchBtn.setOnClickListener(v -> triggerDivanSearch());
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                triggerDivanSearch();
                return true;
            }
            return false;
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

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (welcomeSection.getVisibility() == View.VISIBLE) {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                } else {
                    handleBackNavigation();
                }
            }
        });
    }

    private void triggerDivanSearch() {
        String query = searchInput.getText() != null ? searchInput.getText().toString().trim() : "";
        activeSearchQuery = query;
        rebuildDivanList(activeSearchQuery);
        applyListItemThemes();
        resetDivanScroll();
        hideKeyboard();
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null && searchInput != null) {
            imm.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
        }
    }

    private void handleBackNavigation() {
        hideKeyboard();
        if (settingsSection.getVisibility() == View.VISIBLE) {
            showSection(welcomeSection);
            scrollTop();
        } else if (divanSection.getVisibility() == View.VISIBLE) {
            activeSearchQuery = "";
            searchInput.setText("");
            rebuildDivanList("");
            applyListItemThemes();
            resetDivanScroll();
            showSection(welcomeSection);
            scrollTop();
        } else if (falSection.getVisibility() == View.VISIBLE) {
            if (readingFromDivan) {
                readingFromDivan = false;
                showSection(divanSection);
                scrollToDivanSavedPosition();
            } else {
                resetDivanScroll();
                showSection(welcomeSection);
                scrollTop();
            }
        }
    }

    private void showSection(View target) {
        welcomeSection.setVisibility(target == welcomeSection ? View.VISIBLE : View.GONE);
        falSection.setVisibility(target == falSection ? View.VISIBLE : View.GONE);
        divanSection.setVisibility(target == divanSection ? View.VISIBLE : View.GONE);
        settingsSection.setVisibility(target == settingsSection ? View.VISIBLE : View.GONE);
        stickySearchBar.setVisibility(target == divanSection ? View.VISIBLE : View.GONE);
        updateFalActionsVisibility();
        updateTopBarState();
    }

    private void updateFalActionsVisibility() {
        boolean isFalScreen = falSection.getVisibility() == View.VISIBLE;
        rowNav.setVisibility(isFalScreen && readingFromDivan ? View.VISIBLE : View.GONE);
        rowDivan.setVisibility(isFalScreen && readingFromDivan ? View.VISIBLE : View.GONE);
        rowFal.setVisibility(isFalScreen && !readingFromDivan ? View.VISIBLE : View.GONE);
    }

    private void updateTopBarState() {
        if (settingsSection.getVisibility() == View.VISIBLE) {
            topSectionLabel.setText("تنظیمات رنگ");
            backIconBtn.setVisibility(View.VISIBLE);
            settingsIconBtn.setVisibility(View.INVISIBLE);
            themeIconBtn.setVisibility(View.INVISIBLE);
        } else if (divanSection.getVisibility() == View.VISIBLE) {
            topSectionLabel.setText("دیوان حافظ");
            backIconBtn.setVisibility(View.VISIBLE);
            settingsIconBtn.setVisibility(View.INVISIBLE);
            themeIconBtn.setVisibility(View.INVISIBLE);
        } else if (falSection.getVisibility() == View.VISIBLE) {
            topSectionLabel.setText("");
            backIconBtn.setVisibility(View.VISIBLE);
            settingsIconBtn.setVisibility(View.INVISIBLE);
            themeIconBtn.setVisibility(View.INVISIBLE);
        } else {
            topSectionLabel.setText("");
            backIconBtn.setVisibility(View.INVISIBLE);
            themeIconBtn.setVisibility(View.VISIBLE);
            settingsIconBtn.setVisibility(View.VISIBLE);
        }
    }

    private void scrollTop() {
        scrollView.post(() -> scrollView.scrollTo(0, 0));
    }

    private void resetDivanScroll() {
        savedDivanScrollY = 0;
        scrollTop();
    }

    private void scrollToDivanSavedPosition() {
        final int targetY = savedDivanScrollY;
        scrollView.post(() -> scrollView.scrollTo(0, targetY));
    }

    private TextView createIconBadge(String symbol) {
        TextView badge = new TextView(this);
        badge.setText(symbol);
        badge.setTextSize(18f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setGravity(Gravity.CENTER);
        badge.setMinWidth(96);
        badge.setMinHeight(96);
        badge.setPadding(20, 14, 20, 14);
        return badge;
    }

    private LinearLayout.LayoutParams fullWidthParams(int topMargin) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, topMargin, 0, 0);
        return p;
    }

    private LinearLayout.LayoutParams halfParams(int top, int left, int right, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        p.setMargins(left, top, right, bottom);
        return p;
    }

    private String normalizePersianText(String raw) {
        return raw.toLowerCase()
                .replace('ي', 'ی')
                .replace('ك', 'ک')
                .replace('ة', 'ه')
                .replace('ۀ', 'ه')
                .replace('\u200C', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }

    private String normalizeSearchQuery(String raw) {
        return normalizePersianText(raw)
                .replace("غزل", " ")
                .replace("شماره", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private String formatDivanRowTitle(GhazalItem item) {
        String cleanTitle = item.title != null ? item.title.trim() : "";
        if (cleanTitle.isEmpty()) {
            cleanTitle = "غزل شماره " + (item.index + 1);
        }
        return (item.index + 1) + " - " + cleanTitle;
    }

    private void rebuildDivanList(String query) {
        divanListContainer.removeAllViews();

        if (ghazals.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("غزلی در فایل JSON یافت نشد.");
            empty.setTextSize(15f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(24, 40, 24, 40);
            divanListContainer.addView(empty);
            return;
        }

        String q = normalizeSearchQuery(query);
        boolean isNumericQuery = !q.isEmpty() && q.matches("\\d+");
        int shown = 0;

        for (GhazalItem item : ghazals) {
            String titleNorm = normalizePersianText(item.title);
            String numberByIndex = String.valueOf(item.index + 1);
            String numberById = String.valueOf(item.id);

            boolean matches;
            if (q.isEmpty()) {
                matches = true;
            } else if (isNumericQuery) {
                matches = numberByIndex.equals(q) || numberById.equals(q);
            } else {
                matches = titleNorm.contains(q);
            }

            if (!matches) continue;

            TextView row = new TextView(this);
            row.setText(formatDivanRowTitle(item));
            row.setTextSize(16f);
            row.setTextDirection(View.TEXT_DIRECTION_RTL);
            row.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            row.setPadding(28, 26, 28, 26);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 12);

            row.setOnClickListener(v -> {
                savedDivanScrollY = scrollView.getScrollY();
                readingFromDivan = true;
                renderGhazalAt(item.index);
                showSection(falSection);
                scrollTop();
            });

            divanListContainer.addView(row, lp);
            shown++;
        }

        if (shown == 0) {
            TextView noMatch = new TextView(this);
            noMatch.setText("غزلی با این نام یا شماره پیدا نشد.");
            noMatch.setTextSize(15f);
            noMatch.setGravity(Gravity.CENTER);
            noMatch.setPadding(24, 40, 24, 40);
            divanListContainer.addView(noMatch);
        }
    }

    private void applyListItemThemes() {
        int cardColor = isDarkMode ? Color.parseColor("#1F1A17") : Color.parseColor("#FFFDF9");
        int strokeColor = isDarkMode ? Color.parseColor("#3D3229") : Color.parseColor("#D9C8B2");
        int bodyText = isDarkMode ? Color.parseColor("#EDE3D5") : Color.parseColor("#1E1813");

        for (int i = 0; i < divanListContainer.getChildCount(); i++) {
            View child = divanListContainer.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                tv.setTextColor(bodyText);
                tv.setBackground(createCardDrawable(cardColor, strokeColor));
            }
        }
    }

    private int darkenColor(int color, float factor) {
        int a = Color.alpha(color);
        int r = Math.round(Color.red(color) * factor);
        int g = Math.round(Color.green(color) * factor);
        int b = Math.round(Color.blue(color) * factor);
        return Color.argb(a, Math.min(r, 255), Math.min(g, 255), Math.min(b, 255));
    }

    private void applyTheme() {
        int bgColor = isDarkMode ? Color.parseColor("#14110F") : Color.parseColor("#F5EFE6");
        int barBgColor = isDarkMode ? Color.parseColor("#191512") : Color.parseColor("#EFE7DC");
        int cardColor = isDarkMode ? Color.parseColor("#1F1A17") : Color.parseColor("#FFFDF9");
        int strokeColor = isDarkMode ? Color.parseColor("#3D3229") : Color.parseColor("#D9C8B2");
        int primaryText = isDarkMode ? Color.parseColor("#F3E9DC") : Color.parseColor("#2A1E14");
        int secondaryText = isDarkMode ? Color.parseColor("#B8A592") : Color.parseColor("#6E5A47");
        int accentText = isDarkMode ? Color.parseColor("#E3A869") : Color.parseColor("#7A4922");
        int bodyText = isDarkMode ? Color.parseColor("#EDE3D5") : Color.parseColor("#1E1813");
        int hintColor = isDarkMode ? Color.parseColor("#8E7B68") : Color.parseColor("#8A735C");

        String[] palette = COLOR_PALETTES[paletteIndex];
        int basePrimary = Color.parseColor(palette[1]);
        int baseSecondary = Color.parseColor(palette[2]);

        int primaryBtnBg = isDarkMode ? darkenColor(basePrimary, 0.58f) : basePrimary;
        int secondaryBtnBg = isDarkMode ? darkenColor(basePrimary, 0.34f) : baseSecondary;
        int primaryBtnText = (paletteIndex == 4 && !isDarkMode)
                ? Color.parseColor("#2A1E14") : Color.WHITE;
        int secondaryBtnText = isDarkMode ? Color.parseColor("#F3E9DC") : Color.parseColor(palette[3]);

        screenContainer.setBackgroundColor(bgColor);
        topBar.setBackgroundColor(barBgColor);
        stickySearchBar.setBackgroundColor(barBgColor);

        topSectionLabel.setTextColor(secondaryText);
        themeIconBtn.setText(isDarkMode ? "☀" : "☾");
        themeIconBtn.setTextColor(accentText);
        themeIconBtn.setBackground(createCircleBadgeDrawable(cardColor, strokeColor));

        settingsIconBtn.setTextColor(primaryText);
        settingsIconBtn.setBackground(createCircleBadgeDrawable(cardColor, strokeColor));

        backIconBtn.setTextColor(primaryText);
        backIconBtn.setBackground(createCircleBadgeDrawable(cardColor, strokeColor));

        welcomeSection.setBackground(createCardDrawable(cardColor, strokeColor));
        welcomeSubtitle.setTextColor(secondaryText);

        card.setBackground(createCardDrawable(cardColor, strokeColor));
        poemTitle.setTextColor(accentText);
        poemBody.setTextColor(bodyText);

        divanTitle.setTextColor(primaryText);
        searchInput.setTextColor(primaryText);
        searchInput.setHintTextColor(hintColor);
        searchInput.setBackground(createCardDrawable(cardColor, strokeColor));
        styleButton(searchBtn, primaryBtnBg, primaryBtnText);

        settingsSection.setBackground(createCardDrawable(cardColor, strokeColor));
        settingsTitle.setTextColor(primaryText);

        for (int i = 0; i < paletteButtons.length; i++) {
            int pBase = Color.parseColor(COLOR_PALETTES[i][1]);
            int pBg = isDarkMode ? darkenColor(pBase, 0.58f) : pBase;
            int pText = (i == 4 && !isDarkMode) ? Color.parseColor("#2A1E14") : Color.WHITE;
            String label = (i == paletteIndex ? "✓ " : "") + COLOR_PALETTES[i][0];
            paletteButtons[i].setText(label);
            styleButton(paletteButtons[i], pBg, pText);
        }

        applyListItemThemes();

        styleButton(startBtn, primaryBtnBg, primaryBtnText);
        styleButton(randomFalBtn, primaryBtnBg, primaryBtnText);
        styleCircleButton(prevGhazalBtn, secondaryBtnBg, secondaryBtnText);
        styleCircleButton(nextGhazalBtn, secondaryBtnBg, secondaryBtnText);
        styleButton(openDivanWelcomeBtn, secondaryBtnBg, secondaryBtnText);
        styleButton(openDivanBtn, secondaryBtnBg, secondaryBtnText);
        styleButton(copyBtn, secondaryBtnBg, secondaryBtnText);
        styleButton(shareBtn, secondaryBtnBg, secondaryBtnText);
    }

    private GradientDrawable createCircleBadgeDrawable(int bgColor, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(bgColor);
        drawable.setStroke(2, strokeColor);
        return drawable;
    }

    private GradientDrawable createCardDrawable(int bgColor, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(bgColor);
        drawable.setCornerRadius(28f);
        drawable.setStroke(2, strokeColor);
        return drawable;
    }

    private void disableButtonShadow(Button btn) {
        btn.setStateListAnimator(null);
        btn.setElevation(0f);
        btn.setTranslationZ(0f);
    }

    private Button createStyledButton(String text) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextSize(15f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setAllCaps(false);
        btn.setPadding(24, 24, 24, 24);
        disableButtonShadow(btn);
        return btn;
    }

    private Button createCircleNavButton(String text) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextSize(18f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setAllCaps(false);
        btn.setPadding(0, 0, 0, 0);
        disableButtonShadow(btn);
        return btn;
    }

    private void styleButton(Button btn, int bgColor, int textColor) {
        btn.setTextColor(textColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(24f);
        btn.setBackground(bg);
        disableButtonShadow(btn);
    }

    private void styleCircleButton(Button btn, int bgColor, int textColor) {
        btn.setTextColor(textColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(bgColor);
        btn.setBackground(bg);
        disableButtonShadow(btn);
    }

    private void loadGhazalsFromAssets() {
        ghazals.clear();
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

            JSONArray arr;
            if (raw.startsWith("{")) {
                JSONObject rootObj = new JSONObject(raw);
                JSONArray poems = rootObj.optJSONArray("Poems");
                arr = new JSONArray();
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
                        arr.put(item);
                    }
                }
            } else {
                arr = new JSONArray(raw);
            }

            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                int id = obj.optInt("id", i + 1);
                String title = obj.optString("title", "غزل شماره " + (i + 1));
                String text = obj.optString("text", "")
                        .replace("\r\n", "\n")
                        .replace("\r", "\n")
                        .trim();
                ghazals.add(new GhazalItem(i, id, title, text));
            }
        } catch (Exception ignored) {
            ghazals.clear();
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
        if (ghazals.isEmpty()) {
            poemTitle.setText("خطا در بارگذاری");
            poemBody.setText("فایل hafez_full.json یا hafez_ghazals.json در پوشه assets یافت نشد یا ساختار آن معتبر نیست.");
            currentShareText = "";
            return;
        }

        int idx = random.nextInt(ghazals.size());
        if (ghazals.size() > 1 && idx == lastIndex) {
            idx = (idx + 1) % ghazals.size();
        }
        renderGhazalAt(idx);
    }

    private void renderPreviousGhazal() {
        if (ghazals.isEmpty()) return;
        int current = lastIndex >= 0 ? lastIndex : 0;
        int prev = (current - 1 + ghazals.size()) % ghazals.size();
        renderGhazalAt(prev);
    }

    private void renderNextGhazal() {
        if (ghazals.isEmpty()) return;
        int current = lastIndex >= 0 ? lastIndex : 0;
        int next = (current + 1) % ghazals.size();
        renderGhazalAt(next);
    }

    private void renderGhazalAt(int idx) {
        if (idx < 0 || idx >= ghazals.size()) return;
        lastIndex = idx;
        GhazalItem item = ghazals.get(idx);
        poemTitle.setText(item.title);
        poemBody.setText(item.text);
        currentShareText = item.title + "\n\n" + item.text;
    }
}
