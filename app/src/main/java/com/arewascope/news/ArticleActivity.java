package com.arewascope.news;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Html;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

public class ArticleActivity extends Activity {
    private LinearLayout content;
    private FrameLayout adContainer;
    private int postId;
    private JSONObject currentPost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        postId = getIntent().getIntExtra("post_id", 0);
        buildLayout();
        loadArticle();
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
        TextView share = Ui.button(this, "Share", Color.rgb(0,155,143), Color.WHITE);
        share.setOnClickListener(v -> sharePost());
        bar.addView(back);
        LinearLayout.LayoutParams spacer = new LinearLayout.LayoutParams(0, 1, 1);
        bar.addView(new TextView(this), spacer);
        bar.addView(share);
        root.addView(bar);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        adContainer = new FrameLayout(this);
        root.addView(adContainer);
        setContentView(root);
    }

    private void loadArticle() {
        content.addView(Ui.sectionTitle(this, "Loading article..."));
        new Thread(() -> {
            try {
                JSONObject article = ApiClient.getJson("post/" + postId);
                JSONObject settings = ApiClient.getJson("settings");
                runOnUiThread(() -> render(article, settings));
            } catch (Exception e) {
                runOnUiThread(() -> {
                    content.removeAllViews();
                    content.addView(Ui.sectionTitle(this, "Could not load article"));
                });
            }
        }).start();
    }

    private void render(JSONObject article, JSONObject settings) {
        content.removeAllViews();
        currentPost = article.optJSONObject("post");
        if (currentPost == null) return;

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        content.addView(image, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 240)));
        ImageLoader.load(this, Ui.imageUrl(currentPost), image);

        TextView cat = Ui.text(this, Ui.categoryName(currentPost).toUpperCase(), 12, Color.rgb(255,81,0), Typeface.BOLD);
        cat.setPadding(Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12), 0);
        content.addView(cat);

        TextView title = Ui.text(this, currentPost.optString("title"), 25, Color.rgb(32,33,36), Typeface.BOLD);
        title.setPadding(Ui.dp(this, 12), Ui.dp(this, 8), Ui.dp(this, 12), Ui.dp(this, 6));
        content.addView(title);

        JSONObject author = currentPost.optJSONObject("author");
        String authorName = author == null ? "Arewa Scope" : author.optString("name", "Arewa Scope");
        String meta = "By " + authorName + " • " + currentPost.optInt("reading_time_minutes", 1) + " min read";
        TextView details = Ui.text(this, meta, 13, Color.rgb(107,114,128), Typeface.NORMAL);
        details.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 12));
        content.addView(details);

        TextView body = Ui.text(this, "", 17, Color.rgb(32,33,36), Typeface.NORMAL);
        body.setPadding(Ui.dp(this, 12), Ui.dp(this, 6), Ui.dp(this, 12), Ui.dp(this, 20));
        String html = currentPost.optString("content_html", currentPost.optString("content_text", ""));
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            body.setText(Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY));
        } else {
            body.setText(Html.fromHtml(html));
        }
        content.addView(body);

        content.addView(Ui.sectionTitle(this, "Related News"));
        Ui.addPosts(this, content, article.optJSONArray("related"), false);

        try {
            JSONObject admob = settings.optJSONObject("admob");
            if (admob != null && admob.optBoolean("enabled", false)) {
                AdHelper.showBanner(this, adContainer, admob.optString("banner_id", ""));
            }
        } catch (Exception ignored) {}
    }

    private void sharePost() {
        if (currentPost == null) return;
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_SUBJECT, currentPost.optString("title"));
        share.putExtra(Intent.EXTRA_TEXT, currentPost.optString("title") + "\n" + currentPost.optString("link"));
        startActivity(Intent.createChooser(share, "Share news"));
    }
}
