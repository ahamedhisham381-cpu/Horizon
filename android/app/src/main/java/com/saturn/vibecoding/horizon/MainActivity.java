package com.saturn.vibecoding.horizon;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final String PREFS = "horizon";
    private static final String GAME_URI = "game_uri";
    private static final String EMULATOR_PACKAGE = "emulator_package";

    private SharedPreferences preferences;
    private TextView gameStatus;
    private TextView emulatorStatus;

    private final ActivityResultLauncher<Intent> gamePicker =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() != RESULT_OK || result.getData() == null
                        || result.getData().getData() == null) {
                    return;
                }

                Uri uri = result.getData().getData();
                int sourceFlags = result.getData().getFlags();
                int takeFlags = 0;
                if ((sourceFlags & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0) {
                    takeFlags |= Intent.FLAG_GRANT_READ_URI_PERMISSION;
                }
                if ((sourceFlags & Intent.FLAG_GRANT_WRITE_URI_PERMISSION) != 0) {
                    takeFlags |= Intent.FLAG_GRANT_WRITE_URI_PERMISSION;
                }
                try {
                    if (takeFlags != 0) {
                        getContentResolver().takePersistableUriPermission(uri, takeFlags);
                    }
                } catch (SecurityException ignored) {
                    // The selected provider may not support persisted permissions.
                }
                preferences.edit().putString(GAME_URI, uri.toString()).apply();
                gameStatus.setText(uri.getLastPathSegment() != null
                        ? uri.getLastPathSegment()
                        : getString(R.string.game_ready));
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        gameStatus = findViewById(R.id.gameStatus);
        emulatorStatus = findViewById(R.id.emulatorStatus);

        restoreSelections();
        findViewById(R.id.gameFileButton).setOnClickListener(v -> pickGameFile());
        findViewById(R.id.emulatorButton).setOnClickListener(v -> pickEmulator());
        findViewById(R.id.configureButton).setOnClickListener(v -> pickGameFile());
        findViewById(R.id.launchButton).setOnClickListener(v -> launch());
    }

    private void restoreSelections() {
        String gameUri = preferences.getString(GAME_URI, null);
        if (gameUri != null) {
            Uri uri = Uri.parse(gameUri);
            gameStatus.setText(uri.getLastPathSegment() != null
                    ? uri.getLastPathSegment()
                    : getString(R.string.game_ready));
        }

        String emulatorPackage = preferences.getString(EMULATOR_PACKAGE, null);
        if (emulatorPackage != null) {
            emulatorStatus.setText(applicationLabel(emulatorPackage));
        }
    }

    private void pickGameFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI,
                preferences.getString(GAME_URI, null));
        gamePicker.launch(intent);
    }

    private void pickEmulator() {
        PackageManager packageManager = getPackageManager();
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolved = packageManager.queryIntentActivities(launcherIntent, 0);
        List<ResolveInfo> candidates = new ArrayList<>();

        for (ResolveInfo info : resolved) {
            String packageName = info.activityInfo.packageName.toLowerCase(Locale.US);
            CharSequence label = info.loadLabel(packageManager);
            String labelText = label != null ? label.toString().toLowerCase(Locale.US) : "";
            if (packageName.contains("emulator") || packageName.contains("xenia")
                    || packageName.contains("xemu") || packageName.contains("dolphin")
                    || packageName.contains("retroarch") || packageName.contains("pcsx")
                    || labelText.contains("emulator") || labelText.contains("xenia")
                    || labelText.contains("xemu")) {
                candidates.add(info);
            }
        }

        if (candidates.isEmpty()) {
            Toast.makeText(this, "No compatible emulator app was found", Toast.LENGTH_LONG).show();
            return;
        }

        Collections.sort(candidates, Comparator.comparing(info ->
                info.loadLabel(packageManager).toString()));
        CharSequence[] labels = new CharSequence[candidates.size()];
        for (int i = 0; i < candidates.size(); i++) {
            labels[i] = candidates.get(i).loadLabel(packageManager);
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.select_emulator)
                .setItems(labels, (dialog, which) -> {
                    ResolveInfo selected = candidates.get(which);
                    String packageName = selected.activityInfo.packageName;
                    preferences.edit().putString(EMULATOR_PACKAGE, packageName).apply();
                    emulatorStatus.setText(applicationLabel(packageName));
                })
                .show();
    }

    private void launch() {
        String gameUri = preferences.getString(GAME_URI, null);
        String emulatorPackage = preferences.getString(EMULATOR_PACKAGE, null);

        if (gameUri == null) {
            Toast.makeText(this, "Select a game file first", Toast.LENGTH_SHORT).show();
            return;
        }
        if (emulatorPackage == null) {
            Toast.makeText(this, "Select an emulator first", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent launchIntent = new Intent(Intent.ACTION_MAIN);
        launchIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        launchIntent.setPackage(emulatorPackage);
        launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        launchIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            startActivity(launchIntent);
            Toast.makeText(this, "Emulator opened. Load the selected game file inside the emulator.",
                    Toast.LENGTH_LONG).show();
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, "The selected emulator could not be launched",
                    Toast.LENGTH_LONG).show();
        }
    }

    private String applicationLabel(String packageName) {
        try {
            ApplicationInfo info = getPackageManager().getApplicationInfo(packageName, 0);
            CharSequence label = getPackageManager().getApplicationLabel(info);
            return label != null ? label.toString() : packageName;
        } catch (PackageManager.NameNotFoundException exception) {
            return packageName;
        }
    }
}
