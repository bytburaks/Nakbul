package com.bytburak.nakbul;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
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

public class DriverOffersActivity
        extends AppCompatActivity {

    private RecyclerView rvDriverOffers;
    private TextView tvNoDriverOffers;
    private ProgressBar progressDriverOffers;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private ListenerRegistration offersListener;
    private DriverOfferAdapter offerAdapter;

    private final List<OfferListing> offerList =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_driver_offers
        );
        DriverNavigation.setup(this, R.id.nav_offers);

        NotificationPermissionHelper.requestIfNeeded(this);
        FirestoreNotificationManager.start(this);

        rvDriverOffers = findViewById(
                R.id.rvDriverOffers
        );

        tvNoDriverOffers = findViewById(
                R.id.tvNoDriverOffers
        );

        progressDriverOffers = findViewById(
                R.id.progressDriverOffers
        );

        TextView btnBack = findViewById(
                R.id.btnDriverOffersBack
        );

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        rvDriverOffers.setLayoutManager(
                new LinearLayoutManager(this)
        );

        offerAdapter = new DriverOfferAdapter(
                offerList,
                offer -> openLoadDetail(
                        offer.getLoadId()
                )
        );

        rvDriverOffers.setAdapter(offerAdapter);

        btnBack.setOnClickListener(
                view -> finish()
        );
    }

    @Override
    protected void onStart() {
        super.onStart();

        listenDriverOffers();
    }

    private void listenDriverOffers() {

        if (auth.getCurrentUser() == null) {

            Toast.makeText(
                    this,
                    "Oturum açmanız gerekiyor.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        progressDriverOffers.setVisibility(
                View.VISIBLE
        );

        String bidderId =
                auth.getCurrentUser().getUid();

        offersListener = db.collection("offers")
                .whereEqualTo(
                        "bidderId",
                        bidderId
                )
                .addSnapshotListener((snapshot, error) -> {

                    progressDriverOffers.setVisibility(
                            View.GONE
                    );

                    if (error != null) {

                        Toast.makeText(
                                this,
                                "Teklifler yüklenemedi: "
                                        + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    offerList.clear();

                    if (snapshot != null) {

                        for (DocumentSnapshot document
                                : snapshot.getDocuments()) {

                            Double amount =
                                    document.getDouble(
                                            "amount"
                                    );

                            offerList.add(
                                    new OfferListing(
                                            document.getId(),
                                            safeText(
                                                    document.getString(
                                                            "loadId"
                                                    )
                                            ),
                                            safeText(
                                                    document.getString(
                                                            "loadTitle"
                                                    )
                                            ),
                                            safeText(
                                                    document.getString(
                                                            "route"
                                                    )
                                            ),
                                            safeText(
                                                    document.getString(
                                                            "bidderId"
                                                    )
                                            ),
                                            document.getString(
                                                    "bidderEmail"
                                            ),
                                            amount != null
                                                    ? amount
                                                    : 0,
                                            document.getString(
                                                    "description"
                                            ),
                                            safeText(
                                                    document.getString(
                                                            "status"
                                                    )
                                            )
                                    )
                            );
                        }
                    }

                    offerAdapter.notifyDataSetChanged();

                    boolean empty =
                            offerList.isEmpty();

                    tvNoDriverOffers.setVisibility(
                            empty
                                    ? View.VISIBLE
                                    : View.GONE
                    );

                    rvDriverOffers.setVisibility(
                            empty
                                    ? View.GONE
                                    : View.VISIBLE
                    );
                });
    }

    private void openLoadDetail(
            String loadId
    ) {

        if (loadId == null
                || loadId.trim().isEmpty()
                || "Belirtilmedi".equals(loadId)) {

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
                loadId
        );

        startActivity(intent);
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

        if (offersListener != null) {
            offersListener.remove();
            offersListener = null;
        }
    }
}
