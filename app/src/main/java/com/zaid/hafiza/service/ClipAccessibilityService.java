package com.zaid.hafiza.service;

import android.accessibilityservice.AccessibilityService;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.view.accessibility.AccessibilityEvent;

import com.zaid.hafiza.data.Repo;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Watches for copy events and stores what was copied. It reads the clipboard only,
 * never the screen contents, and never sends anything off the device.
 */
@AndroidEntryPoint
public class ClipAccessibilityService extends AccessibilityService {

    private static final long MIN_GAP_MS = 350L;

    @Inject Repo repo;

    private long lastHandled;
    private String lastText;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;
        int type = event.getEventType();
        if (type != AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED
                && type != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
                && type != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastHandled < MIN_GAP_MS) return;
        lastHandled = now;

        String text = readClipboard();
        if (text == null || text.isEmpty() || text.equals(lastText)) return;
        lastText = text;

        String pkg = event.getPackageName() == null ? null : event.getPackageName().toString();
        repo.save(text, pkg, labelFor(pkg), null);
    }

    private String readClipboard() {
        ClipboardManager manager = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (manager == null || !manager.hasPrimaryClip() || manager.getPrimaryClip() == null) return null;
        ClipData clip = manager.getPrimaryClip();
        if (clip.getItemCount() == 0) return null;
        ClipData.Item item = clip.getItemAt(0);
        return item == null || item.getText() == null ? null : item.getText().toString();
    }

    private String labelFor(String pkg) {
        if (pkg == null) return null;
        try {
            PackageManager manager = getPackageManager();
            ApplicationInfo info = manager.getApplicationInfo(pkg, 0);
            return manager.getApplicationLabel(info).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return pkg;
        }
    }

    @Override
    public void onInterrupt() { }
}
