package com.example.deviceadmin;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final int REQUEST_CODE_ENABLE_ADMIN = 1;

    private DevicePolicyManager devicePolicyManager;
    private ComponentName adminComponentName;
    private TextView tvAdminStatus;
    private Button btnActivateAdmin;
    private Button btnDeactivateAdmin;
    private Button btnLockDevice;
    private Button btnWipeData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Device Policy Manager and Admin Component
        devicePolicyManager = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        adminComponentName = new ComponentName(this, MyDeviceAdminReceiver.class);

        // Initialize views
        tvAdminStatus = findViewById(R.id.tvAdminStatus);
        btnActivateAdmin = findViewById(R.id.btnActivateAdmin);
        btnDeactivateAdmin = findViewById(R.id.btnDeactivateAdmin);
        btnLockDevice = findViewById(R.id.btnLockDevice);
        btnWipeData = findViewById(R.id.btnWipeData);

        // Set click listeners
        btnActivateAdmin.setOnClickListener(v -> activateDeviceAdmin());
        btnDeactivateAdmin.setOnClickListener(v -> deactivateDeviceAdmin());
        btnLockDevice.setOnClickListener(v -> lockDevice());
        btnWipeData.setOnClickListener(v -> wipeDevice());

        // Update UI based on admin status
        updateAdminStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateAdminStatus();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_ENABLE_ADMIN) {
            if (resultCode == RESULT_OK) {
                Toast.makeText(this, "Device admin activated", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Device admin activation cancelled", Toast.LENGTH_SHORT).show();
            }
            updateAdminStatus();
        }
    }

    private void activateDeviceAdmin() {
        if (isAdminActive()) {
            Toast.makeText(this, "Device admin is already active", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
        intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponentName);
        intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Additional text explaining why we need this permission");
        startActivityForResult(intent, REQUEST_CODE_ENABLE_ADMIN);
    }

    private void deactivateDeviceAdmin() {
        if (!isAdminActive()) {
            Toast.makeText(this, "Device admin is not active", Toast.LENGTH_SHORT).show();
            return;
        }

        devicePolicyManager.removeActiveAdmin(adminComponentName);
        Toast.makeText(this, "Device admin deactivated", Toast.LENGTH_SHORT).show();
        updateAdminStatus();
    }

    private void lockDevice() {
        if (!isAdminActive()) {
            Toast.makeText(this, "Device admin is not active", Toast.LENGTH_SHORT).show();
            return;
        }

        devicePolicyManager.lockNow();
        Toast.makeText(this, "Device locked", Toast.LENGTH_SHORT).show();
    }

    private void wipeDevice() {
        if (!isAdminActive()) {
            Toast.makeText(this, "Device admin is not active", Toast.LENGTH_SHORT).show();
            return;
        }

        // WARNING: This will wipe all data from the device
        devicePolicyManager.wipeData(0);
    }

    private boolean isAdminActive() {
        return devicePolicyManager.isAdminActive(adminComponentName);
    }

    private void updateAdminStatus() {
        boolean isActive = isAdminActive();
        if (isActive) {
            tvAdminStatus.setText(R.string.admin_active);
            tvAdminStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            tvAdminStatus.setText(R.string.admin_inactive);
            tvAdminStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }
    }
}
