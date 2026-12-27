package com.bytburak.nakbul;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OwnerLoadsActivity extends AppCompatActivity {
    private final List<OwnerLoadItem> items = new ArrayList<>();
    private OwnerLoadAdapter adapter;
    private TextView emptyView;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ListenerRegistration loadsListener;
    private ListenerRegistration offersListener;
    private final Map<String, Integer> offerCounts = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_loads);
        OwnerNavigation.setup(this, R.id.owner_nav_create);
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        emptyView = findViewById(R.id.tvNoOwnerLoads);
        RecyclerView recyclerView = findViewById(R.id.rvOwnerLoadManagement);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OwnerLoadAdapter(items, new OwnerLoadAdapter.Listener() {
            @Override public void onDetail(OwnerLoadItem item) { openDetail(item); }
            @Override public void onEdit(OwnerLoadItem item) { openEdit(item); }
            @Override public void onDelete(OwnerLoadItem item) { confirmDelete(item); }
            @Override public void onCancel(OwnerLoadItem item) { confirmStatus(item, "İptal Edildi"); }
            @Override public void onComplete(OwnerLoadItem item) { confirmStatus(item, "Tamamlandı"); }
            @Override public void onTrack(OwnerLoadItem item) {
                Intent intent = new Intent(OwnerLoadsActivity.this, TransportTrackingActivity.class);
                intent.putExtra(TransportTrackingActivity.EXTRA_LOAD_ID, item.getId());
                startActivity(intent);
            }
        });
        recyclerView.setAdapter(adapter);
        findViewById(R.id.btnOwnerLoadsBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnOwnerLoadsCreate).setOnClickListener(v ->
                startActivity(new Intent(this, CreateLoadActivity.class)));
    }

    @Override protected void onStart() {
        super.onStart();
        if (auth.getCurrentUser() == null) { finish(); return; }
        listenLoads();
        listenOffers();
    }

    private void listenLoads() {
        String uid = auth.getCurrentUser().getUid();
        loadsListener = db.collection("loads").whereEqualTo("ownerId", uid)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "İlanlar yüklenemedi: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }
                    items.clear();
                    int activeCount = 0;
                    if (snapshot != null) {
                        for (DocumentSnapshot document : snapshot.getDocuments()) {
                            if (Boolean.TRUE.equals(document.getBoolean("deleted"))) continue;
                            if ("Aktif".equalsIgnoreCase(document.getString("status"))) activeCount++;
                            String origin = safe(document.getString("origin"));
                            String destination = safe(document.getString("destination"));
                            String route = document.getString("route");
                            if (route == null || route.trim().isEmpty()) route = origin + " → " + destination;
                            OwnerLoadItem item = new OwnerLoadItem(
                                    document.getId(), safe(document.getString("title")), route,
                                    safe(document.getString("status")), document.getString("acceptedBidderId"),
                                    safe(document.getString("readyDate")), safe(document.getString("loadScope")));
                            item.setOfferCount(offerCounts.getOrDefault(document.getId(), 0));
                            items.add(item);
                        }
                    }
                    items.sort((left, right) -> Boolean.compare(
                            "Aktif".equalsIgnoreCase(right.getStatus()),
                            "Aktif".equalsIgnoreCase(left.getStatus())));
                    ((TextView) findViewById(R.id.tvOwnerActiveSummary))
                            .setText("Aktif ilanlar: " + activeCount);
                    refresh();
                });
    }

    private void listenOffers() {
        String uid = auth.getCurrentUser().getUid();
        offersListener = db.collection("offers").whereEqualTo("ownerId", uid)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) return;
                    offerCounts.clear();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        String loadId = document.getString("loadId");
                        if (loadId != null) offerCounts.put(loadId, offerCounts.getOrDefault(loadId, 0) + 1);
                    }
                    for (OwnerLoadItem item : items) item.setOfferCount(offerCounts.getOrDefault(item.getId(), 0));
                    adapter.notifyDataSetChanged();
                });
    }

    private void refresh() {
        adapter.notifyDataSetChanged();
        emptyView.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openDetail(OwnerLoadItem item) {
        Intent intent = new Intent(this, LoadDetailActivity.class);
        intent.putExtra(LoadDetailActivity.EXTRA_LOAD_ID, item.getId());
        startActivity(intent);
    }

    private void openEdit(OwnerLoadItem item) {
        Intent intent = new Intent(this, CreateLoadActivity.class);
        intent.putExtra(CreateLoadActivity.EXTRA_EDIT_LOAD_ID, item.getId());
        startActivity(intent);
    }

    private void confirmDelete(OwnerLoadItem item) {
        new AlertDialog.Builder(this)
                .setTitle("İlanı sil")
                .setMessage("Bu ilan listelerden kaldırılacak. Devam etmek istiyor musunuz?")
                .setNegativeButton("Vazgeç", null)
                .setPositiveButton("Sil", (dialog, which) -> deleteLoad(item))
                .show();
    }

    private void deleteLoad(OwnerLoadItem item) {
        boolean active = "Aktif".equalsIgnoreCase(item.getStatus());
        boolean closed = "Tamamlandı".equalsIgnoreCase(item.getStatus())
                || "İptal Edildi".equalsIgnoreCase(item.getStatus());
        if (!active && !closed) return;
        Map<String, Object> values = new HashMap<>();
        values.put("deleted", true);
        // Kapanmış taşımanın durumunu koru; Firestore kuralı durum değişikliğine izin vermez.
        if (active) values.put("status", "Silindi");
        values.put("deletedAt", FieldValue.serverTimestamp());
        values.put("updatedAt", FieldValue.serverTimestamp());
        db.collection("loads").document(item.getId()).update(values)
                .addOnSuccessListener(unused -> Toast.makeText(this, "İlan silindi.", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(error -> Toast.makeText(this, "İlan silinemedi: " + error.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void confirmStatus(OwnerLoadItem item, String newStatus) {
        String message = "İptal Edildi".equals(newStatus)
                ? "Bu ilanı iptal etmek istiyor musunuz?"
                : "Bu taşımayı tamamlandı olarak işaretlemek istiyor musunuz?";
        new AlertDialog.Builder(this)
                .setTitle(newStatus)
                .setMessage(message)
                .setNegativeButton("Vazgeç", null)
                .setPositiveButton("Onayla", (dialog, which) -> updateStatus(item, newStatus))
                .show();
    }

    private void updateStatus(OwnerLoadItem item, String newStatus) {
        Map<String, Object> values = new HashMap<>();
        values.put("status", newStatus);
        values.put("updatedAt", FieldValue.serverTimestamp());
        db.collection("loads").document(item.getId()).update(values)
                .addOnSuccessListener(unused -> Toast.makeText(this, "İlan durumu güncellendi.", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(error -> Toast.makeText(this, "Güncellenemedi: " + error.getMessage(), Toast.LENGTH_LONG).show());
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "Belirtilmedi" : value;
    }

    @Override protected void onStop() {
        super.onStop();
        if (loadsListener != null) loadsListener.remove();
        if (offersListener != null) offersListener.remove();
        loadsListener = null;
        offersListener = null;
    }
}
