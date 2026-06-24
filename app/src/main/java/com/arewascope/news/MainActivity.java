package com.arewascope.news;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private LinearLayout content;
    private LinearLayout categoriesRow;
    private FrameLayout adContainer;
    private EditText searchBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestNotificationPermission();
        AdHelper.init(this);
        buildLayout();
        loadData();
    }

    private void buildLayout() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(245, 246, 248));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 8));
        header.setBackgroundColor(Color.WHITE);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.brand_logo);
        logo.setAdjustViewBounds(true);
        header.addView(logo, new LinearLayout.LayoutParams(Ui.dp(this, 210), Ui.dp(this, 70)));

        TextView refresh = Ui.button(this, "Refresh", Color.rgb(255,81,0), Color.WHITE);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, 1, 1);
        header.addView(new View(this), rp);
        header.addView(refresh);
        refresh.setOnClickListener(v -> loadData());
        root.addView(header);

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
        searchRow.setBackgroundColor(Color.WHITE);
        searchBox = new EditText(this);
        searchBox.setSingleLine(true);
        searchBox.setHint("Search Arewa Scope news...");
        searchBox.setTextSize(14);
        searchBox.setBackgroundResource(R.drawable.rect_white_border);
        searchBox.setPadding(Ui.dp(this, 10), 0, Ui.dp(this, 10), 0);
        searchRow.addView(searchBox, new LinearLayout.LayoutParams(0, Ui.dp(this, 45), 1));
        TextView searchBtn = Ui.button(this, "Search", Color.rgb(0,155,143), Color.WHITE);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 45));
        sp.setMargins(Ui.dp(this, 8), 0, 0, 0);
        searchRow.addView(searchBtn, sp);
        searchBtn.setOnClickListener(v -> {
            String q = searchBox.getText().toString().trim();
            if (!q.isEmpty()) {
                Intent i = new Intent(this, SearchActivity.class);
                i.putExtra("query", q);
                startActivity(i);
            }
        });
        root.addView(searchRow);

        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        categoriesRow = new LinearLayout(this);
        categoriesRow.setOrientation(LinearLayout.HORIZONTAL);
        categoriesRow.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
        hsv.addView(categoriesRow);
        root.addView(hsv);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        adContainer = new FrameLayout(this);
        root.addView(adContainer, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        setContentView(root);
    }

    private void loadData() {
        content.removeAllViews();
        content.addView(Ui.sectionTitle(this, "Loading latest news..."));
        new Thread(() -> {
            try {
                JSONObject settings = ApiClient.getJson("settings");
                JSONObject home = ApiClient.getJson("home?per_page=10&section_limit=5&category_limit=10");
                runOnUiThread(() -> render(settings, home));
            } catch (Exception e) {
                runOnUiThread(() -> showError(e.getMessage()));
            }
        }).start();
    }

    private void render(JSONObject settings, JSONObject home) {
        content.removeAllViews();
        categoriesRow.removeAllViews();
        setupNotifications(settings);
        setupAds(settings);

        JSONArray categories = home.optJSONArray("categories");
        if (categories != null) {
            for (int i = 0; i < categories.length(); i++) {
                JSONObject cat = categories.optJSONObject(i);
                if (cat == null) continue;
                TextView chip = Ui.button(this, cat.optString("name"), Color.rgb(255,81,0), Color.WHITE);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 40));
                lp.setMargins(0, 0, Ui.dp(this, 8), 0);
                categoriesRow.addView(chip, lp);
                chip.setOnClickListener(v -> {
                    Intent intent = new Intent(this, CategoryActivity.class);
                    intent.putExtra("category_id", cat.optInt("id"));
                    intent.putExtra("category_name", cat.optString("name"));
                    startActivity(intent);
                });
            }
        }

        JSONArray featured = home.optJSONArray("featured");
        if (featured != null && featured.length() > 0) {
            content.addView(Ui.sectionTitle(this, "Top Story"));
            Ui.addPosts(this, content, featured, true);
        }

        JSONArray latest = home.optJSONArray("latest");
        content.addView(Ui.sectionTitle(this, "Latest News"));
        Ui.addPosts(this, content, latest, true);

        JSONArray sections = home.optJSONArray("sections");
        if (sections != null) {
            for (int i = 0; i < sections.length(); i++) {
                JSONObject section = sections.optJSONObject(i);
                if (section == null) continue;
                JSONObject cat = section.optJSONObject("category");
                content.addView(Ui.sectionTitle(this, cat == null ? "More News" : cat.optString("name")));
                Ui.addPosts(this, content, section.optJSONArray("posts"), false);
            }
        }
    }

    private void setupAds(JSONObject settings) {
        try {
            JSONObject admob = settings.optJSONObject("admob");
            if (admob != null && admob.optBoolean("enabled", false)) {
                String bannerId = admob.optString("banner_id", "");
                AdHelper.showBanner(this, adContainer, bannerId);
            } else {
                adContainer.setVisibility(View.GONE);
            }
        } catch (Exception ignored) { adContainer.setVisibility(View.GONE); }
    }

    private void setupNotifications(JSONObject settings) {
        try {
            JSONObject notifications = settings.optJSONObject("notifications");
            String topic = notifications == null ? "news" : notifications.optString("topic", "news");
            FirebaseMessaging.getInstance().subscribeToTopic(topic);
            FirebaseMessaging.getInstance().getToken().addOnSuccessListener(token -> {
                try {
                    JSONObject body = new JSONObject();
                    body.put("token", token);
                    body.put("platform", "android");
                    body.put("app_version", "1.0.0");
                    body.put("topic", topic);
                    new Thread(() -> { try { ApiClient.postJson("register-device", body); } catch (Exception ignored) {} }).start();
                } catch (Exception ignored) {}
            });
        } catch (Exception ignored) {}
    }

    private void showError(String error) {
        content.removeAllViews();
        TextView title = Ui.text(this, "Could not load news", 20, Color.rgb(32,33,36), Typeface.BOLD);
        title.setPadding(Ui.dp(this, 12), Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 6));
        content.addView(title);
        TextView msg = Ui.text(this, error == null ? "Check internet connection and API settings." : error, 14, Color.rgb(90,90,90), Typeface.NORMAL);
        msg.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 12));
        content.addView(msg);
        TextView retry = Ui.button(this, "Try again", Color.rgb(255,81,0), Color.WHITE);
        retry.setOnClickListener(v -> loadData());
        content.addView(retry);
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 11);
        }
    }
}
