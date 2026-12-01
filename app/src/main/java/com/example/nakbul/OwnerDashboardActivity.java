package com.example.nakbul;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class OwnerDashboardActivity extends AppCompatActivity {

    private TextView tvWelcomeOwner;
    private RecyclerView rvOwnerLoads;
    private Button btnCreateLoad;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private ListenerRegistration loadsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_dashboard);

        tvWelcomeOwner = findViewById(R.id.tvWelcomeOwner);
        rvOwnerLoads = findViewById(R.id.rvOwnerLoads);
        btnCreateLoad = findViewById(R.id.btnCreateLoad);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        String userName = getIntent().getStringExtra("userName");

        if (userName != null && !userName.trim().isEmpty()) {
            tvWelcomeOwner.setText("Merhaba, " + userName);
        }

        rvOwnerLoads.setLayoutManager(
                new LinearLayoutManager(this)
        );

        btnCreateLoad.setOnClickListener(v -> {
            Intent intent = new Intent(
                    OwnerDashboardActivity.this,
                    CreateLoadActivity.class
            );
            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadOwnerLoads();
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

        String userId = auth.getCurrentUser().getUid();

        loadsListener = db.collection("loads")
                .whereEqualTo("ownerId", userId)
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null) {
                        Toast.makeText(
                                this,
                                "İlanlar yüklenemedi: " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    if (snapshot == null) {
                        return;
                    }

                    List<FreightListing> loads = new ArrayList<>();

                    for (DocumentSnapshot document : snapshot.getDocuments()) {

                        String route = document.getString("route");

                        if (route == null) {
                            String origin = document.getString("origin");
                            String destination = document.getString("destination");

                            route = (origin != null ? origin : "")
                                    + " → "
                                    + (destination != null ? destination : "");
                        }

                        Object tonnageValue = document.get("tonnage");
                        String tonnage = tonnageValue != null
                                ? String.valueOf(tonnageValue)
                                : "Belirtilmedi";

                        String vehicleType =
                                document.getString("vehicleType");

                        String cargoType =
                                document.getString("cargoType");

                        loads.add(new FreightListing(
                                route,
                                tonnage,
                                vehicleType != null ? vehicleType : "Belirtilmedi",
                                cargoType != null ? cargoType : "Belirtilmedi"
                        ));
                    }

                    FreightAdapter adapter = new FreightAdapter(
                            loads,
                            freight -> Toast.makeText(
                                    this,
                                    freight.getRoute() + " ilanı seçildi.",
                                    Toast.LENGTH_SHORT
                            ).show()
                    );

                    rvOwnerLoads.setAdapter(adapter);
                });
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (loadsListener != null) {
            loadsListener.remove();
            loadsListener = null;
        }
    }
}
