package com.zaid.hafiza.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ClipDao {
    @Query("SELECT * FROM clips ORDER BY pinned DESC, createdAt DESC")
    LiveData<List<ClipItem>> observeAll();

    @Query("SELECT * FROM clips WHERE type = :type ORDER BY pinned DESC, createdAt DESC")
    LiveData<List<ClipItem>> observeByType(String type);

    @Query("SELECT * FROM clips ORDER BY pinned DESC, createdAt DESC")
    List<ClipItem> allNow();

    @Query("SELECT COUNT(*) FROM clips")
    LiveData<Integer> count();

    @Query("SELECT COUNT(*) FROM clips")
    int countNow();

    @Query("SELECT * FROM clips ORDER BY createdAt DESC LIMIT 1")
    LiveData<ClipItem> latest();

    @Query("SELECT * FROM clips ORDER BY createdAt DESC LIMIT :limit")
    List<ClipItem> recent(int limit);

    @Query("SELECT * FROM clips WHERE id = :id")
    ClipItem byId(long id);

    @Query("SELECT COUNT(*) FROM clips WHERE sourcePackage = :pkg")
    int countForPackage(String pkg);

    @Query("SELECT DISTINCT sourcePackage, sourceLabel FROM clips WHERE sourcePackage IS NOT NULL ORDER BY sourceLabel")
    List<SourceRow> sources();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(ClipItem item);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    List<Long> insertAll(List<ClipItem> items);

    @Update
    void update(ClipItem item);

    @Query("UPDATE clips SET pinned = :pinned WHERE id = :id")
    void setPinned(long id, boolean pinned);

    @Query("UPDATE clips SET groupId = :groupId WHERE id = :id")
    void setGroup(long id, Long groupId);

    @Query("DELETE FROM clips WHERE id = :id")
    void delete(long id);

    @Query("DELETE FROM clips")
    void deleteAll();

    @Query("DELETE FROM clips WHERE createdAt < :before AND pinned = 0")
    int deleteOlderThan(long before);
}
