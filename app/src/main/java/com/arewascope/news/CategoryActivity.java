package com.arewascope.news;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

public class CategoryActivity extends Activity {
    private LinearLayout content;
    private int categoryId;
    private String categoryName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        categoryId = getIntent().getIntExtra("category_id", 0);
        categoryName = getIntent().getStringExtra("category_name");
        buildLayout();
        loadPosts();
    }

    private void buildLayout() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(245,246,248));
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        bar.setBackgroundColor(Color.WHITE);
        TextView back = Ui.button(this, "Back", Color.rgb(255,81,0), Color.WHITE);
        back.setOnClickListener(v -> finish());
        bar.addView(back);
        TextView title = Ui.text(this, categoryName == null ? "Category" : categoryName, 20, Color.rgb(32,33,36), Typeface.BOLD);
        title.setPadding(Ui.dp(this, 12), 0, 0, 0);
        bar.addView(title);
        root.addView(bar);
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(root);
    }

    private void loadPosts() {
        content.addView(Ui.sectionTitle(this, "Loading..."));
        new Thread(() -> {
            try {
                JSONObject json = ApiClient.getJson("posts?category=" + categoryId + "&page=1&per_page=20");
                runOnUiThread(() -> {
                    content.removeAllViews();
                    content.addView(Ui.sectionTitle(this, categoryName));
                    Ui.addPosts(this, content, json.optJSONArray("posts"), true);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    content.removeAllViews();
                    content.addView(Ui.sectionTitle(this, "Could not load category"));
                });
            }
        }).start();
    }
}
