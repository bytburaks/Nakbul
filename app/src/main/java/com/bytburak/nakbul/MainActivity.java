package com.bytburak.nakbul;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import android.util.Log;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.appupdate.AppUpdateOptions;
import com.google.android.play.core.install.InstallStateUpdatedListener;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.InstallStatus;
import com.google.android.play.core.install.model.UpdateAvailability;

public class MainActivity extends AppCompatActivity {

    private AppUpdateManager appUpdateManager;
    private ActivityResultLauncher<IntentSenderRequest> updateLauncher;
    private boolean updateDialogVisible;

    private final InstallStateUpdatedListener updateListener = state -> {
        if (state.installStatus() == InstallStatus.DOWNLOADED) {
            showCompleteUpdateDialog();
        } else if (state.installStatus() == InstallStatus.FAILED) {
            Toast.makeText(
                    this,
                    "Güncelleme indirilemedi. Play Store'dan tekrar deneyin.",
                    Toast.LENGTH_LONG
            ).show();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        updateLauncher = registerForActivityResult(
                new ActivityResultContracts.StartIntentSenderForResult(),
                result -> {
                    if (result.getResultCode() != RESULT_OK) {
                        Toast.makeText(
                                this,
                                "Güncelleme daha sonra yapılabilir.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        try {
            appUpdateManager = AppUpdateManagerFactory.create(this);
            appUpdateManager.registerListener(updateListener);
            checkForAppUpdate();
        } catch (RuntimeException exception) {
            // Play dışından kurulan test paketlerinde güncelleme servisi hata verebilir.
            appUpdateManager = null;
            Log.e("NakbulUpdate", "Uygulama güncelleme servisi başlatılamadı", exception);
        }

        Button btnLogin = findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        Button btnRegister = findViewById(R.id.btnRegister);
        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void checkForAppUpdate() {
        appUpdateManager.getAppUpdateInfo()
                .addOnSuccessListener(appUpdateInfo -> {
                    if (appUpdateInfo.installStatus()
                            == InstallStatus.DOWNLOADED) {
                        showCompleteUpdateDialog();
                        return;
                    }

                    if (appUpdateInfo.updateAvailability()
                            == UpdateAvailability.UPDATE_AVAILABLE
                            && appUpdateInfo.isUpdateTypeAllowed(
                            AppUpdateType.FLEXIBLE
                    )) {
                        startFlexibleUpdate(appUpdateInfo);
                    }
                });
    }

    private void startFlexibleUpdate(AppUpdateInfo appUpdateInfo) {
        try {
            appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    updateLauncher,
                    AppUpdateOptions.newBuilder(
                            AppUpdateType.FLEXIBLE
                    ).build()
            );
        } catch (Exception exception) {
            Toast.makeText(
                    this,
                    "Güncelleme başlatılamadı.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void showCompleteUpdateDialog() {
        if (isFinishing() || isDestroyed() || updateDialogVisible) {
            return;
        }

        updateDialogVisible = true;

        new AlertDialog.Builder(this)
                .setTitle("Yeni sürüm hazır")
                .setMessage(
                        "Güncelleme indirildi. Yeni sürümü kullanmak "
                                + "için uygulamayı yeniden başlatın."
                )
                .setCancelable(false)
                .setNegativeButton("Daha sonra", (dialog, which) ->
                        updateDialogVisible = false
                )
                .setPositiveButton("Şimdi yükle", (dialog, which) -> {
                    updateDialogVisible = false;
                    appUpdateManager.completeUpdate();
                })
                .setOnDismissListener(dialog ->
                        updateDialogVisible = false
                )
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (appUpdateManager != null) {
            appUpdateManager.getAppUpdateInfo()
                    .addOnSuccessListener(appUpdateInfo -> {
                        if (appUpdateInfo.installStatus()
                                == InstallStatus.DOWNLOADED) {
                            showCompleteUpdateDialog();
                        }
                    });
        }
    }

    @Override
    protected void onDestroy() {
        if (appUpdateManager != null) {
            appUpdateManager.unregisterListener(updateListener);
        }
        super.onDestroy();
    }
}
