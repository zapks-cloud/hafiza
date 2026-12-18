package com.zaid.hafiza.ui;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.zaid.hafiza.R;
import com.zaid.hafiza.backup.BackupHelper;
import com.zaid.hafiza.data.ClipItem;
import com.zaid.hafiza.data.Repo;
import com.zaid.hafiza.databinding.FragmentBackupBinding;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class BackupFragment extends Fragment {

    @Inject Repo repo;
    private FragmentBackupBinding binding;
    private boolean exportAsText;
    private ActivityResultLauncher<String> createJson;
    private ActivityResultLauncher<String> createText;
    private ActivityResultLauncher<String[]> openJson;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        createJson = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("application/json"), this::onExportTarget);
        createText = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("text/plain"), this::onExportTarget);
        openJson = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(), this::onImportTarget);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBackupBinding.inflate(inflater, container, false);
        binding.exportJson.setOnClickListener(v -> {
            exportAsText = false;
            createJson.launch("hafiza-archive.json");
        });
        binding.exportText.setOnClickListener(v -> {
            exportAsText = true;
            createText.launch("hafiza-archive.txt");
        });
        binding.importJson.setOnClickListener(v -> openJson.launch(new String[]{"application/json", "*/*"}));
        refreshCount();
        return binding.getRoot();
    }

    private void refreshCount() {
        Executors.newSingleThreadExecutor().execute(() -> {
            int count = repo.dao().countNow();
            if (getActivity() != null) getActivity().runOnUiThread(() -> {
                if (binding != null) binding.counts.setText(
                        String.format(Locale.ROOT, getString(R.string.backup_counts), count));
            });
        });
    }

    private void onExportTarget(@Nullable Uri uri) {
        if (uri == null || binding == null) return;
        boolean text = exportAsText;
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                List<ClipItem> items = repo.allNow();
                if (text) BackupHelper.writeText(requireContext(), uri, items);
                else BackupHelper.writeJson(requireContext(), uri, items);
                runOnUi(R.string.backup_done);
            } catch (Exception e) {
                runOnUi(R.string.backup_failed);
            }
        });
    }

    private void onImportTarget(@Nullable Uri uri) {
        if (uri == null || binding == null) return;
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                int imported = BackupHelper.readJson(requireContext(), uri, repo);
                if (getActivity() != null) getActivity().runOnUiThread(() -> {
                    if (binding == null) return;
                    binding.status.setText(String.format(Locale.ROOT,
                            getString(R.string.backup_imported), imported));
                    refreshCount();
                });
            } catch (Exception e) {
                runOnUi(R.string.backup_failed);
            }
        });
    }

    private void runOnUi(int message) {
        if (getActivity() == null) return;
        getActivity().runOnUiThread(() -> {
            if (binding != null) binding.status.setText(message);
            refreshCount();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
