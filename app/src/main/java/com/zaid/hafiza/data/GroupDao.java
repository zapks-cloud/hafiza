package com.zaid.hafiza.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface GroupDao {
    @Query("SELECT * FROM groups ORDER BY createdAt ASC")
    List<ClipGroup> allNow();

    @Query("SELECT * FROM groups ORDER BY createdAt ASC")
    LiveData<List<ClipGroup>> observeAll();

    @Insert
    long insert(ClipGroup group);

    @Query("DELETE FROM groups WHERE id = :id")
    void delete(long id);

    @Query("UPDATE clips SET groupId = NULL WHERE groupId = :id")
    void detachItems(long id);
}
