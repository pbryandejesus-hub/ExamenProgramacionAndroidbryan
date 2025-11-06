package com.example.examenprogramacionbryan.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {LogApp.class}, version = 3, exportSchema = false) // Versión incrementada
public abstract class AppDatabase extends RoomDatabase {
    public abstract LogDao logDao();
}
