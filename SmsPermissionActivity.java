package com.example.inventoryapplication;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

/**
 * Asks the user for permission to send SMS alerts before entering the app.
 *   - "Allow": triggers the Android runtime permission dialog for SEND_SMS.
 *   - "Not now": skips SMS entirely.
 * Either way the user ends up in the inventory screen — the app works with or
 * without the permission (the grid just won't text when stock hits zero).
 */
public class SmsPermissionActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_REQUEST_CODE = 100;

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // If permission was already granted on a previous run, Android remembers it,
        // so there's no reason to show this prompt again — go straight to the grid.
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED) {
            goToInventory();
            return;
        }

        setContentView(R.layout.activity_sms_permission);

        status = findViewById(R.id.permissionStatus);
        MaterialButton allowSmsButton = findViewById(R.id.allowSmsButton);
        TextView skipButton = findViewById(R.id.skipButton);

        allowSmsButton.setOnClickListener(v -> requestSmsPermission());
        skipButton.setOnClickListener(v -> goToInventory());
    }

    /** Requests SEND_SMS, or continues straight away if it was already granted. */
    private void requestSmsPermission() {
        boolean alreadyGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;

        if (alreadyGranted) {
            goToInventory();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS},
                    SMS_PERMISSION_REQUEST_CODE);
        }
    }

    /** Handles the user's choice from the system permission dialog. */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_REQUEST_CODE) {
            boolean granted = grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            // Show a short status message either way, then proceed. The inventory
            // screen re-checks the permission before every send, so denying here
            // never blocks the rest of the app.
            status.setText(granted ? R.string.sms_enabled : R.string.sms_denied);
            goToInventory();
        }
    }

    private void goToInventory() {
        startActivity(new Intent(this, InventoryActivity.class));
        finish();
    }
}
