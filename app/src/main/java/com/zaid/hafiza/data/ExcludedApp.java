package com.zaid.hafiza.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "excluded_apps")
public class ExcludedApp {
    @PrimaryKey @NonNull public String packageName = "";
    public String label;
    public long addedAt;
}
