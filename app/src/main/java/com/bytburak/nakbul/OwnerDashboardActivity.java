package com.bytburak.nakbul;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class OwnerDashboardActivity
        extends AppCompatActivity {

    private TextView tvWelcomeOwner;
    private RecyclerView rvOwnerLoads;
    private Button btnCreateLoad;
    private ImageView ivOwnerNotifications;
    private BottomNavigationView ownerBottomNav;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private ListenerRegistration loadsListener;
    private ListenerRegistration offersCountListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_owner_dashboard
        );
        NotificationPermissionHelper.requestIfNeeded(this);
        FirestoreNotificationManager.start(this);
        FirestoreNotificationManager.scheduleBackgroundChecks(this);
        findViewById(R.id.openProfile).setOnClickListener(view ->
                openOwnerProfile());


        tvWelcomeOwner = findViewById(
                R.id.tvWelcomeOwner
        );

        rvOwnerLoads = findViewById(
                R.id.rvOwnerLoads
        );

        btnCreateLoad = findViewById(
                R.id.btnCreateLoad
        );

        ivOwnerNotifications = findViewById(
                R.id.ivOwnerNotifications
        );

        ownerBottomNav = findViewById(
                R.id.ownerBottomNav
        );

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        String userName =
                getIntent().getStringExtra("userName");

        if (userName != null
                && !userName.trim().isEmpty()) {

            tvWelcomeOwner.setText(
                    "Merhaba, " + userName
            );
        }

        rvOwnerLoads.setLayoutManager(
                new LinearLayoutManager(this)
        );

        btnCreateLoad.setOnClickListener(
                view -> openCreateLoadScreen()
        );

        ivOwnerNotifications.setOnClickListener(
                view -> openOffersScreen()
        );

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {

        ownerBottomNav.setSelectedItemId(
                R.id.owner_nav_home
        );

        ownerBottomNav.setOnItemSelectedListener(
                item -> {

                    int id = item.getItemId();

                    if (id == R.id.owner_nav_home) {
                        return true;
                    }

                    if (id == R.id.owner_nav_create) {
                        startActivity(new Intent(this, OwnerLoadsActivity.class));
                        return false;
                    }

                    if (id == R.id.owner_nav_offers) {

                        openOffersScreen();
                        return true;
                    }

                    if (id == R.id.owner_nav_profile) {
                        openOwnerProfile();
                        return false;
                    }

                    return false;
                }
        );
    }

    private void openCreateLoadScreen() {

        Intent intent = new Intent(
                this,
                CreateLoadActivity.class
        );

        startActivity(intent);
    }

    private void openOwnerProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra("owner_navigation", true);
        startActivity(intent);
    }

    private void openOffersScreen() {

        Intent intent = new Intent(
                this,
                OwnerOffersActivity.class
        );

        startActivity(intent);
    }

    @Override
    protected void onStart() {
        super.onStart();

        loadOwnerLoads();
        listenOfferCount();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (ownerBottomNav != null) {

            ownerBottomNav.setSelectedItemId(
                    R.id.owner_nav_home
            );
        }
    }

    private void loadOwnerLoads() {

        if (auth.getCurrentUser() == null) {

            Toast.makeText(
                    this,
                    "Oturum açmanız gerekiyor.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (loadsListener != null) {
            loadsListener.remove();
        }

        String userId =
                auth.getCurrentUser().getUid();

        loadsListener = db.collection("loads")
                .whereEqualTo("ownerId", userId)
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null) {

                        Toast.makeText(
                                this,
                                "İlanlar yüklenemedi: "
                                        + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    if (snapshot == null) {
                        return;
                    }

                    List<FreightListing> loads =
                            new ArrayList<>();
                    int activeCount = 0;

                    for (DocumentSnapshot document
                            : snapshot.getDocuments()) {

                        if (Boolean.TRUE.equals(document.getBoolean("deleted"))) {
                            continue;
                        }
                        if (!"Aktif".equalsIgnoreCase(document.getString("status"))) {
                            continue;
                        }
                        activeCount++;

                        String route =
                                document.getString("route");

                        if (route == null
                                || route.trim().isEmpty()) {

                            String origin =
                                    document.getString(
                                            "origin"
                                    );

                            String destination =
                                    document.getString(
                                            "destination"
                                    );

                            route = safeText(origin)
                                    + " → "
                                    + safeText(destination);
                        }

                        Object tonnageValue =
                                document.get("tonnage");

                        String tonnage =
                                tonnageValue != null
                                        ? String.valueOf(
                                        tonnageValue
                                )
                                        : "Belirtilmedi";

                        String vehicleType =
                                document.getString(
                                        "vehicleType"
                                );

                        String cargoType =
                                document.getString(
                                        "cargoType"
                                );

                        Double distanceKm =
                                document.getDouble(
                                        "distanceKm"
                                );

                        Double minimumPrice =
                                document.getDouble(
                                        "estimatedPriceMin"
                                );

                        Double maximumPrice =
                                document.getDouble(
                                        "estimatedPriceMax"
                                );

                        loads.add(
                                new FreightListing(
                                        document.getId(),
                                        route,
                                        tonnage,
                                        safeText(vehicleType),
                                        safeText(cargoType),
                                        distanceKm != null
                                                ? distanceKm
                                                : 0,
                                        minimumPrice != null
                                                ? minimumPrice
                                                : 0,
                                        maximumPrice != null
                                                ? maximumPrice
                                                : 0
                                )
                        );
                    }

                    FreightAdapter adapter =
                            new FreightAdapter(
                                    loads,
                                    freight -> {

                                        Intent intent =
                                                new Intent(
                                                        this,
                                                        LoadDetailActivity.class
                                                );

                                        intent.putExtra(
                                                LoadDetailActivity.EXTRA_LOAD_ID,
                                                freight.getDocumentId()
                                        );

                                        startActivity(intent);
                                    }
                            );

                    rvOwnerLoads.setAdapter(adapter);
                    ((TextView) findViewById(R.id.tvOwnerActiveLoads)).setText(String.valueOf(activeCount));
                });
    }

    private void listenOfferCount() {

        if (auth.getCurrentUser() == null) {
            return;
        }

        if (offersCountListener != null) {
            offersCountListener.remove();
        }

        String ownerId =
                auth.getCurrentUser().getUid();

        offersCountListener =
                db.collection("offers")
                        .whereEqualTo(
                                "ownerId",
                                ownerId
                        )
                        .addSnapshotListener(
                                (snapshot, error) -> {

                                    if (error != null
                                            || snapshot == null) {

                                        return;
                                    }

                                    int waitingCount = 0;

                                    for (DocumentSnapshot document
                                            : snapshot.getDocuments()) {

                                        String status =
                                                document.getString(
                                                        "status"
                                                );

                                        if ("Bekliyor"
                                                .equalsIgnoreCase(
                                                        status
                                                )) {

                                            waitingCount++;
                                        }
                                    }

                                    updateOfferNotification(
                                            waitingCount
                                    );
                                    ((TextView) findViewById(R.id.tvOwnerOfferCount))
                                            .setText(String.valueOf(snapshot.size()));
                                }
                        );
    }

    private void updateOfferNotification(
            int waitingCount
    ) {

        if (waitingCount > 0) {

            ownerBottomNav
                    .getOrCreateBadge(
                            R.id.owner_nav_offers
                    )
                    .setNumber(waitingCount);

            ownerBottomNav
                    .getBadge(
                            R.id.owner_nav_offers
                    )
                    .setVisible(true);

            ivOwnerNotifications.setColorFilter(
                    Color.rgb(255, 122, 0)
            );

            ivOwnerNotifications.setContentDescription(
                    waitingCount
                            + " yeni teklif var"
            );

        } else {

            ownerBottomNav.removeBadge(
                    R.id.owner_nav_offers
            );

            ivOwnerNotifications.setColorFilter(
                    Color.WHITE
            );

            ivOwnerNotifications.setContentDescription(
                    "Bildirimler"
            );
        }
    }

    private String safeText(String value) {

        if (value == null
                || value.trim().isEmpty()) {

            return "Belirtilmedi";
        }

        return value;
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (loadsListener != null) {
            loadsListener.remove();
            loadsListener = null;
        }

        if (offersCountListener != null) {
            offersCountListener.remove();
            offersCountListener = null;
        }
    }
}
