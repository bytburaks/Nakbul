package com.bytburak.nakbul;

import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

final class DriverNavigation {
    private DriverNavigation() { }

    static void setup(AppCompatActivity activity, int selectedItem) {
        BottomNavigationView navigation = activity.findViewById(R.id.bottomNavigation);
        navigation.setSelectedItemId(selectedItem);
        navigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedItem) return true;
            Class<?> destination;
            if (id == R.id.nav_home) destination = DriverDashboardActivity.class;
            else if (id == R.id.nav_search) destination = LoadSearchActivity.class;
            else if (id == R.id.nav_offers) destination = DriverOffersActivity.class;
            else if (id == R.id.nav_profile) destination = ProfileActivity.class;
            else return false;
            Intent intent = new Intent(activity, destination);
            if (id == R.id.nav_profile) intent.putExtra("driver_navigation", true);
            activity.startActivity(intent);
            activity.finish();
            return true;
        });
    }
}
