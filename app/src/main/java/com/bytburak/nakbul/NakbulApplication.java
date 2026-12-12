package com.bytburak.nakbul;

import android.app.Application;

import com.google.firebase.auth.FirebaseAuth;

public class NakbulApplication extends Application {

    private FirebaseAuth.AuthStateListener authStateListener;

    @Override
    public void onCreate() {
        super.onCreate();

        authStateListener = firebaseAuth -> {
            if (firebaseAuth.getCurrentUser() == null) {
                FirestoreNotificationManager.stop();
                return;
            }

            FirestoreNotificationManager.start(this);
            FirestoreNotificationManager.scheduleBackgroundChecks(this);
        };

        FirebaseAuth.getInstance().addAuthStateListener(authStateListener);
    }
}
