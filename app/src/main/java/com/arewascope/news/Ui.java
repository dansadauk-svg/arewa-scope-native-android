package com.arewascope.news;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

public class Ui {
    public static int dp(Activity a, int value) {
        return (int) (value * a.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static TextView text(Activity a, String value, int sp, int color, int style) {
        TextView tv = new TextView(a);
        tv.setText(value == null ? "" : value);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        tv.setTypeface(Typeface.DEFAULT, style);
        tv.setLineSpacing(0, 1.15f);
        return tv;
    }

    public static TextView button(Activity a, String value, int bg, int color) {
        TextView tv = text(a, value, 14, color, Typeface.BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setBackgroundColor(bg);
        tv.setPadding(dp(a, 12), dp(a, 9), dp(a, 12), dp(a, 9));
        return tv;
    }

    public static String imageUrl(JSONObject post) {
        JSONObject img = post.optJSONObject("featured_image");
        if (img == null) return "";
        String large = img.optString("large", "");
        if (!large.isEmpty()) return large;
        String medium = img.optString("medium", "");
        if (!medium.isEmpty()) return medium;
        String full = img.optString("full", "");
        if (!full.isEmpty()) return full;
        return img.optString("thumbnail", "");
    }

    public static String categoryName(JSONObject post) {
        JSONArray cats = post.optJSONArray("categories");
        if (cats != null && cats.length() > 0) {
            JSONObject first = cats.optJSONObject(0);
            if (first != null) return first.optString("name", "News");
        }
        return "News";
    }

    public static View postCard(final Activity activity, final JSONObject post, boolean large) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.rect_white_border);
        int pad = dp(activity, 10);
        card.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cp.setMargins(dp(activity, 10), dp(activity, 6), dp(activity, 10), dp(activity, 8));
        card.setLayoutParams(cp);

        ImageView image = new ImageView(activity);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(activity, large ? 210 : 150));
        image.setLayoutParams(ip);
        ImageLoader.load(activity, imageUrl(post), image);
        card.addView(image);

        TextView cat = text(activity, categoryName(post).toUpperCase(), 11, Color.rgb(255,81,0), Typeface.BOLD);
        cat.setPadding(0, dp(activity, 8), 0, dp(activity, 2));
        card.addView(cat);

        TextView title = text(activity, post.optString("title"), large ? 21 : 17, Color.rgb(32,33,36), Typeface.BOLD);
        title.setMaxLines(large ? 3 : 2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(title);

        TextView excerpt = text(activity, post.optString("excerpt"), 14, Color.rgb(88, 88, 88), Typeface.NORMAL);
        excerpt.setPadding(0, dp(activity, 5), 0, 0);
        excerpt.setMaxLines(large ? 3 : 2);
        excerpt.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(excerpt);

        card.setOnClickListener(v -> {
            Intent i = new Intent(activity, ArticleActivity.class);
            i.putExtra("post_id", post.optInt("id"));
            i.putExtra("title", post.optString("title"));
            activity.startActivity(i);
        });
        return card;
    }

    public static void addPosts(Activity activity, LinearLayout parent, JSONArray posts, boolean firstLarge) {
        if (posts == null || posts.length() == 0) return;
        for (int i = 0; i < posts.length(); i++) {
            JSONObject post = posts.optJSONObject(i);
            if (post != null) parent.addView(postCard(activity, post, firstLarge && i == 0));
        }
    }

    public static TextView sectionTitle(Activity activity, String title) {
        TextView tv = text(activity, title, 20, Color.rgb(32,33,36), Typeface.BOLD);
        tv.setPadding(dp(activity, 12), dp(activity, 18), dp(activity, 12), dp(activity, 8));
        return tv;
    }
}
