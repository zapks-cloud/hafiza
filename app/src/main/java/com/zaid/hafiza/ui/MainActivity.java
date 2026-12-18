package com.zaid.hafiza.ui;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.zaid.hafiza.R;
import com.zaid.hafiza.data.Repo;
import com.zaid.hafiza.databinding.ActivityMainBinding;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    @Inject Repo repo;

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean night = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        androidx.core.view.WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(!night);
        controller.setAppearanceLightNavigationBars(!night);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyInsets();

        binding.bottomNav.setOnItemSelectedListener(this::onTabSelected);
        binding.fab.setOnClickListener(v -> repo.saveClipboardNow(this, stored ->
                Toast.makeText(this, stored ? R.string.saved_ok : R.string.saved_duplicate,
                        Toast.LENGTH_SHORT).show()));

        if (savedInstanceState == null) binding.bottomNav.setSelectedItemId(R.id.nav_home);
    }

    private boolean onTabSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Fragment fragment;
        if (id == R.id.nav_pinned) {
            fragment = ClipListFragment.pinned();
        } else if (id == R.id.nav_groups) {
            fragment = new GroupsFragment();
        } else if (id == R.id.nav_backup) {
            fragment = new BackupFragment();
        } else if (id == R.id.nav_settings) {
            fragment = new SettingsFragment();
        } else {
            fragment = ClipListFragment.all();
        }
        boolean listTab = id == R.id.nav_home || id == R.id.nav_pinned;
        binding.fab.setVisibility(listTab ? View.VISIBLE : View.GONE);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
        return true;
    }

    private void applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            view.setPadding(0, bars.top, 0, 0);
            binding.bottomNav.setPadding(0, 0, 0, bars.bottom);
            android.view.ViewGroup.LayoutParams navParams = binding.bottomNav.getLayoutParams();
            navParams.height = (int) getResources().getDimension(R.dimen.nav_height) + bars.bottom;
            binding.bottomNav.setLayoutParams(navParams);
            android.view.ViewGroup.MarginLayoutParams contentParams =
                    (android.view.ViewGroup.MarginLayoutParams)
                            binding.fragmentContainer.getLayoutParams();
            contentParams.bottomMargin = (int) getResources().getDimension(R.dimen.nav_height)
                    + bars.bottom + (int) getResources().getDimension(R.dimen.space_l);
            binding.fragmentContainer.setLayoutParams(contentParams);
            android.view.ViewGroup.MarginLayoutParams fabParams =
                    (android.view.ViewGroup.MarginLayoutParams) binding.fab.getLayoutParams();
            fabParams.bottomMargin = (int) getResources().getDimension(R.dimen.nav_height)
                    + bars.bottom + (int) getResources().getDimension(R.dimen.space_l);
            binding.fab.setLayoutParams(fabParams);
            return insets;
        });
    }
}
