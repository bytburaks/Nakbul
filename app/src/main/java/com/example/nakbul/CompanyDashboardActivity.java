package com.example.nakbul;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class CompanyDashboardActivity
        extends AppCompatActivity {

    private RecyclerView rvCompanyLoads;
    private TextView tvWelcomeCompany;

    private FreightAdapter freightAdapter;

    private final List<FreightListing> freightList =
            new ArrayList<>();

    private FirebaseFirestore db;
    private ListenerRegistration freightListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_company_dashboard
        );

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

        setupCompanyLoads();
    }

    private void setupCompanyLoads() {

        rvCompanyLoads.setLayoutManager(
                new LinearLayoutManager(this)
        );

        freightAdapter = new FreightAdapter(
                freightList,
                freight -> Toast.makeText(
                        this,
                        freight.getRoute()
                                + " ilanı seçildi.",
                        Toast.LENGTH_SHORT
                ).show()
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
                .whereEqualTo("status", "Aktif")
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

                    freightList.clear();

                    for (DocumentSnapshot document
                            : snapshot.getDocuments()) {

                        FreightListing freight =
                                createFreightFromDocument(
                                        document
                                );

                        freightList.add(freight);
                    }

                    freightAdapter.notifyDataSetChanged();

                    if (freightList.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Henüz aktif yük ilanı bulunmuyor.",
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