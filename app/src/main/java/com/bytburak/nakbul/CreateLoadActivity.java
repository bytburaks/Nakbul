package com.bytburak.nakbul;

import android.os.Bundle;
import android.app.DatePickerDialog;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Filter;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONArray;
import org.json.JSONObject;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.util.MapTileIndex;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import androidx.core.content.ContextCompat;
import android.widget.TextView;

public class CreateLoadActivity extends AppCompatActivity {

    public static final String EXTRA_EDIT_LOAD_ID = "editLoadId";

    private EditText etLoadTitle;
    private AutoCompleteTextView etOrigin;
    private AutoCompleteTextView etDestination;
    private LinearLayout originSuggestionContainer;
    private LinearLayout destinationSuggestionContainer;
    private EditText etCargoType;
    private EditText etTonnage;
    private EditText etVolumeM3;
    private EditText etPalletCount;
    private EditText etVehicleType;
    private EditText etLoadDescription;
    private EditText etReadyDate;
    private RadioGroup rgLoadScope;
    private RadioGroup rgCustomsStatus;
    private RadioGroup rgPaymentPayer;
    private EditText etPaymentTerms;
    private EditText etPaymentDescription;
    private Button btnPublishLoad;
    private String editingLoadId;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private MapView loadMap;
    private Marker originMarker;
    private Marker destinationMarker;
    private TextView tvRouteDistance;

    private int distanceRequestId = 0;

    private Double calculatedDistanceKm;

    private static final String FUEL_PREFS = "fuel_price_cache";
    private static final long FUEL_CACHE_DURATION_MS = 12L * 60L * 60L * 1000L;

    private final ExecutorService executor =
            Executors.newFixedThreadPool(2);

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private AddressSuggestion selectedOrigin;
    private AddressSuggestion selectedDestination;

    private ArrayAdapter<String> originAdapter;
    private ArrayAdapter<String> destinationAdapter;

    private final List<AddressSuggestion> originSuggestions =
            new ArrayList<>();

    private final List<AddressSuggestion> destinationSuggestions =
            new ArrayList<>();

    private int originRequestId = 0;
    private int destinationRequestId = 0;

    private Runnable originSearchRunnable;
    private Runnable destinationSearchRunnable;
    private Future<?> originSearchFuture;
    private Future<?> destinationSearchFuture;

    private final Map<String, List<AddressSuggestion>> addressCache =
            new ConcurrentHashMap<>();
    private boolean selectingOrigin = false;
    private boolean selectingDestination = false;

    private static class AddressSuggestion {

        private final String address;
        private final double latitude;
        private final double longitude;

        AddressSuggestion(
                String address,
                double latitude,
                double longitude
        ) {
            this.address = address;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }

    /**
     * Photon sonuclarini AutoCompleteTextView'in tekrar filtreleyip
     * gizlemesini engeller. Sunucudan gelen listenin tamami gosterilir.
     */
    private static class AddressSuggestionAdapter
            extends ArrayAdapter<String> {

        private final List<String> suggestions;

        AddressSuggestionAdapter(
                android.content.Context context,
                List<String> suggestions
        ) {
            super(
                    context,
                    R.layout.item_address_suggestion,
                    suggestions
            );
            this.suggestions = suggestions;
        }

        @Override
        public Filter getFilter() {
            return new Filter() {
                @Override
                protected FilterResults performFiltering(
                        CharSequence constraint
                ) {
                    FilterResults results = new FilterResults();
                    results.values = suggestions;
                    results.count = suggestions.size();
                    return results;
                }

                @Override
                protected void publishResults(
                        CharSequence constraint,
                        FilterResults results
                ) {
                    notifyDataSetChanged();
                }
            };
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().setUserAgentValue(
                "NakBul/1.0 (Android; freight logistics app)"
        );

        setContentView(R.layout.activity_create_load);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        etLoadTitle = findViewById(R.id.etLoadTitle);
        etOrigin = findViewById(R.id.etOrigin);
        etDestination = findViewById(R.id.etDestination);
        originSuggestionContainer = findViewById(
                R.id.originSuggestionContainer
        );
        destinationSuggestionContainer = findViewById(
                R.id.destinationSuggestionContainer
        );
        etCargoType = findViewById(R.id.etCargoType);
        etTonnage = findViewById(R.id.etTonnage);
        etVolumeM3 = findViewById(R.id.etVolumeM3);
        etPalletCount = findViewById(R.id.etPalletCount);
        etVehicleType = findViewById(R.id.etVehicleType);
        etLoadDescription = findViewById(R.id.etLoadDescription);
        etReadyDate = findViewById(R.id.etReadyDate);
        rgLoadScope = findViewById(R.id.rgLoadScope);
        rgCustomsStatus = findViewById(R.id.rgCustomsStatus);
        rgPaymentPayer = findViewById(R.id.rgPaymentPayer);
        etPaymentTerms = findViewById(R.id.etPaymentTerms);
        etPaymentDescription = findViewById(R.id.etPaymentDescription);
        btnPublishLoad = findViewById(R.id.btnPublishLoad);
        loadMap = findViewById(R.id.loadMap);
        tvRouteDistance = findViewById(
                R.id.tvRouteDistance
        );

        setupMap();
        setupAddressAutocomplete();

        etReadyDate.setOnClickListener(view -> showDatePicker());

        editingLoadId = getIntent().getStringExtra(EXTRA_EDIT_LOAD_ID);
        if (editingLoadId != null && !editingLoadId.trim().isEmpty()) {
            ((TextView) findViewById(R.id.tvCreateLoadHeading)).setText("İlanı Güncelle");
            ((TextView) findViewById(R.id.tvCreateLoadSubtitle))
                    .setText("İlan bilgilerini düzenleyip değişiklikleri kaydet.");
            btnPublishLoad.setText("Değişiklikleri Kaydet");
            loadExistingLoad();
        }

        btnPublishLoad.setOnClickListener(view -> publishLoad());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> etReadyDate.setText(
                        String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day)
                ),
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void loadExistingLoad() {
        if (auth.getCurrentUser() == null) {
            finish();
            return;
        }

        btnPublishLoad.setEnabled(false);
        db.collection("loads").document(editingLoadId).get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()
                            || !auth.getCurrentUser().getUid().equals(document.getString("ownerId"))) {
                        Toast.makeText(this, "Bu ilanı düzenleme yetkiniz yok.", Toast.LENGTH_LONG).show();
                        finish();
                        return;
                    }

                    etLoadTitle.setText(document.getString("title"));
                    etCargoType.setText(document.getString("cargoType"));
                    Object tonnage = document.get("tonnage");
                    etTonnage.setText(tonnage == null ? "" : String.valueOf(tonnage));
                    Object volumeM3 = document.get("volumeM3");
                    etVolumeM3.setText(volumeM3 == null ? "" : String.valueOf(volumeM3));
                    Object palletCount = document.get("palletCount");
                    etPalletCount.setText(palletCount == null ? "" : String.valueOf(palletCount));
                    etVehicleType.setText(document.getString("vehicleType"));
                    etLoadDescription.setText(document.getString("description"));
                    etReadyDate.setText(document.getString("readyDate"));

                    String loadScope = document.getString("loadScope");
                    rgLoadScope.check("Parsiyel".equals(loadScope)
                            ? R.id.rbPartialLoad
                            : R.id.rbCompleteLoad);

                    rgCustomsStatus.check("Gümrüklü".equals(document.getString("customsStatus"))
                            ? R.id.rbCustoms
                            : R.id.rbNonCustoms);

                    String paymentPayer = document.getString("paymentPayer");
                    if ("Alıcı".equals(paymentPayer)) {
                        rgPaymentPayer.check(R.id.rbPaymentReceiver);
                    } else if ("Paylaşımlı".equals(paymentPayer)) {
                        rgPaymentPayer.check(R.id.rbPaymentShared);
                    } else {
                        rgPaymentPayer.check(R.id.rbPaymentSender);
                    }
                    etPaymentTerms.setText(document.getString("paymentTerms"));
                    etPaymentDescription.setText(document.getString("paymentDescription"));

                    Double originLat = document.getDouble("originLatitude");
                    Double originLng = document.getDouble("originLongitude");
                    Double destinationLat = document.getDouble("destinationLatitude");
                    Double destinationLng = document.getDouble("destinationLongitude");
                    String origin = document.getString("origin");
                    String destination = document.getString("destination");

                    if (origin != null && originLat != null && originLng != null) {
                        selectedOrigin = new AddressSuggestion(origin, originLat, originLng);
                        selectingOrigin = true;
                        etOrigin.setText(origin, false);
                        selectingOrigin = false;
                    }
                    if (destination != null && destinationLat != null && destinationLng != null) {
                        selectedDestination = new AddressSuggestion(destination, destinationLat, destinationLng);
                        selectingDestination = true;
                        etDestination.setText(destination, false);
                        selectingDestination = false;
                    }

                    updateMapMarkers();
                    calculateAndShowDistance();
                    btnPublishLoad.setEnabled(true);
                })
                .addOnFailureListener(error -> {
                    Toast.makeText(this, "İlan yüklenemedi: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    finish();
                });
    }

    // --------------------------------------------------
    // HARİTA
    // --------------------------------------------------

    private void setupMap() {

        loadMap.setTileSource(new OnlineTileSourceBase(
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
            public String getTileURLString(long mapTileIndex) {

                String apiKey = BuildConfig.STADIA_API_KEY;

                return getBaseUrl()
                        + MapTileIndex.getZoom(mapTileIndex)
                        + "/"
                        + MapTileIndex.getX(mapTileIndex)
                        + "/"
                        + MapTileIndex.getY(mapTileIndex)
                        + ".png?api_key="
                        + apiKey;
            }
        });

        loadMap.setMultiTouchControls(true);
        loadMap.getController().setZoom(5.5);
        loadMap.getController().setCenter(
                new GeoPoint(39.0, 35.0)
        );
    }

    private void updateMapMarkers() {

        if (loadMap == null) {
            return;
        }

        if (originMarker != null) {
            loadMap.getOverlays().remove(originMarker);
            originMarker = null;
        }

        if (destinationMarker != null) {
            loadMap.getOverlays().remove(destinationMarker);
            destinationMarker = null;
        }

        // Yükün alınacağı konum
        if (selectedOrigin != null) {

            GeoPoint originPoint = new GeoPoint(
                    selectedOrigin.latitude,
                    selectedOrigin.longitude
            );

            originMarker = new Marker(loadMap);

            originMarker.setIcon(
                    ContextCompat.getDrawable(
                            this,
                            R.drawable.ic_marker_origin
                    )
            );

            originMarker.setPosition(originPoint);
            originMarker.setTitle("Yükün Alınacağı Yer");
            originMarker.setSnippet(selectedOrigin.address);

            originMarker.setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
            );

            loadMap.getOverlays().add(originMarker);
        }

        // Yükün teslim edileceği konum
        if (selectedDestination != null) {

            GeoPoint destinationPoint = new GeoPoint(
                    selectedDestination.latitude,
                    selectedDestination.longitude
            );

            destinationMarker = new Marker(loadMap);

            destinationMarker.setIcon(
                    ContextCompat.getDrawable(
                            this,
                            R.drawable.ic_marker_destination
                    )
            );

            destinationMarker.setPosition(destinationPoint);
            destinationMarker.setTitle(
                    "Yükün Teslim Edileceği Yer"
            );

            destinationMarker.setSnippet(
                    selectedDestination.address
            );

            destinationMarker.setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
            );

            loadMap.getOverlays().add(destinationMarker);
        }

        // İki konum da seçildiyse ortalarına odaklan
        if (selectedOrigin != null
                && selectedDestination != null) {

            double centerLatitude =
                    (selectedOrigin.latitude
                            + selectedDestination.latitude) / 2;

            double centerLongitude =
                    (selectedOrigin.longitude
                            + selectedDestination.longitude) / 2;

            loadMap.getController().setCenter(
                    new GeoPoint(
                            centerLatitude,
                            centerLongitude
                    )
            );

            loadMap.getController().setZoom(6.5);

        } else if (selectedOrigin != null) {

            loadMap.getController().setCenter(
                    new GeoPoint(
                            selectedOrigin.latitude,
                            selectedOrigin.longitude
                    )
            );

            loadMap.getController().setZoom(12.0);

        } else if (selectedDestination != null) {

            loadMap.getController().setCenter(
                    new GeoPoint(
                            selectedDestination.latitude,
                            selectedDestination.longitude
                    )
            );

            loadMap.getController().setZoom(12.0);
        }

        loadMap.invalidate();
    }

    // --------------------------------------------------
    // ADRES OTOMATİK TAMAMLAMA
    // --------------------------------------------------

    private void setupAddressAutocomplete() {

        originAdapter = new ArrayAdapter<>(
                this,
                R.layout.item_address_suggestion,
                new ArrayList<>()
        );

        destinationAdapter = new ArrayAdapter<>(
                this,
                R.layout.item_address_suggestion,
                new ArrayList<>()
        );

        etOrigin.setThreshold(3);
        etDestination.setThreshold(3);

        etOrigin.setAdapter(originAdapter);
        etDestination.setAdapter(destinationAdapter);

        etOrigin.setOnItemClickListener(
                (parent, view, position, id) -> {

                    if (position >= originSuggestions.size()) {
                        return;
                    }

                    AddressSuggestion suggestion =
                            originSuggestions.get(position);

                    originRequestId++;

                    if (originSearchRunnable != null) {
                        handler.removeCallbacks(originSearchRunnable);
                    }

                    selectingOrigin = true;

                    etOrigin.setText(
                            suggestion.address,
                            false
                    );

                    etOrigin.setSelection(
                            etOrigin.getText().length()
                    );

                    selectingOrigin = false;
                    selectedOrigin = suggestion;

                    etOrigin.dismissDropDown();
                    updateMapMarkers();
                    calculateAndShowDistance();
                }
        );

        etDestination.setOnItemClickListener(
                (parent, view, position, id) -> {

                    if (position >= destinationSuggestions.size()) {
                        return;
                    }

                    AddressSuggestion suggestion =
                            destinationSuggestions.get(position);

                    destinationRequestId++;

                    if (destinationSearchRunnable != null) {
                        handler.removeCallbacks(
                                destinationSearchRunnable
                        );
                    }

                    selectingDestination = true;

                    etDestination.setText(
                            suggestion.address,
                            false
                    );

                    etDestination.setSelection(
                            etDestination.getText().length()
                    );

                    selectingDestination = false;
                    selectedDestination = suggestion;

                    etDestination.dismissDropDown();
                    updateMapMarkers();
                    calculateAndShowDistance();
                }
        );

        etOrigin.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence text,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence text,
                    int start,
                    int before,
                    int count
            ) {
                if (!selectingOrigin) {
                    selectedOrigin = null;
                    updateMapMarkers();
                    calculateAndShowDistance();
                }
            }

            @Override
            public void afterTextChanged(Editable text) {

                if (!selectingOrigin) {
                    searchAddress(
                            text.toString().trim(),
                            true
                    );
                }
            }
        });

        etDestination.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence text,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence text,
                    int start,
                    int before,
                    int count
            ) {
                if (!selectingDestination) {
                    selectedDestination = null;
                    updateMapMarkers();
                    calculateAndShowDistance();
                }
            }

            @Override
            public void afterTextChanged(Editable text) {

                if (!selectingDestination) {
                    searchAddress(
                            text.toString().trim(),
                            false
                    );
                }
            }
        });
    }

    private void searchAddress(
            String query,
            boolean isOrigin
    ) {

        Runnable oldRunnable = isOrigin
                ? originSearchRunnable
                : destinationSearchRunnable;

        if (oldRunnable != null) {
            handler.removeCallbacks(oldRunnable);
        }

        Future<?> oldFuture = isOrigin
                ? originSearchFuture
                : destinationSearchFuture;

        if (oldFuture != null && !oldFuture.isDone()) {
            oldFuture.cancel(true);
        }

        int requestId;

        if (isOrigin) {
            requestId = ++originRequestId;
        } else {
            requestId = ++destinationRequestId;
        }

        if (query.length() < 3) {

            clearAddressSuggestions(isOrigin);
            return;
        }

        showAddressStatus(
                isOrigin,
                "Adres aranıyor...",
                "#68788C"
        );

        Runnable newRunnable = () -> {
            Future<?> newFuture = executor.submit(() -> {

                    List<AddressSuggestion> results =
                            getAddressSuggestions(query);

                    runOnUiThread(() ->
                            showAddressSuggestions(
                                    results,
                                    isOrigin,
                                    requestId
                            )
                    );
                });

            if (isOrigin) {
                originSearchFuture = newFuture;
            } else {
                destinationSearchFuture = newFuture;
            }
        };

        if (isOrigin) {
            originSearchRunnable = newRunnable;
        } else {
            destinationSearchRunnable = newRunnable;
        }

        handler.postDelayed(newRunnable, 900);
    }

    private void showAddressSuggestions(
            List<AddressSuggestion> results,
            boolean isOrigin,
            int requestId
    ) {

        if (isFinishing() || isDestroyed()) {
            return;
        }

        if (isOrigin && requestId != originRequestId) {
            return;
        }

        if (!isOrigin && requestId != destinationRequestId) {
            return;
        }

        android.util.Log.d(
                "NakBulPhoton",
                "Bulunan adres sayısı: " + results.size()
        );

        List<AddressSuggestion> suggestionList =
                isOrigin
                        ? originSuggestions
                        : destinationSuggestions;

        AutoCompleteTextView addressView =
                isOrigin
                        ? etOrigin
                        : etDestination;

        suggestionList.clear();
        suggestionList.addAll(results);

        renderInlineSuggestions(results, isOrigin);

        if (results.isEmpty()) {
            addressView.dismissDropDown();
            showAddressStatus(
                    isOrigin,
                    "Adres bulunamadı. İnternet bağlantısını kontrol edin.",
                    "#C62828"
            );
            return;
        }

        List<String> labels = new ArrayList<>();

        for (AddressSuggestion suggestion : results) {
            labels.add(suggestion.address);
        }

        ArrayAdapter<String> newAdapter =
                new AddressSuggestionAdapter(
                        this,
                        labels
                );

        if (isOrigin) {
            originAdapter = newAdapter;
            etOrigin.setAdapter(originAdapter);
        } else {
            destinationAdapter = newAdapter;
            etDestination.setAdapter(destinationAdapter);
        }

        addressView.setDropDownWidth(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT
        );

        addressView.setDropDownHeight(600);
        addressView.setDropDownBackgroundDrawable(
                new android.graphics.drawable.ColorDrawable(
                        android.graphics.Color.WHITE
                )
        );

        addressView.postDelayed(() -> {

            if (!isFinishing()
                    && !isDestroyed()
                    && addressView.hasFocus()
                    && newAdapter.getCount() > 0) {

                addressView.showDropDown();
            }

        }, 100);
    }

    private void renderInlineSuggestions(
            List<AddressSuggestion> results,
            boolean isOrigin
    ) {
        LinearLayout container = isOrigin
                ? originSuggestionContainer
                : destinationSuggestionContainer;

        container.removeAllViews();

        if (results.isEmpty()) {
            container.setVisibility(View.GONE);
            return;
        }

        int horizontalPadding = (int) (14 * getResources()
                .getDisplayMetrics().density);
        int verticalPadding = (int) (12 * getResources()
                .getDisplayMetrics().density);

        for (AddressSuggestion suggestion : results) {
            TextView row = new TextView(this);
            row.setText(suggestion.address);
            row.setTextColor(android.graphics.Color.parseColor("#0F2942"));
            row.setTextSize(14);
            row.setBackgroundColor(android.graphics.Color.WHITE);
            row.setPadding(
                    horizontalPadding,
                    verticalPadding,
                    horizontalPadding,
                    verticalPadding
            );

            row.setOnClickListener(view -> {
                if (isOrigin) {
                    originRequestId++;
                    selectingOrigin = true;
                    etOrigin.setText(suggestion.address, false);
                    etOrigin.setSelection(etOrigin.length());
                    selectingOrigin = false;
                    selectedOrigin = suggestion;
                    etOrigin.dismissDropDown();
                } else {
                    destinationRequestId++;
                    selectingDestination = true;
                    etDestination.setText(suggestion.address, false);
                    etDestination.setSelection(etDestination.length());
                    selectingDestination = false;
                    selectedDestination = suggestion;
                    etDestination.dismissDropDown();
                }

                container.removeAllViews();
                container.setVisibility(View.GONE);
                updateMapMarkers();
                calculateAndShowDistance();
            });

            container.addView(row, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
        }

        container.setVisibility(View.VISIBLE);
        container.bringToFront();
    }

    private void showAddressStatus(
            boolean isOrigin,
            String message,
            String color
    ) {
        LinearLayout container = isOrigin
                ? originSuggestionContainer
                : destinationSuggestionContainer;

        container.removeAllViews();

        TextView statusView = new TextView(this);
        statusView.setText(message);
        statusView.setTextColor(
                android.graphics.Color.parseColor(color)
        );
        statusView.setTextSize(13);

        int padding = (int) (12 * getResources()
                .getDisplayMetrics().density);
        statusView.setPadding(padding, padding, padding, padding);
        statusView.setBackgroundColor(android.graphics.Color.WHITE);

        container.addView(statusView);
        container.setVisibility(View.VISIBLE);
    }

    private void clearAddressSuggestions(
            boolean isOrigin
    ) {

        ArrayAdapter<String> adapter =
                isOrigin
                        ? originAdapter
                        : destinationAdapter;

        AutoCompleteTextView addressView =
                isOrigin
                        ? etOrigin
                        : etDestination;

        List<AddressSuggestion> suggestionList =
                isOrigin
                        ? originSuggestions
                        : destinationSuggestions;

        suggestionList.clear();
        adapter.clear();
        adapter.notifyDataSetChanged();
        addressView.dismissDropDown();

        LinearLayout container = isOrigin
                ? originSuggestionContainer
                : destinationSuggestionContainer;
        container.removeAllViews();
        container.setVisibility(View.GONE);
    }

    // --------------------------------------------------
    // PHOTON ADRES ARAMA
    // --------------------------------------------------

    private List<AddressSuggestion> getAddressSuggestions(
            String query
    ) {
        String cacheKey = query.trim().toLowerCase(Locale.ROOT);
        List<AddressSuggestion> cached = addressCache.get(cacheKey);

        if (cached != null) {
            return new ArrayList<>(cached);
        }

        List<AddressSuggestion> results =
                getPhotonAddressSuggestions(query);

        if (results.isEmpty() && !Thread.currentThread().isInterrupted()) {
            android.util.Log.d(
                    "NakBulAddress",
                    "Photon sonuç vermedi, Nominatim deneniyor."
            );
            results = getNominatimAddressSuggestions(query);
        }

        if (!results.isEmpty()) {
            addressCache.put(cacheKey, new ArrayList<>(results));
        }

        return results;
    }

    private List<AddressSuggestion> getPhotonAddressSuggestions(
            String query
    ) {

        List<AddressSuggestion> results =
                new ArrayList<>();

        HttpURLConnection connection = null;

        try {

            String encodedQuery = URLEncoder.encode(
                    query,
                    StandardCharsets.UTF_8.name()
            );

            URL url = new URL(
                    "https://photon.komoot.io/api/?q="
                            + encodedQuery
                            + "&limit=5"
            );

            connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            connection.setRequestProperty(
                    "User-Agent",
                    "NakBulAndroidApp/1.0"
            );

            connection.setRequestProperty(
                    "Accept-Language",
                    "tr-TR,tr;q=0.9,en;q=0.8"
            );

            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            int responseCode =
                    connection.getResponseCode();

            android.util.Log.d(
                    "NakBulPhoton",
                    "Photon yanıt kodu: " + responseCode
            );

            if (responseCode < 200
                    || responseCode >= 300) {

                android.util.Log.e(
                        "NakBulPhoton",
                        "Photon isteği başarısız. HTTP kodu: "
                                + responseCode
                );

                return results;
            }

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    connection.getInputStream(),
                                    StandardCharsets.UTF_8
                            )
                    );

            StringBuilder response =
                    new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();

            JSONObject json =
                    new JSONObject(response.toString());

            JSONArray features =
                    json.optJSONArray("features");

            if (features == null) {
                return results;
            }

            for (int i = 0; i < features.length(); i++) {

                JSONObject feature =
                        features.optJSONObject(i);

                if (feature == null) {
                    continue;
                }

                JSONObject properties =
                        feature.optJSONObject("properties");

                JSONObject geometry =
                        feature.optJSONObject("geometry");

                if (properties == null
                        || geometry == null) {
                    continue;
                }

                JSONArray coordinates =
                        geometry.optJSONArray("coordinates");

                if (coordinates == null
                        || coordinates.length() < 2) {
                    continue;
                }

                double longitude =
                        coordinates.optDouble(
                                0,
                                Double.NaN
                        );

                double latitude =
                        coordinates.optDouble(
                                1,
                                Double.NaN
                        );

                if (Double.isNaN(longitude)
                        || Double.isNaN(latitude)) {
                    continue;
                }

                String address =
                        buildAddress(properties);

                if (!address.isEmpty()) {

                    results.add(
                            new AddressSuggestion(
                                    address,
                                    latitude,
                                    longitude
                            )
                    );
                }
            }

        } catch (Exception exception) {

            android.util.Log.e(
                    "NakBulPhoton",
                    "Adres arama hatası",
                    exception
            );

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }

        return results;
    }

    private List<AddressSuggestion> getNominatimAddressSuggestions(
            String query
    ) {
        List<AddressSuggestion> results = new ArrayList<>();
        HttpURLConnection connection = null;

        try {
            String encodedQuery = URLEncoder.encode(
                    query,
                    StandardCharsets.UTF_8.name()
            );

            URL url = new URL(
                    "https://nominatim.openstreetmap.org/search"
                            + "?format=jsonv2&addressdetails=1&limit=5&q="
                            + encodedQuery
            );

            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty(
                    "User-Agent",
                    "NakBulAndroidApp/1.0 (address-search)"
            );
            connection.setRequestProperty(
                    "Accept-Language",
                    "tr-TR,tr;q=0.9,en;q=0.8"
            );
            connection.setRequestProperty("Accept", "application/json");

            int responseCode = connection.getResponseCode();

            android.util.Log.d(
                    "NakBulAddress",
                    "Nominatim yanıt kodu: " + responseCode
            );

            if (responseCode < 200 || responseCode >= 300) {
                return results;
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            connection.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            JSONArray places = new JSONArray(response.toString());

            for (int i = 0; i < places.length(); i++) {
                JSONObject place = places.optJSONObject(i);
                if (place == null) {
                    continue;
                }

                String displayName = place.optString("display_name", "");
                String latitudeText = place.optString("lat", "");
                String longitudeText = place.optString("lon", "");

                if (displayName.isEmpty()
                        || latitudeText.isEmpty()
                        || longitudeText.isEmpty()) {
                    continue;
                }

                results.add(new AddressSuggestion(
                        displayName,
                        Double.parseDouble(latitudeText),
                        Double.parseDouble(longitudeText)
                ));
            }

        } catch (Exception exception) {
            android.util.Log.e(
                    "NakBulAddress",
                    "Nominatim adres arama hatası",
                    exception
            );
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }

        return results;
    }

    private String buildAddress(
            JSONObject properties
    ) {

        StringBuilder address =
                new StringBuilder();

        String[] fields = {
                "name",
                "street",
                "housenumber",
                "district",
                "city",
                "county",
                "state",
                "country"
        };

        for (String field : fields) {

            String value =
                    properties.optString(field, "");

            if (!value.isEmpty()
                    && !value.equals("null")
                    && !address.toString().contains(value)) {

                if (address.length() > 0) {
                    address.append(", ");
                }

                address.append(value);
            }
        }

        return address.toString();
    }

    // --------------------------------------------------
    // İLAN YAYINLAMA
    // --------------------------------------------------

    private void publishLoad() {

        String title =
                etLoadTitle.getText().toString().trim();

        String origin =
                etOrigin.getText().toString().trim();

        String destination =
                etDestination.getText().toString().trim();

        String cargoType =
                etCargoType.getText().toString().trim();

        String tonnageText =
                etTonnage.getText().toString().trim();

        String volumeM3Text = etVolumeM3.getText().toString().trim();
        String palletCountText =
                etPalletCount.getText().toString().trim();

        String vehicleType =
                etVehicleType.getText().toString().trim();

        String description =
                etLoadDescription
                        .getText()
                        .toString()
                        .trim();

        String readyDate = etReadyDate.getText().toString().trim();
        String loadScope = rgLoadScope.getCheckedRadioButtonId() == R.id.rbPartialLoad
                ? "Parsiyel"
                : "Komple";
        String customsStatus = rgCustomsStatus.getCheckedRadioButtonId() == R.id.rbCustoms
                ? "Gümrüklü"
                : "Gümrüksüz";
        int paymentPayerId = rgPaymentPayer.getCheckedRadioButtonId();
        String paymentPayer = paymentPayerId == R.id.rbPaymentReceiver
                ? "Alıcı"
                : paymentPayerId == R.id.rbPaymentShared ? "Paylaşımlı" : "Gönderici";
        String paymentTerms = etPaymentTerms.getText().toString().trim();
        String paymentDescription = etPaymentDescription.getText().toString().trim();

        if (title.isEmpty()
                || origin.isEmpty()
                || destination.isEmpty()
                || cargoType.isEmpty()
                || tonnageText.isEmpty()
                || volumeM3Text.isEmpty()
                || palletCountText.isEmpty()
                || vehicleType.isEmpty()
                || readyDate.isEmpty()
                || paymentTerms.isEmpty()) {

            Toast.makeText(
                    this,
                    "Lütfen zorunlu alanları doldur.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (selectedOrigin == null
                || selectedDestination == null) {

            Toast.makeText(
                    this,
                    "Lütfen başlangıç ve varış adreslerini "
                            + "önerilerden seç.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        double tonnage;
        double volumeM3;

        try {

            tonnage = Double.parseDouble(
                    tonnageText.replace(",", ".")
            );

            if (tonnage <= 0) {

                etTonnage.setError(
                        "Ağırlık sıfırdan büyük olmalı."
                );

                return;
            }

        } catch (NumberFormatException exception) {

            etTonnage.setError(
                    "Geçerli bir ağırlık gir."
            );

            return;
        }

        try {
            volumeM3 = Double.parseDouble(volumeM3Text.replace(",", "."));
            if (volumeM3 <= 0) {
                etVolumeM3.setError("Hacim sıfırdan büyük olmalı.");
                return;
            }
        } catch (NumberFormatException exception) {
            etVolumeM3.setError("Geçerli bir m³ değeri gir.");
            return;
        }

        int palletCount;

        try {
            palletCount = Integer.parseInt(palletCountText);

            if (palletCount <= 0) {
                etPalletCount.setError("Palet sayısı sıfırdan büyük olmalı.");
                return;
            }
        } catch (NumberFormatException exception) {
            etPalletCount.setError("Geçerli bir palet sayısı gir.");
            return;
        }

        if (auth.getCurrentUser() == null) {

            Toast.makeText(
                    this,
                    "Tekrar giriş yapmalısın.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        btnPublishLoad.setEnabled(false);
        btnPublishLoad.setText(
                "Mesafe hesaplanıyor..."
        );

        double finalTonnage = tonnage;
        double finalVolumeM3 = volumeM3;
        int finalPalletCount = palletCount;

        AddressSuggestion originPoint =
                selectedOrigin;

        AddressSuggestion destinationPoint =
                selectedDestination;

        executor.execute(() -> {

            Double distanceKm =
                    getDrivingDistance(
                            originPoint.longitude,
                            originPoint.latitude,
                            destinationPoint.longitude,
                            destinationPoint.latitude
                    );

            FuelPriceInfo fuelPriceInfo = getCurrentDieselPrice();

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (distanceKm == null
                        || distanceKm <= 0) {

                    btnPublishLoad.setEnabled(true);
                    btnPublishLoad.setText(
                            "İlanı Yayınla"
                    );

                    Toast.makeText(
                            this,
                            "Mesafe hesaplanamadı. "
                                    + "Adresleri kontrol et.",
                            Toast.LENGTH_LONG
                    ).show();

                    return;
                }

                saveLoad(
                        title,
                        origin,
                        destination,
                        cargoType,
                        finalTonnage,
                        finalVolumeM3,
                        finalPalletCount,
                        vehicleType,
                        description,
                        readyDate,
                        loadScope,
                        customsStatus,
                        paymentPayer,
                        paymentTerms,
                        paymentDescription,
                        fuelPriceInfo,
                        distanceKm,
                        originPoint,
                        destinationPoint
                );
            });
        });
    }

    // --------------------------------------------------
    // OSRM MESAFE HESAPLAMA
    // --------------------------------------------------
    private void calculateAndShowDistance() {

        int requestId = ++distanceRequestId;

        if (selectedOrigin == null
                || selectedDestination == null) {

            calculatedDistanceKm = null;

            tvRouteDistance.setText(
                    "Mesafe hesaplamak için iki adres seçin."
            );

            return;
        }

        AddressSuggestion originPoint =
                selectedOrigin;

        AddressSuggestion destinationPoint =
                selectedDestination;

        calculatedDistanceKm = null;

        tvRouteDistance.setText(
                "Karayolu mesafesi hesaplanıyor..."
        );

        executor.execute(() -> {

            Double distanceKm = getDrivingDistance(
                    originPoint.longitude,
                    originPoint.latitude,
                    destinationPoint.longitude,
                    destinationPoint.latitude
            );

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (requestId != distanceRequestId) {
                    return;
                }

                if (distanceKm == null
                        || distanceKm <= 0) {

                    calculatedDistanceKm = null;

                    tvRouteDistance.setText(
                            "Mesafe hesaplanamadı. "
                                    + "Adresleri kontrol edin."
                    );

                    return;
                }

                calculatedDistanceKm = distanceKm;

                tvRouteDistance.setText(
                        String.format(
                                Locale.getDefault(),
                                "Karayolu mesafesi: %.1f km",
                                distanceKm
                        )
                );
            });
        });
    }

    private Double getDrivingDistance(
            double originLongitude,
            double originLatitude,
            double destinationLongitude,
            double destinationLatitude
    ) {

        HttpURLConnection connection = null;

        try {

            String coordinates = String.format(
                    Locale.US,
                    "%.6f,%.6f;%.6f,%.6f",
                    originLongitude,
                    originLatitude,
                    destinationLongitude,
                    destinationLatitude
            );

            URL url = new URL(
                    "https://router.project-osrm.org/"
                            + "route/v1/driving/"
                            + coordinates
                            + "?overview=false"
            );

            connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            connection.setRequestProperty(
                    "User-Agent",
                    "NakBulAndroidApp/1.0"
            );

            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            int responseCode =
                    connection.getResponseCode();

            if (responseCode < 200
                    || responseCode >= 300) {

                android.util.Log.e(
                        "NakBulOSRM",
                        "OSRM isteği başarısız. HTTP kodu: "
                                + responseCode
                );

                return null;
            }

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    connection.getInputStream(),
                                    StandardCharsets.UTF_8
                            )
                    );

            StringBuilder response =
                    new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();

            JSONObject json =
                    new JSONObject(response.toString());

            if (!"Ok".equals(
                    json.optString("code")
            )) {
                return null;
            }

            JSONArray routes =
                    json.optJSONArray("routes");

            if (routes == null
                    || routes.length() == 0) {
                return null;
            }

            double distanceMeters =
                    routes
                            .getJSONObject(0)
                            .getDouble("distance");

            return distanceMeters / 1000.0;

        } catch (Exception exception) {

            android.util.Log.e(
                    "NakBulOSRM",
                    "Mesafe hesaplama hatası",
                    exception
            );

            return null;

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // --------------------------------------------------
    // FİYAT HESAPLAMA VE FIREBASE KAYDI
    // --------------------------------------------------

    private static class FuelPriceInfo {
        final Double pricePerLiter;
        final String source;
        final String effectiveDate;

        FuelPriceInfo(Double pricePerLiter, String source, String effectiveDate) {
            this.pricePerLiter = pricePerLiter;
            this.source = source;
            this.effectiveDate = effectiveDate;
        }
    }

    /** EPDK motorin ortalamasını alır, hata durumunda son başarılı değeri kullanır. */
    private FuelPriceInfo getCurrentDieselPrice() {
        android.content.SharedPreferences preferences =
                getSharedPreferences(FUEL_PREFS, MODE_PRIVATE);
        long cachedAt = preferences.getLong("cachedAt", 0L);
        float cachedPrice = preferences.getFloat("price", 0f);
        String cachedDate = preferences.getString("effectiveDate", "");

        if (cachedPrice > 0
                && System.currentTimeMillis() - cachedAt < FUEL_CACHE_DURATION_MS) {
            return new FuelPriceInfo((double) cachedPrice, "EPDK (önbellek)", cachedDate);
        }

        try {
            JSONArray rows = new JSONArray(requestEpdkFuelPrices(6));
            String latestDate = "";
            double total = 0;
            int count = 0;

            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.optJSONObject(i);
                if (row == null || !"Motorin".equalsIgnoreCase(row.optString("YakitTipi"))) {
                    continue;
                }
                String date = row.optString("GecerlilikTarihi", "");
                double price = row.optDouble("OrtalamaFiyat", 0);
                if (price <= 0 || date.isEmpty()) continue;

                if (date.compareTo(latestDate) > 0) {
                    latestDate = date;
                    total = price;
                    count = 1;
                } else if (date.equals(latestDate)) {
                    total += price;
                    count++;
                }
            }

            if (count > 0) {
                double currentPrice = total / count;
                preferences.edit()
                        .putFloat("price", (float) currentPrice)
                        .putLong("cachedAt", System.currentTimeMillis())
                        .putString("effectiveDate", latestDate)
                        .apply();
                return new FuelPriceInfo(currentPrice, "EPDK", latestDate);
            }
        } catch (Exception exception) {
            android.util.Log.w("NakBulFuel", "Güncel motorin fiyatı alınamadı", exception);
        }

        if (cachedPrice > 0) {
            return new FuelPriceInfo((double) cachedPrice, "EPDK (son bilinen)", cachedDate);
        }
        return new FuelPriceInfo(null, "Mesafe bazlı yedek hesap", "");
    }

    /** EPDK uç noktası GET gövdesi istediğinden hafif bir HTTPS isteği gönderilir. */
    private String requestEpdkFuelPrices(int plateCode) throws Exception {
        String host = "apigateway.epdk.gov.tr";
        String path = "/petrolPiyasasiIllereGoreAkaryakitFiyatlari/";
        byte[] body = ("{\"ilPlakaKodu\":" + plateCode + "}")
                .getBytes(StandardCharsets.UTF_8);
        SSLSocket socket = (SSLSocket) SSLSocketFactory.getDefault().createSocket(host, 443);
        socket.setSoTimeout(20000);
        socket.startHandshake();

        try {
            OutputStream output = socket.getOutputStream();
            String headers = "GET " + path + " HTTP/1.1\r\n"
                    + "Host: " + host + "\r\n"
                    + "User-Agent: NakBulAndroidApp/1.3\r\n"
                    + "Accept: application/json\r\n"
                    + "Accept-Encoding: identity\r\n"
                    + "Content-Type: application/json\r\n"
                    + "Content-Length: " + body.length + "\r\n"
                    + "Connection: close\r\n\r\n";
            output.write(headers.getBytes(StandardCharsets.US_ASCII));
            output.write(body);
            output.flush();

            ByteArrayOutputStream response = new ByteArrayOutputStream();
            InputStream input = socket.getInputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                response.write(buffer, 0, read);
            }

            String raw = response.toString(StandardCharsets.UTF_8.name());
            int headerEnd = raw.indexOf("\r\n\r\n");
            if (headerEnd < 0 || !raw.startsWith("HTTP/1.1 200")) {
                throw new IllegalStateException("EPDK HTTP yanıtı başarısız");
            }
            String responseHeaders = raw.substring(0, headerEnd).toLowerCase(Locale.ROOT);
            String responseBody = raw.substring(headerEnd + 4);
            return responseHeaders.contains("transfer-encoding: chunked")
                    ? decodeChunkedBody(responseBody)
                    : responseBody;
        } finally {
            socket.close();
        }
    }

    private String decodeChunkedBody(String body) {
        StringBuilder decoded = new StringBuilder();
        int position = 0;
        while (position < body.length()) {
            int lineEnd = body.indexOf("\r\n", position);
            if (lineEnd < 0) break;
            String sizeText = body.substring(position, lineEnd).split(";", 2)[0].trim();
            int chunkSize = Integer.parseInt(sizeText, 16);
            if (chunkSize == 0) break;
            int chunkStart = lineEnd + 2;
            int chunkEnd = chunkStart + chunkSize;
            if (chunkEnd > body.length()) break;
            decoded.append(body, chunkStart, chunkEnd);
            position = chunkEnd + 2;
        }
        return decoded.toString();
    }

    private void saveLoad(
            String title,
            String origin,
            String destination,
            String cargoType,
            double tonnage,
            double volumeM3,
            int palletCount,
            String vehicleType,
            String description,
            String readyDate,
            String loadScope,
            String customsStatus,
            String paymentPayer,
            String paymentTerms,
            String paymentDescription,
            FuelPriceInfo fuelPriceInfo,
            double distanceKm,
            AddressSuggestion originPoint,
            AddressSuggestion destinationPoint
    ) {

        if (auth.getCurrentUser() == null) {

            btnPublishLoad.setEnabled(true);
            btnPublishLoad.setText(
                    "İlanı Yayınla"
            );

            return;
        }

        String userId =
                auth.getCurrentUser().getUid();

        double vehicleMultiplier = 1.0;

        String vehicle =
                vehicleType.toLowerCase(Locale.ROOT);

        if (vehicle.contains("frigo")) {
            vehicleMultiplier = 1.35;

        } else if (vehicle.contains("lowbed")) {
            vehicleMultiplier = 1.50;

        } else if (vehicle.contains("damper")) {
            vehicleMultiplier = 1.20;
        }

        double tonnageMultiplier =
                1 + (tonnage * 0.02);

        // Çok büyük hacim/desi değerlerinin tahmini orantısız büyütmesini engelle.
        double volumeMultiplier = 1 + Math.min(
                0.35,
                volumeM3 * 0.006
        );

        double distanceBasePrice = distanceKm * 25;
        double fuelBasedPrice = fuelPriceInfo.pricePerLiter == null
                ? 0
                : distanceKm * 0.32 * fuelPriceInfo.pricePerLiter * 1.65;
        double basePrice = Math.max(distanceBasePrice, fuelBasedPrice)
                * tonnageMultiplier
                * volumeMultiplier
                * vehicleMultiplier;

        double minimumPrice =
                Math.round(
                        basePrice * 0.90 / 100
                ) * 100;

        double maximumPrice =
                Math.round(
                        basePrice * 1.10 / 100
                ) * 100;

        Map<String, Object> load =
                new HashMap<>();

        load.put("title", title);
        load.put("origin", origin);
        load.put("destination", destination);
        load.put(
                "route",
                origin + " → " + destination
        );

        load.put(
                "originLatitude",
                originPoint.latitude
        );

        load.put(
                "originLongitude",
                originPoint.longitude
        );

        load.put(
                "destinationLatitude",
                destinationPoint.latitude
        );

        load.put(
                "destinationLongitude",
                destinationPoint.longitude
        );

        load.put("distanceKm", distanceKm);
        load.put("cargoType", cargoType);
        load.put("tonnage", tonnage);
        load.put("volumeM3", volumeM3);
        load.put("palletCount", palletCount);
        load.put("vehicleType", vehicleType);
        load.put("description", description);
        load.put("readyDate", readyDate);
        load.put("loadScope", loadScope);
        load.put("customsStatus", customsStatus);
        load.put("paymentPayer", paymentPayer);
        load.put("paymentTerms", paymentTerms);
        load.put("paymentDescription", paymentDescription);
        load.put("fuelPricePerLiter", fuelPriceInfo.pricePerLiter);
        load.put("fuelPriceSource", fuelPriceInfo.source);
        load.put("fuelPriceEffectiveDate", fuelPriceInfo.effectiveDate);
        load.put(
                "estimatedPriceMin",
                minimumPrice
        );

        load.put(
                "estimatedPriceMax",
                maximumPrice
        );

        load.put("priceCurrency", "TRY");
        load.put("updatedAt", FieldValue.serverTimestamp());

        boolean editing = editingLoadId != null && !editingLoadId.trim().isEmpty();
        if (!editing) {
            load.put("ownerId", userId);
            load.put("status", "Aktif");
            load.put("deleted", false);
            load.put("createdAt", FieldValue.serverTimestamp());
        }

        com.google.android.gms.tasks.Task<?> saveTask = editing
                ? db.collection("loads").document(editingLoadId).update(load)
                : db.collection("loads").add(load);

        saveTask
                .addOnSuccessListener(
                        result -> {

                            if (editing) {
                                Toast.makeText(
                                        this,
                                        "İlan başarıyla güncellendi.",
                                        Toast.LENGTH_LONG
                                ).show();
                                finish();
                                return;
                            }

                            Toast.makeText(
                                    this,
                                    String.format(
                                            Locale.getDefault(),
                                            "İlan yayınlandı! "
                                                    + "Mesafe: %.1f km | "
                                                    + "Tahmini: %,.0f - "
                                                    + "%,.0f TL",
                                            distanceKm,
                                            minimumPrice,
                                            maximumPrice
                                    ),
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();
                        }
                )
                .addOnFailureListener(exception -> {

                    btnPublishLoad.setEnabled(true);
                    btnPublishLoad.setText(
                            "İlanı Yayınla"
                    );

                    Toast.makeText(
                            this,
                            "İlan kaydedilemedi: "
                                    + exception.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // --------------------------------------------------
    // HARİTA YAŞAM DÖNGÜSÜ
    // --------------------------------------------------

    @Override
    protected void onResume() {
        super.onResume();

        if (loadMap != null) {
            loadMap.onResume();
        }
    }

    @Override
    protected void onPause() {

        if (loadMap != null) {
            loadMap.onPause();
        }

        super.onPause();
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);
        executor.shutdownNow();

        super.onDestroy();
    }
}
