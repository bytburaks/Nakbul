package com.bytburak.nakbul;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public final class FirestoreNotificationManager {

    private static final String COLLECTION = "notifications";
    private static final String CHANNEL_ID = "nakbul_offer_notifications";
    private static final String PERIODIC_WORK = "nakbul_firestore_notification_check";
    private static final String TAG = "NakbulNotifications";
    private static ListenerRegistration listenerRegistration;
    private static String listeningUserId;

    private FirestoreNotificationManager() { }

    public static Task<Void> create(
            String notificationId,
            String recipientId,
            String senderId,
            String offerId,
            String loadId,
            String type,
            String title,
            String body
    ) {
        Map<String, Object> data = new HashMap<>();
        data.put("recipientId", recipientId);
        data.put("senderId", senderId);
        data.put("offerId", offerId);
        data.put("loadId", loadId);
        data.put("type", type);
        data.put("title", title);
        data.put("body", body);
        data.put("delivered", false);
        data.put("read", false);
        data.put("createdAt", FieldValue.serverTimestamp());

        Task<Void> task = FirebaseFirestore.getInstance()
                .collection(COLLECTION)
                .document(notificationId + "_" + System.currentTimeMillis())
                .set(data);
        task.addOnFailureListener(error ->
                Log.e(TAG, "Bildirim belgesi oluşturulamadı", error));
        return task;
    }

    public static synchronized void start(Context context) {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            stop();
            return;
        }

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (listenerRegistration != null && userId.equals(listeningUserId)) {
            return;
        }

        stop();
        Context applicationContext = context.getApplicationContext();
        listeningUserId = userId;
        listenerRegistration = FirebaseFirestore.getInstance()
                .collection(COLLECTION)
                .whereEqualTo("recipientId", userId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Bildirim dinleyicisi çalışmadı", error);
                        return;
                    }
                    if (snapshot == null) {
                        return;
                    }
                    for (DocumentChange change : snapshot.getDocumentChanges()) {
                        if (change.getType() == DocumentChange.Type.ADDED
                                || change.getType() == DocumentChange.Type.MODIFIED) {
                            deliver(applicationContext, change.getDocument());
                        }
                    }
                });
    }

    public static synchronized void stop() {
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
        listeningUserId = null;
    }

    public static void scheduleBackgroundChecks(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                NotificationCheckWorker.class,
                15,
                TimeUnit.MINUTES
        ).setConstraints(constraints).build();

        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniquePeriodicWork(
                        PERIODIC_WORK,
                        ExistingPeriodicWorkPolicy.UPDATE,
                        request
                );
    }

    static void deliver(Context context, DocumentSnapshot document) {
        if (Boolean.TRUE.equals(document.getBoolean("delivered"))) {
            return;
        }

        if (!showLocalNotification(context, document)) {
            return;
        }
        Map<String, Object> update = new HashMap<>();
        update.put("delivered", true);
        update.put("deliveredAt", FieldValue.serverTimestamp());
        document.getReference().update(update)
                .addOnFailureListener(error ->
                        Log.e(TAG, "Bildirim teslim bilgisi güncellenemedi", error));
    }

    private static boolean showLocalNotification(Context context, DocumentSnapshot document) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ActivityCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(new NotificationChannel(
                    CHANNEL_ID,
                    "Teklif bildirimleri",
                    NotificationManager.IMPORTANCE_HIGH
            ));
        }

        String type = document.getString("type");
        Class<?> target = "new_offer".equals(type)
                ? OwnerOffersActivity.class
                : DriverOffersActivity.class;
        Intent intent = new Intent(context, target)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                document.getId().hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String title = document.getString("title");
        String body = document.getString("body");
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notifications)
                .setContentTitle(title == null ? "Nakbul" : title)
                .setContentText(body == null ? "Teklif durumunuz güncellendi." : body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);
        manager.notify(document.getId().hashCode(), builder.build());
        Toast.makeText(
                context,
                title == null ? "Yeni bildiriminiz var." : title,
                Toast.LENGTH_SHORT
        ).show();
        return true;
    }
}
