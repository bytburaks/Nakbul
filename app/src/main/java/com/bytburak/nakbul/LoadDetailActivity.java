package com.bytburak.nakbul;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.util.MapTileIndex;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.Locale;

import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class LoadDetailActivity extends AppCompatActivity {

    public static final String EXTRA_LOAD_ID = "loadId";

    private TextView tvDetailTitle;
    private TextView tvDetailRoute;
    private TextView tvDetailCargo;
    private TextView tvDetailTonnage;
    private TextView tvDetailVehicle;
    private TextView tvDetailLoadScope;
    private TextView tvDetailReadyDate;
    private TextView tvDetailDimensions;
    private TextView tvDetailPallet;
    private TextView tvDetailCustoms;
    private TextView tvDetailPayment;
    private TextView tvDetailFuelPrice;
    private TextView tvDetailDistance;
    private TextView tvDetailPrice;
    private TextView tvDetailDescription;
    private TextView tvDetailStatus;

    private ProgressBar progressDetail;
    private Button btnMakeOffer;
    private Button btnTrackTransport;
    private MapView detailMap;

    private FirebaseFirestore db;

    private Marker originMarker;
    private Marker destinationMarker;

    private String loadId;

    private FirebaseAuth auth;
    private String loadOwnerId;
    private String acceptedBidderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().setUserAgentValue(
                "NakBul/1.0 (Android; freight logistics app)"
        );

        setContentView(R.layout.activity_load_detail);
        findViewById(R.id.btnDetailBack).setOnClickListener(view -> finish());

        tvDetailTitle = findViewById(
                R.id.tvDetailTitle
        );

        tvDetailRoute = findViewById(
                R.id.tvDetailRoute
        );

        tvDetailCargo = findViewById(
                R.id.tvDetailCargo
        );

        tvDetailTonnage = findViewById(
                R.id.tvDetailTonnage
        );

        tvDetailVehicle = findViewById(
                R.id.tvDetailVehicle
        );

        tvDetailLoadScope = findViewById(R.id.tvDetailLoadScope);
        tvDetailReadyDate = findViewById(R.id.tvDetailReadyDate);
        tvDetailDimensions = findViewById(R.id.tvDetailDimensions);
        tvDetailPallet = findViewById(R.id.tvDetailPallet);
        tvDetailCustoms = findViewById(R.id.tvDetailCustoms);
        tvDetailPayment = findViewById(R.id.tvDetailPayment);
        tvDetailFuelPrice = findViewById(R.id.tvDetailFuelPrice);

        tvDetailDistance = findViewById(
                R.id.tvDetailDistance
        );

        tvDetailPrice = findViewById(
                R.id.tvDetailPrice
        );

        tvDetailDescription = findViewById(
                R.id.tvDetailDescription
        );

        tvDetailStatus = findViewById(
                R.id.tvDetailStatus
        );

        progressDetail = findViewById(
                R.id.progressDetail
        );

        btnMakeOffer = findViewById(
                R.id.btnMakeOffer
        );

        btnTrackTransport = findViewById(R.id.btnTrackTransport);
        btnTrackTransport.setOnClickListener(view -> {
            Intent intent = new Intent(this, TransportTrackingActivity.class);
            intent.putExtra(TransportTrackingActivity.EXTRA_LOAD_ID, loadId);
            startActivity(intent);
        });

        detailMap = findViewById(
                R.id.detailMap
        );

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        setupMap();

        loadId = getIntent().getStringExtra(
                EXTRA_LOAD_ID
        );

        if (loadId == null
                || loadId.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "İlan kimliği bulunamadı.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        btnMakeOffer.setOnClickListener(
                view -> loadExistingOffer()
        );

        loadFreightDetail();
    }

    private void setupMap() {

        detailMap.setTileSource(
                new OnlineTileSourceBase(
                        "Stadia Maps",
                        0,
                        20,
                        256,
                        ".png",
                        new String[]{
                                "https://tiles.stadiamaps.com/tiles/alidade_smooth/"
                        }
                ) {
                    @Override
                    public String getTileURLString(
                            long mapTileIndex
                    ) {

                        String apiKey =
                                BuildConfig.STADIA_API_KEY;

                        return getBaseUrl()
                                + MapTileIndex.getZoom(
                                mapTileIndex
                        )
                                + "/"
                                + MapTileIndex.getX(
                                mapTileIndex
                        )
                                + "/"
                                + MapTileIndex.getY(
                                mapTileIndex
                        )
                                + ".png?api_key="
                                + apiKey;
                    }
                }
        );

        detailMap.setMultiTouchControls(true);
        detailMap.getController().setZoom(5.5);

        detailMap.getController().setCenter(
                new GeoPoint(39.0, 35.0)
        );
    }

    private void loadFreightDetail() {

        progressDetail.setVisibility(View.VISIBLE);
        btnMakeOffer.setEnabled(false);

        db.collection("loads")
                .document(loadId)
                .get()
                .addOnSuccessListener(document -> {

                    progressDetail.setVisibility(
                            View.GONE
                    );

                    if (!document.exists()) {

                        Toast.makeText(
                                this,
                                "İlan bulunamadı.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                        return;
                    }

                    showFreightDetail(document);
                })
                .addOnFailureListener(exception -> {

                    progressDetail.setVisibility(
                            View.GONE
                    );

                    Toast.makeText(
                            this,
                            "İlan yüklenemedi: "
                                    + exception.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void showFreightDetail(
            DocumentSnapshot document
    ) {

        loadOwnerId = document.getString(
                "ownerId"
        );

        acceptedBidderId = document.getString("acceptedBidderId");

        String title = safeText(
                document.getString("title")
        );

        String origin = safeText(
                document.getString("origin")
        );

        String destination = safeText(
                document.getString("destination")
        );

        String route = document.getString("route");

        if (route == null || route.trim().isEmpty()) {
            route = origin + " → " + destination;
        }

        String cargoType = safeText(
                document.getString("cargoType")
        );

        String vehicleType = safeText(
                document.getString("vehicleType")
        );

        String loadScope = safeText(document.getString("loadScope"));
        String readyDate = safeText(document.getString("readyDate"));
        String customsStatus = safeText(document.getString("customsStatus"));
        String paymentPayer = safeText(document.getString("paymentPayer"));
        String paymentTerms = safeText(document.getString("paymentTerms"));
        String paymentDescription = safeText(document.getString("paymentDescription"));

        String description = safeText(
                document.getString("description")
        );

        String status = safeText(
                document.getString("status")
        );

        Object tonnageValue =
                document.get("tonnage");

        Object volumeValue = document.get("volumeM3");
        Object palletCountValue = document.get("palletCount");

        String tonnage = tonnageValue != null
                ? String.valueOf(tonnageValue)
                : "Belirtilmedi";

        Double distanceKm =
                document.getDouble("distanceKm");

        Double minimumPrice =
                document.getDouble(
                        "estimatedPriceMin"
                );

        Double maximumPrice =
                document.getDouble(
                        "estimatedPriceMax"
                );

        tvDetailTitle.setText(title);
        tvDetailRoute.setText(route);
        tvDetailCargo.setText(cargoType);

        tvDetailTonnage.setText(
                tonnage + " ton"
        );

        tvDetailVehicle.setText(vehicleType);
        tvDetailLoadScope.setText(loadScope);
        tvDetailReadyDate.setText(readyDate);
        tvDetailDimensions.setText(
                "Hacim: " + valueOrUnknown(volumeValue) + " m³"
        );
        tvDetailPallet.setText(
                "Adet: " + valueOrUnknown(palletCountValue)
        );
        tvDetailCustoms.setText(customsStatus);
        tvDetailPayment.setText(
                "Ödeme: " + paymentPayer
                        + "\nŞartlar: " + paymentTerms
                        + "\nAçıklama: " + paymentDescription
        );
        tvDetailDescription.setText(description);
        tvDetailStatus.setText(status);

        if (distanceKm != null
                && distanceKm > 0) {

            tvDetailDistance.setText(
                    String.format(
                            Locale.getDefault(),
                            "%.1f km",
                            distanceKm
                    )
            );

        } else {

            tvDetailDistance.setText(
                    "Belirtilmedi"
            );
        }

        if (minimumPrice != null
                && maximumPrice != null
                && minimumPrice > 0
                && maximumPrice > 0) {

            tvDetailPrice.setText(
                    String.format(
                            Locale.getDefault(),
                            "%,.0f - %,.0f TL",
                            minimumPrice,
                            maximumPrice
                    )
            );

        } else {

            tvDetailPrice.setText(
                    "Belirtilmedi"
            );
        }

        Double fuelPrice = document.getDouble("fuelPricePerLiter");
        String fuelSource = safeText(document.getString("fuelPriceSource"));
        String fuelDate = document.getString("fuelPriceEffectiveDate");
        if (fuelPrice != null && fuelPrice > 0) {
            tvDetailFuelPrice.setText(String.format(
                    Locale.getDefault(),
                    "Motorin: %.2f TL/L • %s%s",
                    fuelPrice,
                    fuelSource,
                    fuelDate == null || fuelDate.isEmpty() ? "" : " • " + fuelDate.substring(0, Math.min(10, fuelDate.length()))
            ));
        } else {
            tvDetailFuelPrice.setText("Yakıt servisi yokken mesafe bazlı yedek hesap kullanıldı");
        }

        Double originLatitude =
                document.getDouble(
                        "originLatitude"
                );

        Double originLongitude =
                document.getDouble(
                        "originLongitude"
                );

        Double destinationLatitude =
                document.getDouble(
                        "destinationLatitude"
                );

        Double destinationLongitude =
                document.getDouble(
                        "destinationLongitude"
                );

        showLocationsOnMap(
                origin,
                destination,
                originLatitude,
                originLongitude,
                destinationLatitude,
                destinationLongitude
        );

        updateOfferButton();
        updateTrackingButton(status);
    }

    private void updateTrackingButton(String loadStatus) {
        if (auth.getCurrentUser() == null) {
            btnTrackTransport.setVisibility(View.GONE);
            return;
        }
        String uid = auth.getCurrentUser().getUid();
        boolean participant = uid.equals(loadOwnerId)
                || (acceptedBidderId != null && uid.equals(acceptedBidderId));
        boolean trackingStatus = "Taşıyıcı Bulundu".equalsIgnoreCase(loadStatus)
                || "Yük Alındı".equalsIgnoreCase(loadStatus)
                || "Yolda".equalsIgnoreCase(loadStatus)
                || "Teslim Edildi".equalsIgnoreCase(loadStatus);
        btnTrackTransport.setVisibility(participant && trackingStatus ? View.VISIBLE : View.GONE);
    }

    private void showLocationsOnMap(
            String origin,
            String destination,
            Double originLatitude,
            Double originLongitude,
            Double destinationLatitude,
            Double destinationLongitude
    ) {

        detailMap.getOverlays().clear();

        boolean hasOrigin =
                originLatitude != null
                        && originLongitude != null;

        boolean hasDestination =
                destinationLatitude != null
                        && destinationLongitude != null;

        if (hasOrigin) {

            GeoPoint originPoint = new GeoPoint(
                    originLatitude,
                    originLongitude
            );

            originMarker = new Marker(detailMap);

            originMarker.setIcon(
                    ContextCompat.getDrawable(
                            this,
                            R.drawable.ic_marker_origin
                    )
            );

            originMarker.setPosition(originPoint);
            originMarker.setTitle(
                    "Yükün Alınacağı Yer"
            );

            originMarker.setSnippet(origin);

            originMarker.setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
            );

            detailMap.getOverlays().add(
                    originMarker
            );
        }

        if (hasDestination) {

            GeoPoint destinationPoint =
                    new GeoPoint(
                            destinationLatitude,
                            destinationLongitude
                    );

            destinationMarker =
                    new Marker(detailMap);

            destinationMarker.setIcon(
                    ContextCompat.getDrawable(
                            this,
                            R.drawable.ic_marker_destination
                    )
            );

            destinationMarker.setPosition(
                    destinationPoint
            );

            destinationMarker.setTitle(
                    "Yükün Teslim Edileceği Yer"
            );

            destinationMarker.setSnippet(
                    destination
            );

            destinationMarker.setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
            );

            detailMap.getOverlays().add(
                    destinationMarker
            );
        }

        if (hasOrigin && hasDestination) {

            double centerLatitude =
                    (originLatitude
                            + destinationLatitude) / 2;

            double centerLongitude =
                    (originLongitude
                            + destinationLongitude) / 2;

            detailMap.getController().setCenter(
                    new GeoPoint(
                            centerLatitude,
                            centerLongitude
                    )
            );

            detailMap.getController().setZoom(6.5);

        } else if (hasOrigin) {

            detailMap.getController().setCenter(
                    new GeoPoint(
                            originLatitude,
                            originLongitude
                    )
            );

            detailMap.getController().setZoom(12.0);

        } else if (hasDestination) {

            detailMap.getController().setCenter(
                    new GeoPoint(
                            destinationLatitude,
                            destinationLongitude
                    )
            );

            detailMap.getController().setZoom(12.0);
        }

        detailMap.invalidate();
    }

    private void updateOfferButton() {

        if (auth.getCurrentUser() == null) {

            btnMakeOffer.setEnabled(false);
            btnMakeOffer.setText(
                    "Teklif için giriş yapmalısınız"
            );

            return;
        }

        String currentUserId =
                auth.getCurrentUser().getUid();

        if (currentUserId.equals(loadOwnerId)) {

            btnMakeOffer.setEnabled(false);
            btnMakeOffer.setText(
                    "Bu ilan size ait"
            );

            return;
        }

        btnMakeOffer.setEnabled(true);
        btnMakeOffer.setText("Teklif Ver");
    }

    private void loadExistingOffer() {

        if (auth.getCurrentUser() == null) {

            Toast.makeText(
                    this,
                    "Teklif vermek için giriş yapmalısınız.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        String bidderId =
                auth.getCurrentUser().getUid();

        if (loadOwnerId == null
                || loadOwnerId.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "İlan sahibi bilgisi bulunamadı.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        if (bidderId.equals(loadOwnerId)) {

            Toast.makeText(
                    this,
                    "Kendi ilanınıza teklif veremezsiniz.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        String offerId =
                loadId + "_" + bidderId;

        android.util.Log.d(
                "NakBulOffer",
                "offerId=" + offerId
                        + " | loadId=" + loadId
                        + " | ownerId=" + loadOwnerId
                        + " | bidderId=" + bidderId
        );

        showOfferDialog(
                offerId,
                false,
                null,
                null
        );
    }

    private void showOfferDialog(
            String offerId,
            boolean offerExists,
            Double existingAmount,
            String existingDescription
    ) {

        int padding = (int) (
                20 * getResources()
                        .getDisplayMetrics()
                        .density
        );

        LinearLayout container =
                new LinearLayout(this);

        container.setOrientation(
                LinearLayout.VERTICAL
        );

        container.setPadding(
                padding,
                padding / 2,
                padding,
                0
        );

        EditText etOfferAmount =
                new EditText(this);

        etOfferAmount.setHint(
                "Teklif tutarı (TL)"
        );

        etOfferAmount.setInputType(
                InputType.TYPE_CLASS_NUMBER
                        | InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        if (existingAmount != null
                && existingAmount > 0) {

            etOfferAmount.setText(
                    String.format(
                            Locale.US,
                            "%.0f",
                            existingAmount
                    )
            );
        }

        container.addView(
                etOfferAmount,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                )
        );

        EditText etOfferDescription =
                new EditText(this);

        etOfferDescription.setHint(
                "Teklif açıklaması"
        );

        etOfferDescription.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        etOfferDescription.setMinLines(3);
        etOfferDescription.setMaxLines(5);

        if (existingDescription != null) {
            etOfferDescription.setText(
                    existingDescription
            );
        }

        LinearLayout.LayoutParams descriptionParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        descriptionParams.topMargin =
                padding / 2;

        container.addView(
                etOfferDescription,
                descriptionParams
        );

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle(
                                offerExists
                                        ? "Teklifi Güncelle"
                                        : "Teklif Ver"
                        )
                        .setMessage(
                                "Taşıma için teklif edeceğiniz "
                                        + "tutarı girin."
                        )
                        .setView(container)
                        .setNegativeButton(
                                "Vazgeç",
                                null
                        )
                        .setPositiveButton(
                                offerExists
                                        ? "Güncelle"
                                        : "Gönder",
                                null
                        )
                        .create();

        dialog.setOnShowListener(ignored -> {

            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener(view -> {

                String amountText =
                        etOfferAmount
                                .getText()
                                .toString()
                                .trim()
                                .replace(",", ".");

                String description =
                        etOfferDescription
                                .getText()
                                .toString()
                                .trim();

                if (amountText.isEmpty()) {

                    etOfferAmount.setError(
                            "Teklif tutarını girin."
                    );

                    return;
                }

                double amount;

                try {

                    amount = Double.parseDouble(
                            amountText
                    );

                } catch (NumberFormatException exception) {

                    etOfferAmount.setError(
                            "Geçerli bir tutar girin."
                    );

                    return;
                }

                if (amount <= 0) {

                    etOfferAmount.setError(
                            "Tutar sıfırdan büyük olmalı."
                    );

                    return;
                }

                saveOffer(
                        dialog,
                        offerId,
                        offerExists,
                        amount,
                        description
                );
            });
        });

        dialog.show();
    }

    private void saveOffer(
            AlertDialog dialog,
            String offerId,
            boolean offerExists,
            double amount,
            String description
    ) {

        if (auth.getCurrentUser() == null) {
            return;
        }

        String bidderId =
                auth.getCurrentUser().getUid();

        Map<String, Object> offer =
                new HashMap<>();

        offer.put("loadId", loadId);
        offer.put("ownerId", loadOwnerId);
        offer.put("bidderId", bidderId);
        offer.put("amount", amount);
        offer.put("description", description);
        offer.put("status", "Bekliyor");

        offer.put(
                "loadTitle",
                tvDetailTitle.getText().toString()
        );

        offer.put(
                "route",
                tvDetailRoute.getText().toString()
        );

        offer.put(
                "updatedAt",
                FieldValue.serverTimestamp()
        );

        offer.put(
                "createdAt",
                FieldValue.serverTimestamp()
        );

        dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setEnabled(false);

        dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
        ).setText("Kaydediliyor...");

        db.collection("offers")
                .document(offerId)
                .set(
                        offer,
                        SetOptions.merge()
                )
                .addOnSuccessListener(unused -> {

                    if (loadOwnerId != null) {
                        FirestoreNotificationManager.create(
                                "new_offer_" + offerId,
                                loadOwnerId,
                                bidderId,
                                offerId,
                                loadId,
                                "new_offer",
                                offerExists
                                        ? "Teklif güncellendi"
                                        : "Yeni teklif geldi",
                                tvDetailTitle.getText().toString()
                                        + " ilanınıza " + amount + " TL teklif verildi."
                        );
                    }

                    dialog.dismiss();

                    btnMakeOffer.setText(
                            "Teklifi Güncelle"
                    );

                    Toast.makeText(
                            this,
                            offerExists
                                    ? "Teklifiniz güncellendi."
                                    : "Teklifiniz gönderildi.",
                            Toast.LENGTH_LONG
                    ).show();
                })
                .addOnFailureListener(exception -> {

                    dialog.getButton(
                            AlertDialog.BUTTON_POSITIVE
                    ).setEnabled(true);

                    dialog.getButton(
                            AlertDialog.BUTTON_POSITIVE
                    ).setText(
                            offerExists
                                    ? "Güncelle"
                                    : "Gönder"
                    );

                    Toast.makeText(
                            this,
                            "Teklif kaydedilemedi: "
                                    + exception.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private String safeText(String value) {

        if (value == null
                || value.trim().isEmpty()) {

            return "Belirtilmedi";
        }

        return value;
    }

    private String valueOrUnknown(Object value) {
        return value == null ? "Belirtilmedi" : String.valueOf(value);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (detailMap != null) {
            detailMap.onResume();
        }
    }

    @Override
    protected void onPause() {

        if (detailMap != null) {
            detailMap.onPause();
        }

        super.onPause();
    }
}
