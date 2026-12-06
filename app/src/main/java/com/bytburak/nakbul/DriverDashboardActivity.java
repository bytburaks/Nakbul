package com.bytburak.nakbul;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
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

public class DriverDashboardActivity
        extends AppCompatActivity {

    private RecyclerView rvFreight;
    private TextView tvWelcome;
    private TextView tvOfferCount;
    private TextView tvActiveLoads;
    private ImageView ivDriverNotifications;
    private BottomNavigationView bottomNavigation;

    private FreightAdapter freightAdapter;

    private final List<FreightListing> freightList =
            new ArrayList<>();

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private ListenerRegistration freightListener;
    private ListenerRegistration offersCountListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_driver_dashboard
        );
        findViewById(R.id.openProfile).setOnClickListener(view ->
                startActivity(new Intent(this, ProfileActivity.class)));


        tvWelcome = findViewById(
                R.id.tvWelcome
        );

        rvFreight = findViewById(
                R.id.rvFreight
        );

        tvOfferCount = findViewById(
                R.id.tvOfferCount
        );

        tvActiveLoads = findViewById(
                R.id.tvActiveLoads
        );

        ivDriverNotifications = findViewById(
                R.id.ivDriverNotifications
        );

        bottomNavigation = findViewById(
                R.id.bottomNavigation
        );

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        String userName =
                getIntent().getStringExtra("userName");

        if (userName != null
                && !userName.trim().isEmpty()) {

            tvWelcome.setText(
                    "Merhaba, " + userName
            );
        }

        setupFreightList();
        setupBottomNavigation();

        ivDriverNotifications.setOnClickListener(
                view -> openDriverOffers()
        );
    }

    private void setupFreightList() {

        rvFreight.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvFreight.setHasFixedSize(false);

        freightAdapter = new FreightAdapter(
                freightList,
                freight -> {

                    if (freight.getDocumentId() == null
                            || freight.getDocumentId().isEmpty()) {

                        Toast.makeText(
                                this,
                                "İlan kimliği bulunamadı.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    Intent intent = new Intent(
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

        rvFreight.setAdapter(freightAdapter);
    }

    @Override
    protected void onStart() {
        super.onStart();

        loadActiveFreights();
        listenDriverOfferCount();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (bottomNavigation != null) {

            bottomNavigation.setSelectedItemId(
                    R.id.nav_home
            );
        }
    }

    private void loadActiveFreights() {

        if (freightListener != null) {
            freightListener.remove();
        }

        freightListener = db.collection("loads")
                .whereEqualTo("status", "Aktif")
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null) {

                        android.util.Log.e(
                                "NakBulFirestore",
                                "İlanlar yüklenemedi",
                                error
                        );

                        // Hata durumunda yanlış sayı göstermesin.
                        tvActiveLoads.setText("-");

                        Toast.makeText(
                                this,
                                "İlanlar yüklenemedi: "
                                        + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    if (snapshot == null) {
                        tvActiveLoads.setText("0");
                        return;
                    }

                    android.util.Log.d(
                            "NakBulFirestore",
                            "Firestore aktif ilan sayısı: "
                                    + snapshot.size()
                    );

                    freightList.clear();

                    for (DocumentSnapshot document
                            : snapshot.getDocuments()) {

                        try {

                            FreightListing freight =
                                    createFreightFromDocument(
                                            document
                                    );

                            freightList.add(freight);

                        } catch (Exception exception) {

                            android.util.Log.e(
                                    "NakBulFirestore",
                                    "İlan okunamadı. Belge: "
                                            + document.getId(),
                                    exception
                            );
                        }
                    }

                    freightAdapter.notifyDataSetChanged();

                    // Başarıyla listeye eklenen aktif ilan sayısı.
                    tvActiveLoads.setText(
                            String.valueOf(freightList.size())
                    );

                    android.util.Log.d(
                            "NakBulFirestore",
                            "Gösterilen aktif ilan sayısı: "
                                    + freightList.size()
                    );
                });
    }

    private FreightListing createFreightFromDocument(
            DocumentSnapshot document
    ) {

        String route =
                document.getString("route");

        if (route == null
                || route.trim().isEmpty()) {

            String origin =
                    document.getString("origin");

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
                        ? String.valueOf(tonnageValue)
                        : "Belirtilmedi";

        String vehicleType =
                document.getString(
                        "vehicleType"
                );

        String cargoType =
                document.getString(
                        "cargoType"
                );

        Double distanceValue =
                document.getDouble(
                        "distanceKm"
                );

        Double minimumPriceValue =
                document.getDouble(
                        "estimatedPriceMin"
                );

        Double maximumPriceValue =
                document.getDouble(
                        "estimatedPriceMax"
                );

        double distanceKm =
                distanceValue != null
                        ? distanceValue
                        : 0;

        double minimumPrice =
                minimumPriceValue != null
                        ? minimumPriceValue
                        : 0;

        double maximumPrice =
                maximumPriceValue != null
                        ? maximumPriceValue
                        : 0;

        return new FreightListing(
                document.getId(),
                route,
                tonnage,
                safeText(vehicleType),
                safeText(cargoType),
                distanceKm,
                minimumPrice,
                maximumPrice
        );
    }

    private void setupBottomNavigation() {

        bottomNavigation.setSelectedItemId(
                R.id.nav_home
        );

        bottomNavigation.setOnItemSelectedListener(
                item -> {

                    int id = item.getItemId();

                    if (id == R.id.nav_home) {
                        return true;
                    }

                    if (id == R.id.nav_search) {

                        Toast.makeText(
                                this,
                                "Yük Ara",
                                Toast.LENGTH_SHORT
                        ).show();

                        return true;
                    }

                    if (id == R.id.nav_offers) {

                        openDriverOffers();
                        return true;
                    }

                    if (id == R.id.nav_profile) {
                        startActivity(new Intent(this, ProfileActivity.class));
                        return false;
                    }

                    return false;
                }
        );
    }

    private void openDriverOffers() {

        Intent intent = new Intent(
                this,
                DriverOffersActivity.class
        );

        startActivity(intent);
    }

    private void listenDriverOfferCount() {

        if (auth.getCurrentUser() == null) {
            return;
        }

        if (offersCountListener != null) {
            offersCountListener.remove();
        }

        String bidderId =
                auth.getCurrentUser().getUid();

        offersCountListener =
                db.collection("offers")
                        .whereEqualTo(
                                "bidderId",
                                bidderId
                        )
                        .addSnapshotListener(
                                (snapshot, error) -> {

                                    if (error != null) {

                                        android.util.Log.e(
                                                "NakBulOffers",
                                                "Teklifler alınamadı",
                                                error
                                        );

                                        return;
                                    }

                                    if (snapshot == null) {
                                        return;
                                    }

                                    int totalCount =
                                            snapshot.size();

                                    int resultCount = 0;

                                    for (DocumentSnapshot document
                                            : snapshot.getDocuments()) {

                                        String status =
                                                document.getString(
                                                        "status"
                                                );

                                        if ("Kabul Edildi"
                                                .equalsIgnoreCase(
                                                        status
                                                )
                                                || "Reddedildi"
                                                .equalsIgnoreCase(
                                                        status
                                                )) {

                                            resultCount++;
                                        }
                                    }

                                    tvOfferCount.setText(
                                            String.valueOf(
                                                    totalCount
                                            )
                                    );

                                    updateDriverNotification(
                                            resultCount
                                    );
                                }
                        );
    }

    private void updateDriverNotification(
            int resultCount
    ) {

        if (resultCount > 0) {

            bottomNavigation
                    .getOrCreateBadge(
                            R.id.nav_offers
                    )
                    .setNumber(resultCount);

            if (bottomNavigation.getBadge(
                    R.id.nav_offers
            ) != null) {

                bottomNavigation
                        .getBadge(
                                R.id.nav_offers
                        )
                        .setVisible(true);
            }

            ivDriverNotifications.setColorFilter(
                    Color.rgb(255, 122, 0)
            );

            ivDriverNotifications.setContentDescription(
                    resultCount
                            + " sonuçlanan teklif var"
            );

        } else {

            bottomNavigation.removeBadge(
                    R.id.nav_offers
            );

            ivDriverNotifications.setColorFilter(
                    Color.WHITE
            );

            ivDriverNotifications.setContentDescription(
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

        if (freightListener != null) {
            freightListener.remove();
            freightListener = null;
        }

        if (offersCountListener != null) {
            offersCountListener.remove();
            offersCountListener = null;
        }
    }
}