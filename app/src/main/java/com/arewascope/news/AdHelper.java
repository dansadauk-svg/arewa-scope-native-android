package com.arewascope.news;

import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;

public class AdHelper {
    public static final String TEST_BANNER = "ca-app-pub-3940256099942544/6300978111";

    public static void init(Activity activity) {
        try {
            MobileAds.initialize(activity, initializationStatus -> {});
        } catch (Exception ignored) {}
    }

    public static void showBanner(Activity activity, FrameLayout container, String adUnitId) {
        if (container == null) return;
        container.removeAllViews();
        try {
            AdView adView = new AdView(activity);
            adView.setAdSize(AdSize.BANNER);
            adView.setAdUnitId((adUnitId == null || adUnitId.trim().isEmpty()) ? TEST_BANNER : adUnitId.trim());
            container.addView(adView, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
            adView.loadAd(new AdRequest.Builder().build());
            container.setVisibility(View.VISIBLE);
        } catch (Exception e) {
            container.setVisibility(View.GONE);
        }
    }
}
