package com.zaid.hafiza.data;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {ClipItem.class, ClipGroup.class, ExcludedApp.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ClipDao clips();

    public abstract GroupDao groups();
}
