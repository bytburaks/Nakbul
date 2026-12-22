package com.bytburak.nakbul;

import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

final class OwnerNavigation {
    private OwnerNavigation() { }

    static void setup(AppCompatActivity activity, int selectedItem) {
        BottomNavigationView navigation = activity.findViewById(R.id.ownerBottomNav);
        navigation.setSelectedItemId(selectedItem);
        navigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedItem) return true;
            Class<?> destination;
            if (id == R.id.owner_nav_home) destination = OwnerDashboardActivity.class;
            else if (id == R.id.owner_nav_create) destination = OwnerLoadsActivity.class;
            else if (id == R.id.owner_nav_offers) destination = OwnerOffersActivity.class;
            else if (id == R.id.owner_nav_profile) destination = ProfileActivity.class;
            else return false;
            Intent intent = new Intent(activity, destination);
            if (id == R.id.owner_nav_profile) intent.putExtra("owner_navigation", true);
            activity.startActivity(intent);
            activity.finish();
            return true;
        });
    }
}
