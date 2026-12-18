package com.zaid.hafiza.data;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.zaid.hafiza.util.ClipType;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import java.util.Locale;

/** Single entry point for reading and writing the archive. */
@Singleton
public class Repo {

    private final ClipDao dao;
    private final Prefs prefs;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    @Inject
    public Repo(ClipDao dao, Prefs prefs) {
        this.dao = dao;
        this.prefs = prefs;
    }

    public LiveData<List<ClipItem>> all() { return dao.observeAll(); }
    public LiveData<List<ClipItem>> byType(String type) { return dao.observeByType(type); }
    public LiveData<Integer> count() { return dao.count(); }
    public LiveData<ClipItem> latest() { return dao.latest(); }
    public List<ClipItem> allNow() { return dao.allNow(); }
    public ClipDao dao() { return dao; }

    /** Reads the system clipboard right now and stores it. Runs off the main thread. */
    public void saveClipboardNow(@NonNull Context context, @Nullable Consumer<Boolean> done) {
        String text = null;
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null
                && cm.getPrimaryClip().getItemCount() > 0) {
            ClipData.Item item = cm.getPrimaryClip().getItemAt(0);
            if (item != null && item.getText() != null) text = item.getText().toString();
        }
        save(text, null, null, done);
    }

    /** Applies the archive rules and stores the text when it is worth storing. */
    public void save(@Nullable String rawText, @Nullable String sourcePackage,
                     @Nullable String sourceLabel, @Nullable Consumer<Boolean> done) {
        final String text = rawText == null ? "" : rawText.trim();
        io.execute(() -> {
            boolean stored = false;
            if (!text.isEmpty()
                    && text.length() >= prefs.minLength()
                    && !prefs.isExcluded(sourcePackage)) {
                List<ClipItem> recent = dao.recent(1);
                boolean duplicate = !recent.isEmpty() && recent.get(0).text.equals(text);
                if (!duplicate) {
                    ClipItem item = ClipItem.of(text, ClipType.detect(text).key,
                            sourcePackage, sourceLabel, System.currentTimeMillis());
                    item.sensitive = isSensitive(text);
                    stored = dao.insert(item) > 0;
                }
            }
            if (done != null) {
                final boolean result = stored;
                main.post(() -> done.accept(result));
            }
        });
    }

    public void setPinned(long id, boolean pinned) {
        io.execute(() -> dao.setPinned(id, pinned));
    }

    public void delete(long id) {
        io.execute(() -> dao.delete(id));
    }

    public void clearAll() {
        io.execute(dao::deleteAll);
    }

    public void prune(long olderThan) {
        io.execute(() -> dao.deleteOlderThan(olderThan));
    }

    /** A clip is treated as sensitive when it looks like a secret rather than a note. */
    public static boolean isSensitive(String text) {
        if (text == null) return false;
        String t = text.toLowerCase(Locale.ROOT);
        String[] markers = {"password", "passcode", "كلمة السر", "كلمة المرور", "رمز التحقق",
                "رمز الدخول", "otp", "pin:", "cvv", "secret", "private key"};
        for (String marker : markers) {
            if (t.contains(marker)) return true;
        }
        return false;
    }
}
