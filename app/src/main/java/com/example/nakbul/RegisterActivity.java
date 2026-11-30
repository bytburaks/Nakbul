
package com.example.nakbul;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etSurname, etPhone;
    private EditText etEmail, etPassword, etConfirmPassword;

    private RadioGroup rgRole;
    private CheckBox cbTerms;
    private Button btnCreateAccount;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_register);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // Firebase bağlantısı
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // XML bileşenleri
        etName = findViewById(R.id.etName);
        etSurname = findViewById(R.id.etSurname);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        rgRole = findViewById(R.id.rgRole);
        cbTerms = findViewById(R.id.cbTerms);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);

        // Kayıt butonu
        btnCreateAccount.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {

        String name = etName.getText().toString().trim();
        String surname = etSurname.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        // Boş alan kontrolü
        if (name.isEmpty() || surname.isEmpty() ||
                phone.isEmpty() || email.isEmpty() ||
                password.isEmpty() || confirmPassword.isEmpty()) {

            Toast.makeText(this,
                    "Lütfen bütün alanları doldurun.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Şifre kontrolü
        if (password.length() < 6) {
            etPassword.setError("Şifre en az 6 karakter olmalıdır.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Şifreler eşleşmiyor.");
            return;
        }

        // Hesap türü kontrolü
        int selectedId = rgRole.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(this,
                    "Lütfen hesap türünüzü seçin.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedRole = findViewById(selectedId);
        String role = selectedRole.getText().toString();

        // Kullanım koşulları
        if (!cbTerms.isChecked()) {
            Toast.makeText(this,
                    "Kullanım koşullarını kabul etmelisiniz.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnCreateAccount.setEnabled(false);

        // Firebase Authentication kayıt işlemi
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        String userId = mAuth.getCurrentUser().getUid();

                        // Firestore kullanıcı bilgileri
                        Map<String, Object> user = new HashMap<>();

                        user.put("name", name);
                        user.put("surname", surname);
                        user.put("phone", phone);
                        user.put("email", email);
                        user.put("role", role);
                        user.put("termsAccepted", true);
                        user.put("createdAt", FieldValue.serverTimestamp());

                        // Kullanıcıyı Firestore'a kaydet
                        db.collection("users")
                                .document(userId)
                                .set(user)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(this,
                                            "Kayıt başarılı!",
                                            Toast.LENGTH_SHORT).show();

                                    mAuth.signOut();

                                    Intent intent = new Intent(
                                            RegisterActivity.this,
                                            LoginActivity.class
                                    );

                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> {

                                    btnCreateAccount.setEnabled(true);

                                    Toast.makeText(this,
                                            "Profil kaydedilemedi: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG).show();

                                    mAuth.signOut();
                                });

                    } else {

                        btnCreateAccount.setEnabled(true);

                        Toast.makeText(this,
                                "Kayıt başarısız: "
                                        + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
