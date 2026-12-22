package com.bytburak.nakbul;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {
    private ProfileDeletionViewModel deletion;
    private FirebaseUser user;
    private View backButton;
    private View deleteButton;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            openLogin();
            return;
        }

        setContentView(R.layout.activity_profile);
        if (getIntent().getBooleanExtra("driver_navigation", false)) {
            findViewById(R.id.bottomNavigation).setVisibility(View.VISIBLE);
            DriverNavigation.setup(this, R.id.nav_profile);
        } else if (getIntent().getBooleanExtra("owner_navigation", false)) {
            findViewById(R.id.ownerBottomNav).setVisibility(View.VISIBLE);
            OwnerNavigation.setup(this, R.id.owner_nav_profile);
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.profileRoot), (view, insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        backButton = findViewById(R.id.profileBack);
        deleteButton = findViewById(R.id.profileDelete);
        status = findViewById(R.id.profileStatus);
        deletion = new ViewModelProvider(this).get(ProfileDeletionViewModel.class);
        OnBackPressedCallback blockBack = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                // Keep the account screen open until the current request finishes.
            }
        };
        getOnBackPressedDispatcher().addCallback(this, blockBack);
        backButton.setOnClickListener(view -> finish());
        deleteButton.setOnClickListener(view -> confirmDeletion());

        deletion.state.observe(this, state -> {
            boolean busy = state == ProfileDeletionViewModel.State.RUNNING;
            blockBack.setEnabled(busy);
            backButton.setEnabled(!busy);
            deleteButton.setEnabled(!busy && user.getEmail() != null);
            switch (state) {
                case RUNNING:
                    showStatus(R.string.profile_deleting);
                    break;
                case REAUTH_FAILED:
                    showStatus(R.string.profile_reauth_error);
                    break;
                case DELETE_FAILED:
                    showStatus(R.string.profile_delete_error);
                    break;
                case DONE:
                    Toast.makeText(this, R.string.profile_deleted, Toast.LENGTH_LONG).show();
                    openLogin();
                    break;
                default:
                    break;
            }
        });
        loadProfile();
    }

    private void loadProfile() {
        showValue(R.id.profileEmail, user.getEmail());
        FirebaseFirestore.getInstance().collection("users").document(user.getUid()).get()
                .addOnSuccessListener(this, document -> {
                    if (!document.exists()) {
                        showLoadStatus(R.string.profile_missing);
                        return;
                    }
                    String name = document.getString("name");
                    String surname = document.getString("surname");
                    showValue(R.id.profileName,
                            ((name == null ? "" : name) + " " + (surname == null ? "" : surname)).trim());
                    showValue(R.id.profilePhone, document.getString("phone"));
                    showValue(R.id.profileRole, document.getString("role"));
                })
                .addOnFailureListener(this, error -> showLoadStatus(R.string.profile_load_error));
    }

    private void confirmDeletion() {
        EditText password = new EditText(this);
        password.setHint(R.string.profile_password);
        password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        LinearLayout container = new LinearLayout(this);
        int margin = Math.round(24 * getResources().getDisplayMetrics().density);
        container.setPadding(margin, 0, margin, 0);
        container.addView(password, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.profile_delete)
                .setMessage(R.string.profile_delete_warning)
                .setView(container)
                .setNegativeButton(R.string.profile_cancel, null)
                .setPositiveButton(R.string.profile_delete, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    if (password.length() == 0) {
                        password.setError(getString(R.string.profile_password_required));
                        return;
                    }
                    deletion.delete(user, password.getText().toString());
                    password.setText("");
                    dialog.dismiss();
                }));
        dialog.show();
    }

    private void showValue(int id, String value) {
        TextView field = findViewById(id);
        field.setText(value == null || value.trim().isEmpty()
                ? getString(R.string.profile_empty) : value);
    }

    private void showLoadStatus(int message) {
        if (deletion.state.getValue() == ProfileDeletionViewModel.State.IDLE) {
            showStatus(message);
        }
    }

    private void showStatus(int message) {
        status.setText(message);
        status.setVisibility(View.VISIBLE);
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
