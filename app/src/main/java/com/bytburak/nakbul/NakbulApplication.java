package com.bytburak.nakbul;

import android.app.Application;
import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;

public class NakbulApplication extends Application {

    private FirebaseAuth.AuthStateListener authStateListener;

    @Override
    public void onCreate() {
        super.onCreate();

        authStateListener = firebaseAuth -> {
            try {
                if (firebaseAuth.getCurrentUser() == null) {
                    FirestoreNotificationManager.stop();
                    return;
                }

                FirestoreNotificationManager.start(this);
                FirestoreNotificationManager.scheduleBackgroundChecks(this);
            } catch (RuntimeException exception) {
                // Bildirim altyapısındaki bir hata uygulamanın açılışını engellememeli.
                Log.e("NakbulApplication", "Bildirim sistemi başlatılamadı", exception);
            }
        };

        try {
            FirebaseAuth.getInstance().addAuthStateListener(authStateListener);
        } catch (RuntimeException exception) {
            Log.e("NakbulApplication", "Firebase başlatılamadı", exception);
        }
    }
}
