package com.zaid.hafiza.ui;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;

import com.zaid.hafiza.R;
import com.zaid.hafiza.databinding.ActivityPermissionsBinding;
import com.zaid.hafiza.service.ClipAccessibilityService;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PermissionsActivity extends AppCompatActivity {

    private ActivityPermissionsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPermissionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.openSettings.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        binding.later.setOnClickListener(v -> openMain());
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean enabled = isServiceEnabled();
        binding.state.setText(enabled ? R.string.perm_state_on : R.string.perm_state_off);
        if (enabled) openMain();
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private boolean isServiceEnabled() {
        String expected = getPackageName() + "/" + ClipAccessibilityService.class.getName();
        String enabled = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (enabled == null) return false;
        TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
        splitter.setString(enabled);
        while (splitter.hasNext()) {
            if (expected.equalsIgnoreCase(splitter.next())) return true;
        }
        return false;
    }
}
