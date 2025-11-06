package com.example.examenprogramacionbryan.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface LogDao {

    @Insert
    void insert(LogApp log);

    @Query("SELECT * FROM logs_app")
    List<LogApp> getAllLogs();

    @Query("DELETE FROM logs_app")
    void deleteAllLogs();
}
