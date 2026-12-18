package com.zaid.hafiza.backup;

import android.content.Context;
import android.net.Uri;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.zaid.hafiza.data.ClipItem;
import com.zaid.hafiza.data.Repo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Reads and writes the archive as a local file. Nothing leaves the device. */
public final class BackupHelper {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<ClipItem>>() { }.getType();

    private BackupHelper() { }

    public static void writeJson(Context context, Uri uri, List<ClipItem> items) throws IOException {
        try (OutputStream out = context.getContentResolver().openOutputStream(uri, "wt")) {
            if (out == null) throw new IOException("no stream");
            out.write(GSON.toJson(items, LIST_TYPE).getBytes(StandardCharsets.UTF_8));
        }
    }

    public static void writeText(Context context, Uri uri, List<ClipItem> items) throws IOException {
        StringBuilder builder = new StringBuilder();
        for (ClipItem item : items) builder.append(item.text).append("\n\n");
        try (OutputStream out = context.getContentResolver().openOutputStream(uri, "wt")) {
            if (out == null) throw new IOException("no stream");
            out.write(builder.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    public static int readJson(Context context, Uri uri, Repo repo) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IOException("no stream");
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) builder.append(line);
        }
        List<ClipItem> items = GSON.fromJson(builder.toString(), LIST_TYPE);
        if (items == null) return 0;
        int imported = 0;
        for (ClipItem item : items) {
            item.id = 0;
            if (repo.dao().insert(item) > 0) imported++;
        }
        return imported;
    }
}
