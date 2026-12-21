package com.bytburak.nakbul;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.text.InputType;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DriverDashboardActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST = 41;

    private RecyclerView rvFreight;
    private TextView tvWelcome;
    private TextView tvOfferCount;
    private TextView tvActiveLoads;
    private ImageView ivDriverNotifications;
    private BottomNavigationView bottomNavigation;
    private EditText etLoadSearch;

    private FreightAdapter freightAdapter;
    private final List<FreightListing> freightList = new ArrayList<>();
    private final List<FreightListing> allFreightList = new ArrayList<>();
    private boolean capacityFilterEnabled;
    private double maximumTonnage;
    private int maximumPallets;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ListenerRegistration freightListener;
    private ListenerRegistration offersCountListener;
    private ListenerRegistration notificationsListener;
    private final java.util.Set<String> visibleNotificationIds = new java.util.HashSet<>();

    private LocationManager locationManager;
    private LocationListener oneTimeLocationListener;
    private Double driverLatitude;
    private Double driverLongitude;
    private boolean cityDialogShowing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_dashboard);
        NotificationPermissionHelper.requestIfNeeded(this);
        FirestoreNotificationManager.start(this);
        FirestoreNotificationManager.scheduleBackgroundChecks(this);

        findViewById(R.id.openProfile).setOnClickListener(view ->
                openDriverProfile()
        );

        tvWelcome = findViewById(R.id.tvWelcome);
        rvFreight = findViewById(R.id.rvFreight);
        tvOfferCount = findViewById(R.id.tvOfferCount);
        tvActiveLoads = findViewById(R.id.tvActiveLoads);
        ivDriverNotifications = findViewById(R.id.ivDriverNotifications);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        etLoadSearch = findViewById(R.id.etLoadSearch);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        String userName = getIntent().getStringExtra("userName");
        if (userName != null && !userName.trim().isEmpty()) {
            tvWelcome.setText("Merhaba, " + userName);
        }

        setupFreightList();
        setupBottomNavigation();

        etLoadSearch.setFocusable(false);
        etLoadSearch.setOnClickListener(view -> openLoadSearch());
        findViewById(R.id.tvAllLoads).setOnClickListener(view -> openLoadSearch());

        ivDriverNotifications.setOnClickListener(view -> {
            getPreferences(MODE_PRIVATE).edit()
                    .putStringSet("seen_notifications", new java.util.HashSet<>(visibleNotificationIds))
                    .apply();
            findViewById(R.id.driverNotificationDot).setVisibility(View.GONE);
            openDriverOffers();
        });
        requestDriverLocation();
    }

    private void setupFreightList() {
        rvFreight.setLayoutManager(new LinearLayoutManager(this));
        rvFreight.setHasFixedSize(false);

        freightAdapter = new FreightAdapter(freightList, freight -> {
            if (freight.getDocumentId() == null
                    || freight.getDocumentId().isEmpty()) {
                Toast.makeText(this, "İlan kimliği bulunamadı.", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, LoadDetailActivity.class);
            intent.putExtra(LoadDetailActivity.EXTRA_LOAD_ID, freight.getDocumentId());
            startActivity(intent);
        });

        rvFreight.setAdapter(freightAdapter);
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadActiveFreights();
        listenDriverOfferCount();
        listenUnreadNotifications();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
    }

    private void requestDriverLocation() {
        boolean fineGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        if (fineGranted || coarseGranted) {
            acquireDriverLocation();
            return;
        }

        ActivityCompat.requestPermissions(
                this,
                new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                },
                LOCATION_PERMISSION_REQUEST
        );
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode != LOCATION_PERMISSION_REQUEST) {
            return;
        }

        boolean granted = false;
        for (int result : grantResults) {
            if (result == PackageManager.PERMISSION_GRANTED) {
                granted = true;
                break;
            }
        }

        if (granted) {
            acquireDriverLocation();
        } else {
            Toast.makeText(
                    this,
                    "Konum izni verilmedi. Lütfen bulunduğunuz şehri seçin.",
                    Toast.LENGTH_LONG
            ).show();
            showManualCityDialog();
        }
    }

    private void acquireDriverLocation() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED) {
            showManualCityDialog();
            return;
        }

        try {
            Location bestLocation = null;

            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                bestLocation = locationManager.getLastKnownLocation(
                        LocationManager.NETWORK_PROVIDER
                );
            }

            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                Location gpsLocation = locationManager.getLastKnownLocation(
                        LocationManager.GPS_PROVIDER
                );

                if (gpsLocation != null
                        && (bestLocation == null
                        || gpsLocation.getTime() > bestLocation.getTime())) {
                    bestLocation = gpsLocation;
                }
            }

            if (bestLocation != null) {
                setDriverLocation(
                        bestLocation.getLatitude(),
                        bestLocation.getLongitude(),
                        "Mevcut konumunuz kullanılıyor."
                );
                return;
            }

            String provider = null;
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                provider = LocationManager.NETWORK_PROVIDER;
            } else if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                provider = LocationManager.GPS_PROVIDER;
            }

            if (provider == null) {
                Toast.makeText(
                        this,
                        "Konum servisi kapalı. Şehrinizi elle seçebilirsiniz.",
                        Toast.LENGTH_LONG
                ).show();
                showManualCityDialog();
                return;
            }

            oneTimeLocationListener = new LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location location) {
                    setDriverLocation(
                            location.getLatitude(),
                            location.getLongitude(),
                            "Mevcut konumunuz alındı."
                    );
                    removeLocationUpdates();
                }
            };

            locationManager.requestSingleUpdate(
                    provider,
                    oneTimeLocationListener,
                    getMainLooper()
            );

        } catch (SecurityException exception) {
            android.util.Log.e("NakBulLocation", "Konum alınamadı", exception);
            showManualCityDialog();
        }
    }

    private void setDriverLocation(
            double latitude,
            double longitude,
            String message
    ) {
        driverLatitude = latitude;
        driverLongitude = longitude;
        applyDistanceAndSort();

        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void showManualCityDialog() {
        if (isFinishing() || cityDialogShowing) {
            return;
        }

        final CityOption[] cities = new CityOption[]{
                new CityOption("Adana", 37.0000, 35.3213),
                new CityOption("Ankara", 39.9334, 32.8597),
                new CityOption("Antalya", 36.8969, 30.7133),
                new CityOption("Bursa", 40.1950, 29.0600),
                new CityOption("Diyarbakır", 37.9144, 40.2306),
                new CityOption("Erzurum", 39.9043, 41.2679),
                new CityOption("Eskişehir", 39.7767, 30.5206),
                new CityOption("Gaziantep", 37.0662, 37.3833),
                new CityOption("İstanbul", 41.0082, 28.9784),
                new CityOption("İzmir", 38.4237, 27.1428),
                new CityOption("Kayseri", 38.7225, 35.4875),
                new CityOption("Konya", 37.8746, 32.4932),
                new CityOption("Malatya", 38.3552, 38.3095),
                new CityOption("Mersin", 36.8121, 34.6415),
                new CityOption("Sakarya", 40.7731, 30.3948),
                new CityOption("Samsun", 41.2867, 36.3300),
                new CityOption("Sivas", 39.7505, 37.0150),
                new CityOption("Şanlıurfa", 37.1674, 38.7955),
                new CityOption("Tekirdağ", 40.9780, 27.5110),
                new CityOption("Trabzon", 41.0015, 39.7178)
        };

        String[] cityNames = new String[cities.length];
        for (int i = 0; i < cities.length; i++) {
            cityNames[i] = cities[i].name;
        }

        cityDialogShowing = true;

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Elle şehir seç")
                .setMessage("Yükleri hangi şehre göre sıralayalım?")
                .setSingleChoiceItems(cityNames, -1, (dialogInterface, which) -> {
                    CityOption selected = cities[which];
                    setDriverLocation(
                            selected.latitude,
                            selected.longitude,
                            selected.name + " konumuna göre sıralandı."
                    );
                    dialogInterface.dismiss();
                })
                .setNegativeButton("Daha sonra", null)
                .create();

        dialog.setOnDismissListener(ignored -> cityDialogShowing = false);
        dialog.show();
    }

    private void loadActiveFreights() {
        if (freightListener != null) {
            freightListener.remove();
        }

        freightListener = db.collection("loads")
                .whereEqualTo("status", "Aktif")
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        android.util.Log.e("NakBulFirestore", "İlanlar yüklenemedi", error);
                        tvActiveLoads.setText("-");
                        Toast.makeText(
                                this,
                                "İlanlar yüklenemedi. İnternet bağlantınızı kontrol edin.",
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    if (snapshot == null) {
                        tvActiveLoads.setText("0");
                        return;
                    }

                    allFreightList.clear();

                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        try {
                            allFreightList.add(createFreightFromDocument(document));
                        } catch (Exception exception) {
                            android.util.Log.e(
                                    "NakBulFirestore",
                                    "İlan okunamadı: " + document.getId(),
                                    exception
                            );
                        }
                    }

                    refreshDisplayedLoads();
                });
    }

    private FreightListing createFreightFromDocument(DocumentSnapshot document) {
        String route = document.getString("route");

        if (route == null || route.trim().isEmpty()) {
            String origin = document.getString("origin");
            String destination = document.getString("destination");
            route = safeText(origin) + " → " + safeText(destination);
        }

        Object tonnageValue = document.get("tonnage");
        String tonnage = tonnageValue != null
                ? String.valueOf(tonnageValue)
                : "Belirtilmedi";
        double tonnageNumber = tonnageValue instanceof Number
                ? ((Number) tonnageValue).doubleValue()
                : 0;

        Object palletValue = document.get("palletCount");
        int palletCount = palletValue instanceof Number
                ? ((Number) palletValue).intValue()
                : 0;

        String vehicleType = document.getString("vehicleType");
        String cargoType = document.getString("cargoType");
        Double distanceValue = document.getDouble("distanceKm");
        Double minimumPriceValue = document.getDouble("estimatedPriceMin");
        Double maximumPriceValue = document.getDouble("estimatedPriceMax");
        Double originLatitude = document.getDouble("originLatitude");
        Double originLongitude = document.getDouble("originLongitude");

        return new FreightListing(
                document.getId(),
                route,
                tonnage,
                tonnageNumber,
                palletCount,
                safeText(vehicleType),
                safeText(cargoType),
                distanceValue != null ? distanceValue : 0,
                minimumPriceValue != null ? minimumPriceValue : 0,
                maximumPriceValue != null ? maximumPriceValue : 0,
                originLatitude != null ? originLatitude : Double.NaN,
                originLongitude != null ? originLongitude : Double.NaN
        );
    }

    private void showCapacityFilterDialog() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding / 2, padding, 0);

        EditText tonnageInput = new EditText(this);
        tonnageInput.setHint("Alabileceğiniz en fazla ton");
        tonnageInput.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        if (maximumTonnage > 0) tonnageInput.setText(String.valueOf(maximumTonnage));

        EditText palletInput = new EditText(this);
        palletInput.setHint("Alabileceğiniz en fazla palet");
        palletInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        if (maximumPallets > 0) palletInput.setText(String.valueOf(maximumPallets));

        content.addView(tonnageInput);
        content.addView(palletInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Araç kapasitesi")
                .setMessage("Ton ve palet kapasitenizi girin.")
                .setView(content)
                .setNegativeButton("İptal", null)
                .setNeutralButton("Filtreyi temizle", null)
                .setPositiveButton("Yükleri göster", null)
                .create();

        dialog.setOnShowListener(ignored -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                String tonText = tonnageInput.getText().toString().trim().replace(',', '.');
                String palletText = palletInput.getText().toString().trim();

                try {
                    double ton = Double.parseDouble(tonText);
                    int pallets = Integer.parseInt(palletText);
                    if (ton <= 0 || pallets <= 0) throw new NumberFormatException();

                    maximumTonnage = ton;
                    maximumPallets = pallets;
                    capacityFilterEnabled = true;
                    etLoadSearch.setText(ton + " ton / " + pallets + " palet kapasitesine uygun yükler");
                    refreshDisplayedLoads();
                    dialog.dismiss();
                } catch (NumberFormatException exception) {
                    Toast.makeText(this, "Geçerli ton ve palet kapasitesi girin.", Toast.LENGTH_SHORT).show();
                }
            });

            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(view -> {
                capacityFilterEnabled = false;
                maximumTonnage = 0;
                maximumPallets = 0;
                etLoadSearch.setText("");
                refreshDisplayedLoads();
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void refreshDisplayedLoads() {
        freightList.clear();
        for (FreightListing freight : allFreightList) {
            if (!capacityFilterEnabled
                    || freight.fitsCapacity(maximumTonnage, maximumPallets)) {
                freightList.add(freight);
            }
        }

        tvActiveLoads.setText(String.valueOf(freightList.size()));
        if (driverLatitude != null && driverLongitude != null) {
            applyDistanceAndSort();
        } else {
            freightAdapter.notifyDataSetChanged();
        }

        if (capacityFilterEnabled && freightList.isEmpty()) {
            Toast.makeText(this, "Kapasitenize uygun aktif ilan bulunamadı.", Toast.LENGTH_SHORT).show();
        }
    }

    private void applyDistanceAndSort() {
        if (driverLatitude == null || driverLongitude == null) {
            return;
        }

        for (FreightListing freight : freightList) {
            if (!freight.hasOriginCoordinates()) {
                freight.updateDriverProximity(-1, "");
                continue;
            }

            float[] results = new float[2];
            Location.distanceBetween(
                    driverLatitude,
                    driverLongitude,
                    freight.getOriginLatitude(),
                    freight.getOriginLongitude(),
                    results
            );

            double distanceKm = results[0] / 1000.0;
            String direction = bearingToDirection(results[1]);
            freight.updateDriverProximity(distanceKm, direction);
        }

        freightList.sort(Comparator.comparingDouble(freight -> {
            double distance = freight.getDriverDistanceKm();
            return distance >= 0 ? distance : Double.MAX_VALUE;
        }));

        freightAdapter.notifyDataSetChanged();
    }

    private String bearingToDirection(float bearing) {
        float normalized = (bearing + 360f) % 360f;

        if (normalized < 22.5f || normalized >= 337.5f) return "Kuzey";
        if (normalized < 67.5f) return "Kuzeydoğu";
        if (normalized < 112.5f) return "Doğu";
        if (normalized < 157.5f) return "Güneydoğu";
        if (normalized < 202.5f) return "Güney";
        if (normalized < 247.5f) return "Güneybatı";
        if (normalized < 292.5f) return "Batı";
        return "Kuzeybatı";
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_home);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) return true;

            if (id == R.id.nav_search) {
                openLoadSearch();
                return false;
            }

            if (id == R.id.nav_offers) {
                openDriverOffers();
                return true;
            }

            if (id == R.id.nav_profile) {
                openDriverProfile();
                return false;
            }

            return false;
        });
    }

    private void openDriverOffers() {
        startActivity(new Intent(this, DriverOffersActivity.class));
    }

    private void openDriverProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra("driver_navigation", true);
        startActivity(intent);
    }

    private void openLoadSearch() {
        startActivity(new Intent(this, LoadSearchActivity.class));
    }

    private void listenDriverOfferCount() {
        if (auth.getCurrentUser() == null) return;

        if (offersCountListener != null) {
            offersCountListener.remove();
        }

        String bidderId = auth.getCurrentUser().getUid();

        offersCountListener = db.collection("offers")
                .whereEqualTo("bidderId", bidderId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) return;

                    int resultCount = 0;
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        String status = document.getString("status");
                        if ("Kabul Edildi".equalsIgnoreCase(status)
                                || "Reddedildi".equalsIgnoreCase(status)) {
                            resultCount++;
                        }
                    }

                    tvOfferCount.setText(String.valueOf(snapshot.size()));
                    updateDriverNotification(resultCount);
                });
    }

    private void updateDriverNotification(int resultCount) {
        if (resultCount > 0) {
            bottomNavigation.getOrCreateBadge(R.id.nav_offers).setNumber(resultCount);
            bottomNavigation.getOrCreateBadge(R.id.nav_offers).setVisible(true);
        } else {
            bottomNavigation.removeBadge(R.id.nav_offers);
        }
    }

    private void listenUnreadNotifications() {
        String uid = auth.getUid();
        if (uid == null) return;
        if (notificationsListener != null) notificationsListener.remove();
        notificationsListener = db.collection("notifications")
                .whereEqualTo("recipientId", uid)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) return;
                    boolean unread = false;
                    visibleNotificationIds.clear();
                    java.util.Set<String> seen = getPreferences(MODE_PRIVATE)
                            .getStringSet("seen_notifications", java.util.Collections.emptySet());
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        visibleNotificationIds.add(document.getId());
                        if (!seen.contains(document.getId())) unread = true;
                    }
                    findViewById(R.id.driverNotificationDot)
                            .setVisibility(unread ? View.VISIBLE : View.GONE);
                });
    }

    private String safeText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "Belirtilmedi";
        }
        return value;
    }

    private void removeLocationUpdates() {
        if (oneTimeLocationListener == null) return;

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        locationManager.removeUpdates(oneTimeLocationListener);
        oneTimeLocationListener = null;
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
        if (notificationsListener != null) {
            notificationsListener.remove();
            notificationsListener = null;
        }

        removeLocationUpdates();
    }

    private static class CityOption {
        final String name;
        final double latitude;
        final double longitude;

        CityOption(String name, double latitude, double longitude) {
            this.name = name;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }
}
