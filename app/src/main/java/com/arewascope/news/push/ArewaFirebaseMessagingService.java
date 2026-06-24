package com.arewascope.news.push;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.arewascope.news.ApiClient;
import com.arewascope.news.ArticleActivity;
import com.arewascope.news.MainActivity;
import com.arewascope.news.R;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import org.json.JSONObject;

public class ArewaFirebaseMessagingService extends FirebaseMessagingService {
    private static final String CHANNEL_ID = "arewa_scope_news";

    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        try {
            JSONObject body = new JSONObject();
            body.put("token", token);
            body.put("platform", "android");
            body.put("app_version", "1.0.0");
            body.put("topic", "news");
            new Thread(() -> { try { ApiClient.postJson("register-device", body); } catch (Exception ignored) {} }).start();
        } catch (Exception ignored) {}
    }

    @Override
    public void onMessageReceived(RemoteMessage message) {
        super.onMessageReceived(message);
        String title = "Arewa Scope";
        String body = "New update available";
        if (message.getNotification() != null) {
            if (message.getNotification().getTitle() != null) title = message.getNotification().getTitle();
            if (message.getNotification().getBody() != null) body = message.getNotification().getBody();
        }
        String postId = message.getData().get("post_id");
        showNotification(title, body, postId);
    }

    private void showNotification(String title, String body, String postId) {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Arewa Scope News", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        Intent intent;
        if (postId != null && !postId.isEmpty()) {
            intent = new Intent(this, ArticleActivity.class);
            try { intent.putExtra("post_id", Integer.parseInt(postId)); } catch (Exception ignored) {}
        } else {
            intent = new Intent(this, MainActivity.class);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 201, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? new Notification.Builder(this, CHANNEL_ID) : new Notification.Builder(this);
        builder.setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setStyle(new Notification.BigTextStyle().bigText(body));
        manager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
