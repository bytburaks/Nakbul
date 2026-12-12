package com.bytburak.nakbul;

import android.app.AlertDialog;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import java.util.HashMap;
import java.util.Map;

public class TransportTrackingActivity extends AppCompatActivity {
    public static final String EXTRA_LOAD_ID = "transport_load_id";
    private final String[] steps = {"Taşıyıcı Bulundu", "Yük Alındı", "Yolda", "Teslim Edildi", "Tamamlandı"};
    private FirebaseFirestore db;
    private String loadId;
    private String ownerId;
    private String bidderId;
    private String currentStatus;
    private TextView title, route, carrier, status, timeline;
    private Button advance;
    private Button locationButton;
    private MapView trackingMap;
    private Marker driverMarker;
    private boolean locationSharingActive;
    private ActivityResultLauncher<String[]> locationPermissionLauncher;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transport_tracking);
        Configuration.getInstance().setUserAgentValue("NakBul/1.0");
        db = FirebaseFirestore.getInstance();
        loadId = getIntent().getStringExtra(EXTRA_LOAD_ID);
        title = findViewById(R.id.tvTrackingTitle);
        route = findViewById(R.id.tvTrackingRoute);
        carrier = findViewById(R.id.tvTrackingCarrier);
        status = findViewById(R.id.tvTrackingStatus);
        timeline = findViewById(R.id.tvTrackingTimeline);
        advance = findViewById(R.id.btnAdvanceTransport);
        locationButton = findViewById(R.id.btnToggleLocationSharing);
        trackingMap = findViewById(R.id.trackingMap);
        trackingMap.setMultiTouchControls(true);
        trackingMap.getController().setZoom(13.0);
        locationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                    boolean granted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))
                            || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                    if (granted) startLocationSharing();
                    else Toast.makeText(this, "Konum izni olmadan paylaşım başlatılamaz.", Toast.LENGTH_LONG).show();
                });
        findViewById(R.id.btnTrackingBack).setOnClickListener(v -> finish());
        advance.setOnClickListener(v -> confirmAdvance());
        locationButton.setOnClickListener(v -> toggleLocationSharing());
        if (loadId == null || loadId.trim().isEmpty()) { finish(); return; }
        loadTransport();
        listenLatestLocation();
    }

    private void loadTransport() {
        db.collection("loads").document(loadId).addSnapshotListener((document, error) -> {
            if (error != null || document == null || !document.exists()) {
                Toast.makeText(this, "Taşıma bilgisi yüklenemedi.", Toast.LENGTH_LONG).show();
                return;
            }
            bind(document);
        });
    }

    private void bind(DocumentSnapshot document) {
        ownerId = document.getString("ownerId");
        bidderId = document.getString("acceptedBidderId");
        currentStatus = safe(document.getString("status"));
        String origin = safe(document.getString("origin"));
        String destination = safe(document.getString("destination"));
        String routeText = document.getString("route");
        if (routeText == null || routeText.trim().isEmpty()) routeText = origin + " → " + destination;
        title.setText(safe(document.getString("title")));
        route.setText(routeText);
        carrier.setText(bidderId == null ? "Taşıyıcı bilgisi bekleniyor" : "Taşıyıcı atandı");
        status.setText("Güncel durum: " + currentStatus);
        timeline.setText(buildTimeline());
        updateButton();
        updateLocationButton();
    }

    private void listenLatestLocation() {
        db.collection("active_transports").document(loadId)
                .addSnapshotListener((document, error) -> {
                    if (error != null || document == null || !document.exists()) return;
                    Double latitude = document.getDouble("latitude");
                    Double longitude = document.getDouble("longitude");
                    Boolean active = document.getBoolean("trackingActive");
                    locationSharingActive = Boolean.TRUE.equals(active);
                    if (latitude != null && longitude != null) showDriverOnMap(latitude, longitude);
                    locationButton.setEnabled(true);
                    locationButton.setText(Boolean.TRUE.equals(active) ? "Konum Paylaşımını Durdur" : "Konum Paylaşımını Başlat");
                });
    }

    private void showDriverOnMap(double latitude, double longitude) {
        GeoPoint point = new GeoPoint(latitude, longitude);
        if (driverMarker == null) {
            driverMarker = new Marker(trackingMap);
            driverMarker.setTitle("Şoförün son konumu");
            driverMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            trackingMap.getOverlays().add(driverMarker);
        }
        driverMarker.setPosition(point);
        trackingMap.getController().setCenter(point);
        trackingMap.invalidate();
    }

    private void updateLocationButton() {
        String uid = FirebaseAuth.getInstance().getUid();
        locationButton.setVisibility(uid != null && uid.equals(bidderId) ? View.VISIBLE : View.GONE);
    }

    private void toggleLocationSharing() {
        if (locationSharingActive) {
            stopLocationSharing();
            return;
        }
        boolean fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        if (!fine && !coarse) {
            locationPermissionLauncher.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION});
            return;
        }
        startLocationSharing();
    }

    private void stopLocationSharing() {
        locationButton.setEnabled(false);
        locationButton.setText("Konum paylaşımı durduruluyor...");

        Map<String, Object> values = new HashMap<>();
        values.put("trackingActive", false);
        values.put("updatedAt", FieldValue.serverTimestamp());

        db.collection("active_transports")
                .document(loadId)
                .set(values, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    Intent stop = new Intent(
                            this,
                            DriverLocationService.class
                    );
                    stop.setAction(DriverLocationService.ACTION_STOP);
                    stop.putExtra(
                            DriverLocationService.EXTRA_LOAD_ID,
                            loadId
                    );
                    startService(stop);

                    locationSharingActive = false;
                    locationButton.setText("Konum Paylaşımını Başlat");
                    locationButton.setEnabled(true);
                    Toast.makeText(
                            this,
                            "Konum paylaşımı durduruldu.",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .addOnFailureListener(error -> {
                    locationButton.setText("Konum Paylaşımını Durdur");
                    locationButton.setEnabled(true);
                    Toast.makeText(
                            this,
                            "Konum paylaşımı durdurulamadı: "
                                    + error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void startLocationSharing() {
        locationButton.setEnabled(false);
        locationButton.setText("Konum paylaşımı başlatılıyor...");
        Intent service = new Intent(this, DriverLocationService.class);
        service.putExtra(DriverLocationService.EXTRA_LOAD_ID, loadId);
        ContextCompat.startForegroundService(this, service);
    }

    private String buildTimeline() {
        int current = stepIndex(currentStatus);
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < steps.length; i++) {
            builder.append(i <= current ? "✓  " : "○  ").append(steps[i]);
            if (i < steps.length - 1) builder.append("\n\n");
        }
        return builder.toString();
    }

    private void updateButton() {
        String uid = FirebaseAuth.getInstance().getUid();
        boolean owner = uid != null && uid.equals(ownerId);
        int index = stepIndex(currentStatus);
        if (!owner || index < 0 || index >= steps.length - 1) {
            advance.setVisibility(View.GONE);
            return;
        }
        advance.setVisibility(View.VISIBLE);
        advance.setText("Sonraki aşama: " + steps[index + 1]);
    }

    private void confirmAdvance() {
        int index = stepIndex(currentStatus);
        if (index < 0 || index >= steps.length - 1) return;
        String next = steps[index + 1];
        new AlertDialog.Builder(this).setTitle("Taşıma durumunu güncelle")
                .setMessage("Durum \"" + next + "\" olarak güncellensin mi?")
                .setNegativeButton("Vazgeç", null)
                .setPositiveButton("Güncelle", (dialog, which) -> updateStatus(next)).show();
    }

    private void updateStatus(String next) {
        Map<String, Object> values = new HashMap<>();
        values.put("status", next);
        values.put("transportStatus", next);
        values.put("transportUpdatedAt", FieldValue.serverTimestamp());
        db.collection("loads").document(loadId).update(values)
                .addOnSuccessListener(unused -> Toast.makeText(this, "Taşıma durumu güncellendi.", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(error -> Toast.makeText(this, "Güncellenemedi: " + error.getMessage(), Toast.LENGTH_LONG).show());
    }

    private int stepIndex(String value) {
        for (int i = 0; i < steps.length; i++) if (steps[i].equalsIgnoreCase(value)) return i;
        return 0;
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "Belirtilmedi" : value;
    }

    @Override protected void onResume() {
        super.onResume();
        if (trackingMap != null) trackingMap.onResume();
    }

    @Override protected void onPause() {
        if (trackingMap != null) trackingMap.onPause();
        super.onPause();
    }
}
