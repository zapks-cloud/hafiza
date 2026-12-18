package com.zaid.hafiza.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "clips", indices = {@Index("createdAt"), @Index("pinned"), @Index("groupId")})
public class ClipItem {
    @PrimaryKey(autoGenerate = true) public long id;
    @NonNull public String text = "";
    @NonNull public String type = "TEXT";
    public String sourcePackage;
    public String sourceLabel;
    public long createdAt;
    public boolean pinned;
    public Long groupId;
    public boolean sensitive;

    public ClipItem() { }

    public static ClipItem of(String text, String type, String sourcePackage, String sourceLabel, long createdAt) {
        ClipItem item = new ClipItem();
        item.text = text;
        item.type = type;
        item.sourcePackage = sourcePackage;
        item.sourceLabel = sourceLabel;
        item.createdAt = createdAt;
        return item;
    }
}
