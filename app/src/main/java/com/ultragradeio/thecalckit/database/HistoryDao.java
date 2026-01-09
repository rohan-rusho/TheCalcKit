package com.ultragradeio.thecalckit.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface HistoryDao {

    @Insert
    void insert(HistoryEntity historyEntity);

    @Query("SELECT * FROM history ORDER BY timestamp DESC")
    List<HistoryEntity> getAllHistory();

    @Query("DELETE FROM history")
    void clearHistory();
}