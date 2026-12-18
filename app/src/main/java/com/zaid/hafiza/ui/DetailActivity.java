package com.zaid.hafiza.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.zaid.hafiza.R;
import com.zaid.hafiza.data.ClipItem;
import com.zaid.hafiza.data.Repo;
import com.zaid.hafiza.databinding.ActivityDetailBinding;
import com.zaid.hafiza.util.ClipType;
import com.zaid.hafiza.util.TimeAgo;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "clipId";

    @Inject Repo repo;
    private ActivityDetailBinding binding;
    private ClipItem item;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.back.setOnClickListener(v -> finish());

        long id = getIntent().getLongExtra(EXTRA_ID, -1);
        Executors.newSingleThreadExecutor().execute(() -> {
            ClipItem loaded = repo.dao().byId(id);
            runOnUiThread(() -> bind(loaded));
        });
    }

    private void bind(ClipItem loaded) {
        if (loaded == null) {
            finish();
            return;
        }
        item = loaded;
        ClipType type = ClipType.fromKey(item.type);
        binding.body.setText(item.text);
        binding.typeValue.setText(type.label);
        binding.sourceValue.setText(item.sourceLabel == null || item.sourceLabel.isEmpty()
                ? getString(R.string.source_unknown) : item.sourceLabel);
        binding.timeValue.setText(TimeAgo.format(item.createdAt, System.currentTimeMillis())
                + " · " + new SimpleDateFormat("d MMM yyyy, HH:mm", Locale.ROOT)
                .format(new Date(item.createdAt)));
        binding.pin.setText(item.pinned ? R.string.action_unpin : R.string.action_pin);
        binding.pin.setVisibility(item.pinned ? View.VISIBLE : View.VISIBLE);

        binding.copy.setOnClickListener(v -> {
            ClipboardManager manager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (manager != null) {
                manager.setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), item.text));
                Toast.makeText(this, R.string.copied_ok, Toast.LENGTH_SHORT).show();
            }
        });
        binding.pin.setOnClickListener(v -> {
            repo.setPinned(item.id, !item.pinned);
            item.pinned = !item.pinned;
            binding.pin.setText(item.pinned ? R.string.action_unpin : R.string.action_pin);
        });
        binding.delete.setOnClickListener(v -> {
            repo.delete(item.id);
            Toast.makeText(this, R.string.deleted_ok, Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
