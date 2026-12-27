package com.bytburak.nakbul;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

public class CompanyFleetActivity extends AppCompatActivity {
    public static final String EXTRA_VEHICLES = "vehicles";

    private boolean vehicles;
    private String field;
    private DocumentReference account;
    private ListenerRegistration listener;
    private LinearLayout list;
    private TextView empty;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) {
            finish();
            return;
        }
        vehicles = getIntent().getBooleanExtra(EXTRA_VEHICLES, true);
        field = vehicles ? "vehicles" : "drivers";
        account = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("users").document(uid);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));
        root.setBackgroundColor(Color.parseColor("#F4F7FB"));
        setContentView(root);

        Button back = new Button(this);
        back.setText("← Geri");
        back.setOnClickListener(v -> finish());
        root.addView(back);

        TextView title = new TextView(this);
        title.setText(vehicles ? "Araçlarım" : "Şoförlerim");
        title.setTextSize(27);
        title.setTextColor(Color.parseColor("#0F2942"));
        title.setPadding(0, dp(18), 0, dp(12));
        root.addView(title);

        Button add = new Button(this);
        add.setText(vehicles ? "+ Araç Ekle" : "+ Şoför Ekle");
        add.setOnClickListener(v -> showAddDialog());
        root.addView(add);

        ScrollView scroll = new ScrollView(this);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);

        empty = new TextView(this);
        empty.setText(vehicles ? "Henüz araç eklenmedi." : "Henüz şoför eklenmedi.");
        empty.setTextSize(16);
        empty.setPadding(0, dp(20), 0, 0);
        list.addView(empty);
    }

    @Override protected void onStart() {
        super.onStart();
        listener = account.addSnapshotListener((document, error) -> {
            if (error != null || document == null || !document.exists()) {
                showError("Liste yüklenemedi.");
                return;
            }
            if (!"Nakliye Firması".equals(document.getString("role"))) {
                finish();
                return;
            }
            list.removeAllViews();
            Object raw = document.get(field);
            if (!(raw instanceof List<?>) || ((List<?>) raw).isEmpty()) {
                list.addView(empty);
                return;
            }
            for (Object value : (List<?>) raw) {
                if (value instanceof Map<?, ?>) showItem((Map<?, ?>) value);
            }
            if (list.getChildCount() == 0) list.addView(empty);
        });
    }

    private void showItem(Map<?, ?> item) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(10), 0, dp(10));
        TextView text = new TextView(this);
        text.setText(String.valueOf(item.get("name")) + "\n" + String.valueOf(item.get("detail")));
        text.setTextSize(16);
        text.setTextColor(Color.parseColor("#0F2942"));
        row.addView(text, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        Button delete = new Button(this);
        delete.setText("Sil");
        delete.setOnClickListener(v -> confirmDelete(item));
        row.addView(delete);
        list.addView(row);
    }

    private void showAddDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), 0, dp(20), 0);
        EditText name = new EditText(this);
        name.setHint(vehicles ? "Plaka" : "Ad soyad");
        name.setSingleLine(true);
        form.addView(name);
        EditText detail = new EditText(this);
        detail.setHint(vehicles ? "Araç türü" : "Telefon");
        detail.setSingleLine(true);
        if (!vehicles) detail.setInputType(InputType.TYPE_CLASS_PHONE);
        form.addView(detail);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(vehicles ? "Araç ekle" : "Şoför ekle")
                .setView(form)
                .setNegativeButton("Vazgeç", null)
                .setPositiveButton("Kaydet", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String first = name.getText().toString().trim();
                    String second = detail.getText().toString().trim();
                    if (first.isEmpty()) {
                        name.setError("Bu alan zorunlu.");
                        return;
                    }
                    if (second.isEmpty()) {
                        detail.setError("Bu alan zorunlu.");
                        return;
                    }
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", UUID.randomUUID().toString());
                    item.put("name", vehicles ? first.toUpperCase(java.util.Locale.ROOT) : first);
                    item.put("detail", second);
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                    account.update(field, FieldValue.arrayUnion(item))
                            .addOnSuccessListener(unused -> dialog.dismiss())
                            .addOnFailureListener(error -> {
                                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                                showError("Kayıt eklenemedi: " + error.getMessage());
                            });
                }));
        dialog.show();
    }

    private void confirmDelete(Map<?, ?> item) {
        new AlertDialog.Builder(this)
                .setTitle("Kaydı sil")
                .setMessage("Bu kayıt listeden kaldırılsın mı?")
                .setNegativeButton("Vazgeç", null)
                .setPositiveButton("Sil", (dialog, which) -> account
                        .update(field, FieldValue.arrayRemove(item))
                        .addOnFailureListener(error -> showError("Kayıt silinemedi: " + error.getMessage())))
                .show();
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override protected void onStop() {
        super.onStop();
        if (listener != null) {
            listener.remove();
            listener = null;
        }
    }
}
