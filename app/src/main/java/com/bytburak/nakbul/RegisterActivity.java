package com.bytburak.nakbul;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.util.Patterns;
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
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.hbb20.CountryCodePicker;
import android.text.InputFilter;


import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etSurname;
    private EditText etPhone;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etConfirmPassword;

    private CountryCodePicker countryCodePicker;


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
                findViewById(R.id.main),
                (view, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.etName);
        etSurname = findViewById(R.id.etSurname);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        etConfirmPassword = findViewById(
                R.id.etConfirmPassword
        );

        countryCodePicker = findViewById(
                R.id.countryCodePicker
        );

        countryCodePicker.registerCarrierNumberEditText(
                etPhone
        );

        updatePhoneField();

        countryCodePicker.setOnCountryChangeListener(
                () -> {

                    etPhone.setText("");
                    etPhone.setError(null);

                    updatePhoneField();
                }
        );

        rgRole = findViewById(R.id.rgRole);
        cbTerms = findViewById(R.id.cbTerms);

        btnCreateAccount = findViewById(
                R.id.btnCreateAccount
        );

        btnCreateAccount.setOnClickListener(
                view -> registerUser()
        );
    }

    private void updatePhoneField() {

        String countryCode =
                countryCodePicker
                        .getSelectedCountryNameCode();

        String dialCode =
                countryCodePicker
                        .getSelectedCountryCode();

        int maximumLength;

        /*
         * Yaygın ülkelerin ulusal mobil numara
         * uzunlukları belirlenir.
         *
         * Listede bulunmayan ülkelerde E.164
         * standardındaki 15 hane sınırı uygulanır.
         */
        switch (countryCode) {

            case "TR":
                maximumLength = 10;
                break;

            case "US":
            case "CA":
                maximumLength = 10;
                break;

            case "GB":
                maximumLength = 10;
                break;

            case "DE":
                maximumLength = 11;
                break;

            case "FR":
            case "ES":
            case "IT":
            case "NL":
            case "BE":
            case "CH":
                maximumLength = 9;
                break;

            case "AT":
                maximumLength = 11;
                break;

            case "RU":
            case "IN":
            case "JP":
            case "KR":
                maximumLength = 10;
                break;

            case "CN":
                maximumLength = 11;
                break;

            case "AU":
                maximumLength = 9;
                break;

            default:

                int dialCodeLength =
                        dialCode != null
                                ? dialCode.length()
                                : 0;

                maximumLength =
                        15 - dialCodeLength;

                break;
        }

        etPhone.setFilters(
                new InputFilter[]{
                        new InputFilter.LengthFilter(
                                maximumLength
                        )
                }
        );

        etPhone.setHint("Numara");
    }

    private void registerUser() {

        clearErrors();

        String name = etName.getText()
                .toString()
                .trim();

        String surname = etSurname.getText()
                .toString()
                .trim();

        String enteredPhone = etPhone.getText()
                .toString()
                .trim();

        String email = etEmail.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        String password = etPassword.getText()
                .toString();

        String confirmPassword =
                etConfirmPassword.getText()
                        .toString();

        if (name.isEmpty()) {

            etName.setError("Adınızı girin.");
            etName.requestFocus();
            return;
        }

        if (surname.isEmpty()) {

            etSurname.setError("Soyadınızı girin.");
            etSurname.requestFocus();
            return;
        }

        if (enteredPhone.isEmpty()) {

            etPhone.setError(
                    "Telefon numaranızı girin."
            );

            etPhone.requestFocus();
            return;
        }

        if (!countryCodePicker.isValidFullNumber()) {

            etPhone.setError(
                    "Seçilen ülkeye uygun geçerli "
                            + "bir telefon numarası girin."
            );

            etPhone.requestFocus();
            return;
        }

        String normalizedPhone =
                countryCodePicker
                        .getFullNumberWithPlus();

        String phoneCountry =
                countryCodePicker
                        .getSelectedCountryNameCode();

        String phoneDialCode =
                "+"
                        + countryCodePicker
                        .getSelectedCountryCode();

        if (!isAllowedEmail(email)) {

            etEmail.setError(
                    "Geçerli bir Gmail, Hotmail veya "
                            + "Outlook adresi girin."
            );

            etEmail.requestFocus();
            return;
        }

        String passwordError =
                getPasswordError(
                        password,
                        name,
                        surname,
                        normalizedPhone,
                        email
                );

        if (passwordError != null) {

            etPassword.setError(passwordError);
            etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {

            etConfirmPassword.setError(
                    "Şifreler eşleşmiyor."
            );

            etConfirmPassword.requestFocus();
            return;
        }

        int selectedId =
                rgRole.getCheckedRadioButtonId();

        if (selectedId == -1) {

            Toast.makeText(
                    this,
                    "Lütfen hesap türünüzü seçin.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (!cbTerms.isChecked()) {

            Toast.makeText(
                    this,
                    "Kullanım koşullarını kabul etmelisiniz.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        RadioButton selectedRole =
                findViewById(selectedId);

        String role =
                selectedRole.getText().toString();

        createFirebaseAccount(
                name,
                surname,
                normalizedPhone,
                phoneCountry,
                phoneDialCode,
                email,
                password,
                role
        );
    }

    private boolean isAllowedEmail(String email) {

        if (email == null
                || !Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {

            return false;
        }

        int atIndex = email.lastIndexOf("@");

        if (atIndex < 0
                || atIndex == email.length() - 1) {

            return false;
        }

        String domain = email
                .substring(atIndex + 1)
                .toLowerCase(Locale.ROOT);

        return domain.equals("gmail.com")
                || domain.equals("hotmail.com")
                || domain.equals("outlook.com");
    }

    private String getPasswordError(
            String password,
            String name,
            String surname,
            String phone,
            String email
    ) {

        if (password.length() < 8) {

            return "Şifre en az 8 karakter "
                    + "olmalıdır.";
        }

        if (password.contains(" ")) {
            return "Şifre boşluk içeremez.";
        }

        if (!password.matches(
                ".*[A-ZÇĞİÖŞÜ].*"
        )) {

            return "Şifre en az bir büyük harf "
                    + "içermelidir.";
        }

        if (!password.matches(
                ".*[a-zçğıöşü].*"
        )) {

            return "Şifre en az bir küçük harf "
                    + "içermelidir.";
        }

        if (!password.matches(".*[0-9].*")) {

            return "Şifre en az bir rakam "
                    + "içermelidir.";
        }

        if (!password.matches(
                ".*[^A-Za-z0-9ÇĞİÖŞÜçğıöşü].*"
        )) {

            return "Şifre en az bir özel karakter "
                    + "içermelidir.";
        }

        /*
         * aaa, 111 ve !!! gibi tekrar eden
         * karakterleri engeller.
         */
        if (password.matches(
                "(?s).*(.)\\1{2,}.*"
        )) {

            return "Şifre aynı karakteri art arda "
                    + "tekrar edemez.";
        }

        String lowerPassword =
                password.toLowerCase(Locale.ROOT);

        String[] forbiddenSequences = {
                "1234",
                "2345",
                "3456",
                "4567",
                "5678",
                "6789",
                "9876",
                "8765",
                "7654",
                "6543",
                "5432",
                "4321",
                "abcd",
                "qwerty",
                "password",
                "sifre",
                "şifre"
        };

        for (String sequence
                : forbiddenSequences) {

            if (lowerPassword.contains(sequence)) {

                return "Şifre tahmin edilmesi kolay "
                        + "sıralı ifadeler içeremez.";
            }
        }

        int currentYear =
                Calendar.getInstance()
                        .get(Calendar.YEAR);

        for (int year = 1900;
             year <= currentYear;
             year++) {

            if (password.contains(
                    String.valueOf(year)
            )) {

                return "Şifre doğum yılına benzeyen "
                        + "bir tarih içeremez.";
            }
        }

        if (containsPersonalInformation(
                lowerPassword,
                name,
                surname,
                phone,
                email
        )) {

            return "Şifre ad, soyad, telefon veya "
                    + "e-posta bilgilerinizi içeremez.";
        }

        return null;
    }

    private boolean containsPersonalInformation(
            String lowerPassword,
            String name,
            String surname,
            String phone,
            String email
    ) {

        String lowerName =
                name.toLowerCase(Locale.ROOT);

        String lowerSurname =
                surname.toLowerCase(Locale.ROOT);

        if (lowerName.length() >= 3
                && lowerPassword.contains(
                lowerName
        )) {

            return true;
        }

        if (lowerSurname.length() >= 3
                && lowerPassword.contains(
                lowerSurname
        )) {

            return true;
        }

        if (phone != null
                && phone.length() >= 4) {

            String lastFour =
                    phone.substring(
                            phone.length() - 4
                    );

            if (lowerPassword.contains(lastFour)) {
                return true;
            }
        }

        int atIndex = email.indexOf("@");

        if (atIndex > 0) {

            String emailName =
                    email.substring(0, atIndex);

            if (emailName.length() >= 4
                    && lowerPassword.contains(
                    emailName
            )) {

                return true;
            }
        }

        return false;
    }

    private void createFirebaseAccount(
            String name,
            String surname,
            String phone,
            String phoneCountry,
            String phoneDialCode,
            String email,
            String password,
            String role
    ) {

        btnCreateAccount.setEnabled(false);

        btnCreateAccount.setText(
                "Kaydediliyor..."
        );

        mAuth.createUserWithEmailAndPassword(
                        email,
                        password
                )
                .addOnCompleteListener(task -> {

                    if (!task.isSuccessful()) {

                        enableRegisterButton();

                        String message =
                                task.getException() != null
                                        ? task.getException()
                                        .getMessage()
                                        : "Bilinmeyen hata";

                        Toast.makeText(
                                this,
                                "Kayıt başarısız: "
                                        + message,
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    if (mAuth.getCurrentUser() == null) {

                        enableRegisterButton();

                        Toast.makeText(
                                this,
                                "Kullanıcı bilgisi alınamadı.",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    String userId =
                            mAuth.getCurrentUser()
                                    .getUid();

                    Map<String, Object> user =
                            new HashMap<>();

                    user.put("name", name);
                    user.put("surname", surname);
                    user.put("phone", phone);

                    user.put(
                            "phoneCountry",
                            phoneCountry
                    );

                    user.put(
                            "phoneDialCode",
                            phoneDialCode
                    );

                    user.put("email", email);
                    user.put("role", role);
                    user.put("termsAccepted", true);

                    user.put(
                            "createdAt",
                            FieldValue.serverTimestamp()
                    );

                    saveUserProfile(userId, user);
                });
    }

    private void saveUserProfile(
            String userId,
            Map<String, Object> user
    ) {

        db.collection("users")
                .document(userId)
                .set(user)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Kayıt başarılı!",
                            Toast.LENGTH_SHORT
                    ).show();

                    mAuth.signOut();

                    Intent intent = new Intent(
                            RegisterActivity.this,
                            LoginActivity.class
                    );

                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(exception -> {

                    enableRegisterButton();

                    Toast.makeText(
                            this,
                            "Profil kaydedilemedi: "
                                    + exception.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                    mAuth.signOut();
                });
    }

    private void enableRegisterButton() {

        btnCreateAccount.setEnabled(true);

        btnCreateAccount.setText(
                "Kayıt Ol"
        );
    }

    private void clearErrors() {

        etName.setError(null);
        etSurname.setError(null);
        etPhone.setError(null);
        etEmail.setError(null);
        etPassword.setError(null);
        etConfirmPassword.setError(null);
    }
}