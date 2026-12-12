package com.bytburak.nakbul;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;
import android.content.Intent;

public class CompanyDashboardActivity
        extends AppCompatActivity {

    private RecyclerView rvCompanyLoads;
    private TextView tvWelcomeCompany;

    private FreightAdapter freightAdapter;

    private final List<FreightListing> freightList =
            new ArrayList<>();

    private FirebaseFirestore db;
    private ListenerRegistration freightListener;
    private BottomNavigationView navigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_company_dashboard
        );
        NotificationPermissionHelper.requestIfNeeded(this);
        FirestoreNotificationManager.start(this);
        FirestoreNotificationManager.scheduleBackgroundChecks(this);
        findViewById(R.id.openProfile).setOnClickListener(view ->
                startActivity(new Intent(this, ProfileActivity.class)));


        tvWelcomeCompany = findViewById(
                R.id.tvWelcomeCompany
        );

        rvCompanyLoads = findViewById(
                R.id.rvCompanyLoads
        );

        db = FirebaseFirestore.getInstance();

        String userName =
                getIntent().getStringExtra("userName");

        if (userName != null
                && !userName.trim().isEmpty()) {

            tvWelcomeCompany.setText(
                    "Merhaba, " + userName
            );
        }

        navigation = findViewById(R.id.companyBottomNav);
        navigation.setSelectedItemId(R.id.company_nav_home);
        navigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.company_nav_home) return true;
            if (id == R.id.company_nav_search) {
                startActivity(new Intent(this, LoadSearchActivity.class));
                return false;
            }
            if (id == R.id.company_nav_offers) {
                startActivity(new Intent(this, DriverOffersActivity.class));
                return false;
            }
            if (id == R.id.company_nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return false;
            }
            return false;
        });
        setupCompanyLoads();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (navigation != null) navigation.setSelectedItemId(R.id.company_nav_home);
    }

    private void setupCompanyLoads() {

        rvCompanyLoads.setLayoutManager(
                new LinearLayoutManager(this)
        );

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

        rvCompanyLoads.setAdapter(freightAdapter);
    }

    @Override
    protected void onStart() {
        super.onStart();

        loadActiveFreights();
    }

    private void loadActiveFreights() {

        if (freightListener != null) {
            freightListener.remove();
        }

        freightListener = db.collection("loads")
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null) {

                        android.util.Log.e(
                                "NakBulFirestore",
                                "İlanlar yüklenemedi",
                                error
                        );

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

                    android.util.Log.d(
                            "NakBulFirestore",
                            "Firestore ilan sayısı: "
                                    + snapshot.size()
                    );

                    freightList.clear();

                    for (DocumentSnapshot document
                            : snapshot.getDocuments()) {

                        try {

                            String status =
                                    document.getString("status");

                            /*
                             * Kapalı, tamamlandı veya iptal edilen
                             * ilanları listede gösterme.
                             *
                             * Eski ilanlarda status alanı yoksa
                             * ilanı göstermeye devam et.
                             */
                            if (status != null
                                    && !status.equalsIgnoreCase("Aktif")) {

                                continue;
                            }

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

                    android.util.Log.d(
                            "NakBulFirestore",
                            "Gösterilen aktif ilan sayısı: "
                                    + freightList.size()
                    );

                    if (freightList.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Gösterilecek aktif ilan bulunamadı.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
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
                    document.getString("destination");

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
                document.getString("vehicleType");

        String cargoType =
                document.getString("cargoType");

        Double distanceValue =
                document.getDouble("distanceKm");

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
    }
}
