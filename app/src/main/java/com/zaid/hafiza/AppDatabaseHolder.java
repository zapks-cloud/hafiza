package com.zaid.hafiza;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Room;

import com.zaid.hafiza.data.AppDatabase;
import com.zaid.hafiza.data.ClipGroup;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executors;

/**
 * Small bridge so the groups screen can read and write groups without threading a
 * second view model through every fragment.
 */
public final class AppDatabaseHolder {

    private static final MutableLiveData<List<ClipGroup>> GROUPS =
            new MutableLiveData<>(Collections.emptyList());
    private static AppDatabase database;

    private AppDatabaseHolder() { }

    private static AppDatabase db(Context context) {
        if (database == null) {
            database = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "hafiza.db").build();
        }
        return database;
    }

    public static LiveData<List<ClipGroup>> groups(Context context) {
        refresh(context);
        return GROUPS;
    }

    public static void refresh(Context context) {
        Executors.newSingleThreadExecutor().execute(() ->
                GROUPS.postValue(db(context).groups().allNow()));
    }

    public static void createGroup(Context context, String name) {
        Executors.newSingleThreadExecutor().execute(() -> {
            ClipGroup group = new ClipGroup();
            group.name = name;
            group.createdAt = System.currentTimeMillis();
            db(context).groups().insert(group);
            GROUPS.postValue(db(context).groups().allNow());
        });
    }
}
