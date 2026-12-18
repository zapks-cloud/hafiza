package com.zaid.hafiza.ui;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.zaid.hafiza.R;
import com.zaid.hafiza.databinding.ActivitySearchBinding;

import dagger.hilt.android.AndroidEntryPoint;

/** Full-screen search over the whole archive. The list itself is the shared ClipListFragment. */
@AndroidEntryPoint
public class SearchActivity extends AppCompatActivity {

    private ActivitySearchBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.back.setOnClickListener(v -> finish());
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, ClipListFragment.search())
                    .commit();
        }
    }
}
