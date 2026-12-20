package com.bytburak.nakbul;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.SetOptions;
import java.util.HashMap;
import java.util.Map;

public class DriverLocationService extends Service implements LocationListener {
    public static final String EXTRA_LOAD_ID = "tracking_load_id";
    public static final String ACTION_STOP = "com.bytburak.nakbul.STOP_LOCATION_TRACKING";
    private static final String CHANNEL_ID = "active_transport_location";
    private static final int NOTIFICATION_ID = 4102;
    private static final long LOCATION_INTERVAL_MS = 5 * 60 * 1000L;
    private static final long HISTORY_INTERVAL_MS = 10 * 60 * 1000L;
    private static final float PICKUP_RADIUS_METERS = 500f;
    private LocationManager locationManager;
    private FirebaseFirestore db;
    private String loadId;
    private String driverId;
    private long lastUploadAt;
    private long lastHistoryAt;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private String ownerId;
    private boolean pickupEntered;
    private boolean pickupPassedAlerted;

    @Override public void onCreate() {
        super.onCreate();
        db = FirebaseFirestore.getInstance();
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        createNotificationChannel();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            String requestedLoadId = intent.getStringExtra(EXTRA_LOAD_ID);
            if (requestedLoadId != null && !requestedLoadId.trim().isEmpty()) {
                loadId = requestedLoadId;
            }
            driverId = FirebaseAuth.getInstance().getUid();
            stopTracking();
            return START_NOT_STICKY;
        }
        loadId = intent != null ? intent.getStringExtra(EXTRA_LOAD_ID) : null;
        driverId = FirebaseAuth.getInstance().getUid();
        if (loadId == null || driverId == null) {
            stopSelf();
            return START_NOT_STICKY;
        }
        startForeground(NOTIFICATION_ID, buildNotification());
        validateTransportAndStart();
        return START_REDELIVER_INTENT;
    }

    private void validateTransportAndStart() {
        db.collection("loads").document(loadId).get().addOnSuccessListener(document -> {
            String acceptedDriver = document.getString("acceptedBidderId");
            String status = document.getString("status");
            if (!driverId.equals(acceptedDriver) || isFinished(status)) {
                stopTracking();
                return;
            }
            pickupLatitude = document.getDouble("originLatitude");
            pickupLongitude = document.getDouble("originLongitude");
            ownerId = document.getString("ownerId");
            db.collection("active_transports").document(loadId).get()
                    .addOnSuccessListener(tracking -> {
                        pickupEntered = Boolean.TRUE.equals(tracking.getBoolean("pickupEntered"));
                        pickupPassedAlerted = Boolean.TRUE.equals(tracking.getBoolean("pickupPassedAlerted"));
                        requestUpdates();
                    })
                    .addOnFailureListener(error -> requestUpdates());
        }).addOnFailureListener(error -> stopTracking());
    }

    private void requestUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            stopTracking();
            return;
        }
        if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER,
                    LOCATION_INTERVAL_MS, 100f, this);
        }
        if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER,
                    LOCATION_INTERVAL_MS, 100f, this);
        }
    }

    @Override public void onLocationChanged(@NonNull Location location) {
        long now = System.currentTimeMillis();
        if (now - lastUploadAt < LOCATION_INTERVAL_MS) return;
        lastUploadAt = now;
        Map<String, Object> latest = locationValues(location);
        latest.put("loadId", loadId);
        latest.put("driverId", driverId);
        latest.put("trackingActive", true);
        db.collection("active_transports").document(loadId).set(latest, SetOptions.merge());
        checkPickupPass(location);

        if (now - lastHistoryAt >= HISTORY_INTERVAL_MS) {
            lastHistoryAt = now;
            db.collection("active_transports").document(loadId)
                    .collection("location_history").add(locationValues(location));
        }
    }

    private void checkPickupPass(Location location) {
        if (pickupLatitude == null || pickupLongitude == null || ownerId == null
                || pickupPassedAlerted || location.getAccuracy() > 100f) return;
        float[] distance = new float[1];
        Location.distanceBetween(location.getLatitude(), location.getLongitude(),
                pickupLatitude, pickupLongitude, distance);
        if (distance[0] <= PICKUP_RADIUS_METERS) {
            if (!pickupEntered) {
                pickupEntered = true;
                db.collection("active_transports").document(loadId)
                        .update("pickupEntered", true);
            }
        } else if (pickupEntered) {
            pickupPassedAlerted = true;
            db.collection("active_transports").document(loadId)
                    .update("pickupPassedAlerted", true)
                    .addOnSuccessListener(ignored -> FirestoreNotificationManager.create(
                            "pickup_passed_" + loadId, ownerId, driverId, null, loadId,
                            "pickup_passed", "Şoför yük alma yerini geçti",
                            "Şoför yük alma yerinin 500 metre çevresinden ayrıldı."));
        }
    }

    private Map<String, Object> locationValues(Location location) {
        Map<String, Object> values = new HashMap<>();
        values.put("position", new GeoPoint(location.getLatitude(), location.getLongitude()));
        values.put("latitude", location.getLatitude());
        values.put("longitude", location.getLongitude());
        values.put("accuracy", (double) location.getAccuracy());
        values.put("speed", (double) location.getSpeed());
        values.put("updatedAt", FieldValue.serverTimestamp());
        return values;
    }

    private boolean isFinished(String status) {
        return "Tamamlandı".equalsIgnoreCase(status)
                || "İptal Edildi".equalsIgnoreCase(status);
    }

    private Notification buildNotification() {
        Intent openIntent = new Intent(this, TransportTrackingActivity.class);
        openIntent.putExtra(TransportTrackingActivity.EXTRA_LOAD_ID, loadId);
        PendingIntent openPendingIntent = PendingIntent.getActivity(this, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Intent stopIntent = new Intent(this, DriverLocationService.class);
        stopIntent.setAction(ACTION_STOP);
        PendingIntent stopPendingIntent = PendingIntent.getService(this, 1, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("NakBul konum paylaşımı aktif")
                .setContentText("Aktif taşıma için konumunuz paylaşılıyor.")
                .setContentIntent(openPendingIntent)
                .addAction(0, "Durdur", stopPendingIntent)
                .setOngoing(true)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    "Aktif taşıma konumu", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Aktif taşımalarda sürücü konum paylaşımı");
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    private void stopTracking() {
        if (locationManager != null) locationManager.removeUpdates(this);
        if (loadId != null) {
            Map<String, Object> stoppedValues = new HashMap<>();
            stoppedValues.put("trackingActive", false);
            stoppedValues.put("updatedAt", FieldValue.serverTimestamp());
            if (driverId != null) stoppedValues.put("driverId", driverId);
            db.collection("active_transports").document(loadId)
                    .set(stoppedValues, SetOptions.merge());
        }
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    @Override public void onDestroy() {
        if (locationManager != null) locationManager.removeUpdates(this);
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }

    @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
    @Override public void onProviderEnabled(@NonNull String provider) { }
    @Override public void onProviderDisabled(@NonNull String provider) { }
    @Nullable @Override public IBinder onBind(Intent intent) { return null; }
}
