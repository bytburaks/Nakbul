package com.bytburak.nakbul;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class NotificationCheckWorker extends Worker {

    public NotificationCheckWorker(
            @NonNull Context context,
            @NonNull WorkerParameters params
    ) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return Result.success();
        }

        try {
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            QuerySnapshot snapshot = Tasks.await(
                    FirebaseFirestore.getInstance()
                            .collection("notifications")
                            .whereEqualTo("recipientId", userId)
                            .get()
            );
            for (DocumentSnapshot document : snapshot.getDocuments()) {
                FirestoreNotificationManager.deliver(getApplicationContext(), document);
            }
            return Result.success();
        } catch (Exception exception) {
            return Result.retry();
        }
    }
}
