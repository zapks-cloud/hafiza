package com.zaid.hafiza.ui;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.zaid.hafiza.data.Prefs;
import com.zaid.hafiza.data.Repo;
import com.zaid.hafiza.databinding.ActivityPrivacyBinding;
import com.zaid.hafiza.databinding.ItemSourceBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PrivacyActivity extends AppCompatActivity {

    @Inject Prefs prefs;
    @Inject Repo repo;

    private ActivityPrivacyBinding binding;
    private SourceAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPrivacyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.back.setOnClickListener(v -> finish());
        binding.hideSensitive.setChecked(prefs.hideSensitive());
        binding.hideSensitive.setOnCheckedChangeListener((b, checked) -> prefs.setHideSensitive(checked));

        adapter = new SourceAdapter(prefs);
        binding.list.setLayoutManager(new LinearLayoutManager(this));
        binding.list.setAdapter(adapter);
        loadSources();
    }

    private void loadSources() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<com.zaid.hafiza.data.SourceRow> rows = repo.dao().sources();
            runOnUiThread(() -> {
                adapter.submitList(rows);
                boolean empty = rows == null || rows.isEmpty();
                binding.empty.setVisibility(empty ? View.VISIBLE : View.GONE);
                binding.list.setVisibility(empty ? View.INVISIBLE : View.VISIBLE);
            });
        });
    }

    static class SourceAdapter extends androidx.recyclerview.widget.ListAdapter<com.zaid.hafiza.data.SourceRow, SourceAdapter.Holder> {

        private final Prefs prefs;

        SourceAdapter(Prefs prefs) {
            super(new androidx.recyclerview.widget.DiffUtil.ItemCallback<com.zaid.hafiza.data.SourceRow>() {
                @Override public boolean areItemsTheSame(com.zaid.hafiza.data.SourceRow a, com.zaid.hafiza.data.SourceRow b) {
                    return String.valueOf(a.sourcePackage).equals(String.valueOf(b.sourcePackage));
                }
                @Override public boolean areContentsTheSame(com.zaid.hafiza.data.SourceRow a, com.zaid.hafiza.data.SourceRow b) {
                    return areItemsTheSame(a, b);
                }
            });
            this.prefs = prefs;
        }

        @androidx.annotation.NonNull
        @Override
        public Holder onCreateViewHolder(@androidx.annotation.NonNull android.view.ViewGroup parent, int viewType) {
            return new Holder(ItemSourceBinding.inflate(android.view.LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@androidx.annotation.NonNull Holder holder, int position) {
            com.zaid.hafiza.data.SourceRow row = getItem(position);
            String label = row.sourceLabel == null ? row.sourcePackage : row.sourceLabel;
            holder.binding.toggle.setText(label);
            holder.binding.toggle.setOnCheckedChangeListener(null);
            holder.binding.toggle.setChecked(!prefs.isExcluded(row.sourcePackage));
            holder.binding.toggle.setOnCheckedChangeListener((button, checked) ->
                    prefs.setExcluded(row.sourcePackage, !checked));
        }

        static class Holder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            final ItemSourceBinding binding;
            Holder(ItemSourceBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
