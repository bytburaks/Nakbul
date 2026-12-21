package com.bytburak.nakbul;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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

public class LoadSearchActivity extends AppCompatActivity {
    private final List<FreightListing> allLoads = new ArrayList<>();
    private final List<FreightListing> visibleLoads = new ArrayList<>();
    private FreightAdapter adapter;
    private EditText etMaximumTonnage;
    private EditText etMaximumPallets;
    private EditText etRouteSearch;
    private boolean capacityEnabled;
    private double maximumTonnage;
    private int maximumPallets;
    private TextView tvSearchResult;
    private ListenerRegistration loadsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_load_search);
        DriverNavigation.setup(this, R.id.nav_search);
        etMaximumTonnage = findViewById(R.id.etMaximumTonnage);
        etMaximumPallets = findViewById(R.id.etMaximumPallets);
        etRouteSearch = findViewById(R.id.etRouteSearch);
        etRouteSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { refreshResults(); }
            @Override public void afterTextChanged(Editable s) { }
        });
        tvSearchResult = findViewById(R.id.tvSearchResult);
        RecyclerView rvSearchLoads = findViewById(R.id.rvSearchLoads);
        Button btnApplyCapacity = findViewById(R.id.btnApplyCapacity);
        Button btnClearCapacity = findViewById(R.id.btnClearCapacity);
        findViewById(R.id.btnLoadSearchBack).setOnClickListener(view -> finish());

        rvSearchLoads.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FreightAdapter(visibleLoads, freight -> {
            if (freight.getDocumentId() == null || freight.getDocumentId().isEmpty()) return;
            Intent intent = new Intent(this, LoadDetailActivity.class);
            intent.putExtra(LoadDetailActivity.EXTRA_LOAD_ID, freight.getDocumentId());
            startActivity(intent);
        });
        rvSearchLoads.setAdapter(adapter);

        btnApplyCapacity.setOnClickListener(view -> applyCapacityFilter());
        btnClearCapacity.setOnClickListener(view -> {
            etMaximumTonnage.setText("");
            etMaximumPallets.setText("");
            etRouteSearch.setText("");
            capacityEnabled = false;
            refreshResults();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        listenActiveLoads();
    }

    private void listenActiveLoads() {
        loadsListener = FirebaseFirestore.getInstance().collection("loads")
                .whereEqualTo("status", "Aktif")
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Yükler yüklenemedi: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }
                    allLoads.clear();
                    if (snapshot != null) {
                        for (DocumentSnapshot document : snapshot.getDocuments()) {
                            allLoads.add(createFreight(document));
                        }
                    }
                    refreshResults();
                });
    }

    private FreightListing createFreight(DocumentSnapshot document) {
        String origin = safe(document.getString("origin"));
        String destination = safe(document.getString("destination"));
        String route = document.getString("route");
        if (route == null || route.trim().isEmpty()) route = origin + " → " + destination;
        Object tonnageObject = document.get("tonnage");
        double tonnageValue = tonnageObject instanceof Number ? ((Number) tonnageObject).doubleValue() : 0;
        String tonnage = tonnageObject == null ? "Belirtilmedi" : String.valueOf(tonnageObject);
        Object palletObject = document.get("palletCount");
        int palletCount = palletObject instanceof Number ? ((Number) palletObject).intValue() : 0;
        Double distance = document.getDouble("distanceKm");
        Double minimumPrice = document.getDouble("estimatedPriceMin");
        Double maximumPrice = document.getDouble("estimatedPriceMax");
        Double latitude = document.getDouble("originLatitude");
        Double longitude = document.getDouble("originLongitude");
        return new FreightListing(
                document.getId(), route, tonnage, tonnageValue, palletCount,
                safe(document.getString("vehicleType")), safe(document.getString("cargoType")),
                distance == null ? 0 : distance,
                minimumPrice == null ? 0 : minimumPrice,
                maximumPrice == null ? 0 : maximumPrice,
                latitude == null ? Double.NaN : latitude,
                longitude == null ? Double.NaN : longitude);
    }

    private void applyCapacityFilter() {
        String tonText = etMaximumTonnage.getText().toString().trim().replace(',', '.');
        String palletText = etMaximumPallets.getText().toString().trim();
        try {
            maximumTonnage = Double.parseDouble(tonText);
            maximumPallets = Integer.parseInt(palletText);
            if (maximumTonnage <= 0 || maximumPallets <= 0) throw new NumberFormatException();
            capacityEnabled = true;
            refreshResults();
        } catch (NumberFormatException exception) {
            Toast.makeText(this, "Geçerli ton ve palet kapasitesi girin.", Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshResults() {
        visibleLoads.clear();
        String query = etRouteSearch.getText().toString().trim().toLowerCase(java.util.Locale.forLanguageTag("tr-TR"));
        for (FreightListing freight : allLoads) {
            if (capacityEnabled && !freight.fitsCapacity(maximumTonnage, maximumPallets)) continue;
            if (!freight.getRoute().toLowerCase(java.util.Locale.forLanguageTag("tr-TR")).contains(query)) continue;
            visibleLoads.add(freight);
        }
        updateResultText();
    }

    private void updateResultText() {
        adapter.notifyDataSetChanged();
        tvSearchResult.setText(visibleLoads.isEmpty() ? "Uygun aktif yük bulunamadı."
                : visibleLoads.size() + " uygun yük bulundu");
        tvSearchResult.setVisibility(View.VISIBLE);
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "Belirtilmedi" : value;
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
