package com.zaid.hafiza.service;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.service.quicksettings.TileService;
import android.widget.Toast;

import com.zaid.hafiza.R;
import com.zaid.hafiza.data.Repo;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

/** Quick Settings tile: one tap stores whatever is on the clipboard right now. */
@AndroidEntryPoint
public class ClipTileService extends TileService {

    @Inject Repo repo;

    @Override
    public void onClick() {
        super.onClick();
        ClipboardManager manager = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        String text = null;
        if (manager != null && manager.hasPrimaryClip() && manager.getPrimaryClip() != null
                && manager.getPrimaryClip().getItemCount() > 0) {
            ClipData.Item item = manager.getPrimaryClip().getItemAt(0);
            if (item != null && item.getText() != null) text = item.getText().toString();
        }
        repo.save(text, null, null, stored -> Toast.makeText(this,
                stored ? R.string.saved_ok : R.string.saved_duplicate, Toast.LENGTH_SHORT).show());
    }
}
