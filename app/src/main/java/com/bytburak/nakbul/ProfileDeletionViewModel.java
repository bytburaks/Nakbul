package com.bytburak.nakbul;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.Source;
import com.google.firebase.firestore.WriteBatch;

public class ProfileDeletionViewModel extends ViewModel {
    enum State { IDLE, RUNNING, REAUTH_FAILED, DELETE_FAILED, DONE }

    private static final int PAGE_SIZE = 200;
    final MutableLiveData<State> state = new MutableLiveData<>(State.IDLE);
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    void delete(FirebaseUser user, String password) {
        if (state.getValue() == State.RUNNING || user.getEmail() == null) {
            return;
        }

        state.setValue(State.RUNNING);
        user.reauthenticate(EmailAuthProvider.getCredential(user.getEmail(), password))
                .addOnSuccessListener(ignored -> removeAccount(user))
                .addOnFailureListener(error -> state.setValue(State.REAUTH_FAILED));
    }

    private void removeAccount(FirebaseUser user) {
        String uid = user.getUid();
        Query loads = db.collection("loads");
        Query offers = db.collection("offers");

        clearAcceptedOffers(uid, null)
                .onSuccessTask(ignored -> deletePages(offers.whereEqualTo("bidderId", uid)))
                .onSuccessTask(ignored -> deletePages(offers.whereEqualTo("ownerId", uid)))
                .onSuccessTask(ignored -> deletePages(loads.whereEqualTo("ownerId", uid)))
                .onSuccessTask(ignored -> db.collection("users").document(uid).delete())
                .onSuccessTask(ignored -> user.delete())
                .addOnSuccessListener(ignored -> state.setValue(State.DONE))
                .addOnFailureListener(error -> state.setValue(State.DELETE_FAILED));
    }

    private Task<Void> clearAcceptedOffers(String uid, DocumentSnapshot after) {
        Query query = db.collection("loads").whereEqualTo("acceptedBidderId", uid).limit(PAGE_SIZE);
        if (after != null) {
            query = query.startAfter(after);
        }

        return query.get(Source.SERVER).onSuccessTask(page -> {
            if (page.isEmpty()) {
                return Tasks.forResult(null);
            }

            return db.runTransaction(transaction -> {
                List<DocumentSnapshot> assignedLoads = new ArrayList<>();
                for (DocumentSnapshot candidate : page.getDocuments()) {
                    DocumentSnapshot current = transaction.get(candidate.getReference());
                    if (uid.equals(current.getString("acceptedBidderId"))
                            && !uid.equals(current.getString("ownerId"))) {
                        assignedLoads.add(current);
                    }
                }
                for (DocumentSnapshot load : assignedLoads) {
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("acceptedOfferId", FieldValue.delete());
                    updates.put("acceptedBidderId", FieldValue.delete());
                    updates.put("updatedAt", FieldValue.serverTimestamp());
                    String status = load.getString("status");
                    if (!"Tamamlandı".equals(status)
                            && !"İptal Edildi".equals(status)
                            && !"Silindi".equals(status)) {
                        updates.put("status", "Aktif");
                    }
                    transaction.update(load.getReference(), updates);
                }
                return null;
            }).onSuccessTask(ignored -> clearAcceptedOffers(uid,
                    page.getDocuments().get(page.size() - 1)));
        });
    }

    private Task<Void> deletePages(Query query) {
        return query.limit(PAGE_SIZE).get(Source.SERVER).onSuccessTask(page -> {
            if (page.isEmpty()) {
                return Tasks.forResult(null);
            }

            WriteBatch batch = db.batch();
            for (DocumentSnapshot document : page.getDocuments()) {
                batch.delete(document.getReference());
            }
            return batch.commit().onSuccessTask(ignored -> deletePages(query));
        });
    }
}
