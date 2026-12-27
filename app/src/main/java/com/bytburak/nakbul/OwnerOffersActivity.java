package com.bytburak.nakbul;

import android.app.AlertDialog;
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
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OwnerOffersActivity
        extends AppCompatActivity {

    private RecyclerView rvOwnerOffers;
    private TextView tvNoOffers;
    private ProgressBar progressOffers;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private ListenerRegistration offersListener;
    private OfferAdapter offerAdapter;

    private final List<OfferListing> offerList =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_owner_offers
        );
        OwnerNavigation.setup(this, R.id.owner_nav_offers);

        NotificationPermissionHelper.requestIfNeeded(this);
        FirestoreNotificationManager.start(this);

        rvOwnerOffers = findViewById(
                R.id.rvOwnerOffers
        );

        tvNoOffers = findViewById(
                R.id.tvNoOffers
        );

        progressOffers = findViewById(
                R.id.progressOffers
        );

        TextView btnOffersBack = findViewById(
                R.id.btnOffersBack
        );

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        rvOwnerOffers.setLayoutManager(
                new LinearLayoutManager(this)
        );

        offerAdapter = new OfferAdapter(
                offerList,
                new OfferAdapter.OfferActionListener() {

                    @Override
                    public void onAccept(
                            OfferListing offer
                    ) {
                        confirmAccept(offer);
                    }

                    @Override
                    public void onReject(
                            OfferListing offer
                    ) {
                        confirmReject(offer);
                    }
                }
        );

        rvOwnerOffers.setAdapter(offerAdapter);

        btnOffersBack.setOnClickListener(
                view -> finish()
        );
    }

    @Override
    protected void onStart() {
        super.onStart();

        listenOffers();
    }

    private void listenOffers() {

        if (auth.getCurrentUser() == null) {

            Toast.makeText(
                    this,
                    "Oturum açmanız gerekiyor.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        progressOffers.setVisibility(View.VISIBLE);

        String ownerId =
                auth.getCurrentUser().getUid();

        offersListener = db.collection("offers")
                .whereEqualTo("ownerId", ownerId)
                .addSnapshotListener((snapshot, error) -> {

                    progressOffers.setVisibility(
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

                    tvNoOffers.setVisibility(
                            empty
                                    ? View.VISIBLE
                                    : View.GONE
                    );

                    rvOwnerOffers.setVisibility(
                            empty
                                    ? View.GONE
                                    : View.VISIBLE
                    );
                });
    }

    private void confirmAccept(
            OfferListing offer
    ) {

        new AlertDialog.Builder(this)
                .setTitle("Teklifi kabul et")
                .setMessage(
                        offer.getAmountText()
                                + " tutarındaki teklifi "
                                + "kabul etmek istiyor musunuz?"
                )
                .setNegativeButton("Vazgeç", null)
                .setPositiveButton(
                        "Kabul Et",
                        (dialog, which) ->
                                acceptOffer(offer)
                )
                .show();
    }

    private void confirmReject(
            OfferListing offer
    ) {

        new AlertDialog.Builder(this)
                .setTitle("Teklifi reddet")
                .setMessage(
                        "Bu teklifi reddetmek "
                                + "istiyor musunuz?"
                )
                .setNegativeButton("Vazgeç", null)
                .setPositiveButton(
                        "Reddet",
                        (dialog, which) ->
                                rejectOffer(offer)
                )
                .show();
    }

    private void rejectOffer(
            OfferListing offer
    ) {

        Map<String, Object> update =
                new HashMap<>();

        update.put("status", "Reddedildi");

        update.put(
                "updatedAt",
                FieldValue.serverTimestamp()
        );

        db.collection("offers")
                .document(offer.getOfferId())
                .update(update)
                .addOnSuccessListener(unused -> {
                    createStatusNotification(offer, "Reddedildi");
                        Toast.makeText(
                                this,
                                "Teklif reddedildi.",
                                Toast.LENGTH_SHORT
                        ).show();
                })
                .addOnFailureListener(exception ->
                        Toast.makeText(
                                this,
                                "Teklif reddedilemedi: "
                                        + exception.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void acceptOffer(
            OfferListing selectedOffer
    ) {

        if (!"Bekliyor".equalsIgnoreCase(selectedOffer.getStatus())) {
            Toast.makeText(this, "Bu teklif artık beklemede değil.", Toast.LENGTH_LONG).show();
            return;
        }

        WriteBatch batch = db.batch();
        java.util.List<OfferListing> changedOffers = new java.util.ArrayList<>();

        for (OfferListing offer : offerList) {

            if (!selectedOffer.getLoadId().equals(
                    offer.getLoadId()
            ) || !"Bekliyor".equalsIgnoreCase(offer.getStatus())) {
                continue;
            }

            changedOffers.add(offer);

            Map<String, Object> offerUpdate =
                    new HashMap<>();

            String newStatus =
                    selectedOffer.getOfferId().equals(
                            offer.getOfferId()
                    )
                            ? "Kabul Edildi"
                            : "Reddedildi";

            offerUpdate.put("status", newStatus);

            offerUpdate.put(
                    "updatedAt",
                    FieldValue.serverTimestamp()
            );

            batch.update(
                    db.collection("offers")
                            .document(
                                    offer.getOfferId()
                            ),
                    offerUpdate
            );
        }

        boolean selectedStillPending = false;
        for (OfferListing offer : changedOffers) {
            if (selectedOffer.getOfferId().equals(offer.getOfferId())) {
                selectedStillPending = true;
                break;
            }
        }
        if (!selectedStillPending) {
            Toast.makeText(this, "Teklif listesi değişti. Yeniden deneyin.", Toast.LENGTH_LONG).show();
            return;
        }

        Map<String, Object> loadUpdate =
                new HashMap<>();

        loadUpdate.put(
                "status",
                "Taşıyıcı Bulundu"
        );

        loadUpdate.put(
                "acceptedOfferId",
                selectedOffer.getOfferId()
        );

        loadUpdate.put(
                "acceptedBidderId",
                selectedOffer.getBidderId()
        );

        loadUpdate.put(
                "updatedAt",
                FieldValue.serverTimestamp()
        );

        batch.update(
                db.collection("loads")
                        .document(
                                selectedOffer.getLoadId()
                        ),
                loadUpdate
        );

        batch.commit()
                .addOnSuccessListener(unused -> {
                    for (OfferListing offer : changedOffers) {
                        String status = selectedOffer.getOfferId().equals(offer.getOfferId())
                                ? "Kabul Edildi"
                                : "Reddedildi";
                        createStatusNotification(offer, status);
                    }
                        Toast.makeText(
                                this,
                                "Teklif kabul edildi.",
                                Toast.LENGTH_LONG
                        ).show();
                })
                .addOnFailureListener(exception ->
                        Toast.makeText(
                                this,
                                "Teklif kabul edilemedi: "
                                        + exception.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    private void createStatusNotification(OfferListing offer, String status) {
        if (auth.getCurrentUser() == null || offer.getBidderId() == null) {
            return;
        }

        boolean accepted = "Kabul Edildi".equals(status);
        FirestoreNotificationManager.create(
                "status_" + offer.getOfferId() + "_" + (accepted ? "accepted" : "rejected"),
                offer.getBidderId(),
                auth.getCurrentUser().getUid(),
                offer.getOfferId(),
                offer.getLoadId(),
                accepted ? "offer_accepted" : "offer_rejected",
                accepted ? "Teklifiniz kabul edildi" : "Teklifiniz reddedildi",
                offer.getLoadTitle() + " ilanındaki teklifiniz "
                        + (accepted ? "kabul edildi." : "reddedildi.")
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

        if (offersListener != null) {
            offersListener.remove();
            offersListener = null;
        }
    }
}
