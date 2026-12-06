
package com.bytburak.nakbul;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText etLoginEmail, etLoginPassword;
    private Button btnLogin, btnGoRegister;
    private TextView tvForgotPassword;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        btnLogin.setOnClickListener(v -> loginUser());

        btnGoRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this,
                    RegisterActivity.class));
        });

        tvForgotPassword.setOnClickListener(v -> resetPassword());
    }

    private void loginUser() {

        String email = etLoginEmail.getText().toString().trim();
        String password = etLoginPassword.getText().toString();

        if (TextUtils.isEmpty(email)) {
            etLoginEmail.setError("E-posta adresinizi giriniz");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etLoginPassword.setError("Şifrenizi giriniz");
            return;
        }

        btnLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        String userId = mAuth.getCurrentUser().getUid();

                        db.collection("users")
                                .document(userId)
                                .get()
                                .addOnSuccessListener(document -> {

                                    if (document.exists()) {

                                        String role = document.getString("role");
                                        String name = document.getString("name");

                                        if (role == null || role.trim().isEmpty()) {
                                            Toast.makeText(this,
                                                    "Kullanıcı rolü bulunamadı.",
                                                    Toast.LENGTH_LONG).show();
                                            mAuth.signOut();
                                            btnLogin.setEnabled(true);
                                            return;
                                        }

                                        Intent intent;

                                        switch (role.trim()) {

                                            case "Şoför":
                                                intent = new Intent(
                                                        LoginActivity.this,
                                                        DriverDashboardActivity.class);
                                                break;
                                            case "Nakliye Firması":
                                                intent = new Intent(
                                                        LoginActivity.this,
                                                        CompanyDashboardActivity.class);
                                                break;
                                            case "Yük Sahibi":
                                                intent = new Intent(
                                                        LoginActivity.this,
                                                        OwnerDashboardActivity.class);
                                                break;



                                            default:
                                                Toast.makeText(this,
                                                        "Geçersiz hesap türü: " + role,
                                                        Toast.LENGTH_LONG).show();
                                                mAuth.signOut();
                                                btnLogin.setEnabled(true);
                                                return;
                                        }

                                        intent.putExtra("userRole", role);
                                        intent.putExtra("userName",
                                                name != null ? name : "");

                                        intent.setFlags(
                                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

                                        Toast.makeText(this,
                                                "Hoş geldin " + name,
                                                Toast.LENGTH_SHORT).show();

                                        startActivity(intent);
                                        finish();

                                    } else {
                                        Intent intent = new Intent(this, ProfileActivity.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                                                Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);
                                        finish();
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this,
                                            "Kullanıcı bilgileri alınamadı: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                    mAuth.signOut();
                                    btnLogin.setEnabled(true);
                                });

                    } else {
                        Toast.makeText(this,
                                "Giriş başarısız: "
                                        + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();

                        btnLogin.setEnabled(true);
                    }
                });
    }

    private void resetPassword() {

        String email = etLoginEmail.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etLoginEmail.setError(
                    "Önce e-posta adresinizi giriniz");
            return;
        }

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {
                        Toast.makeText(this,
                                "Şifre sıfırlama bağlantısı e-posta adresinize gönderildi.",
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this,
                                "İşlem başarısız: "
                                        + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
