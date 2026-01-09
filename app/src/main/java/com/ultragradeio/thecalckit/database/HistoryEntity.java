package com.ultragradeio.thecalckit.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "history")
public class HistoryEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String calculatorName;
    public String inputData;
    public String result;
    public long timestamp;
}