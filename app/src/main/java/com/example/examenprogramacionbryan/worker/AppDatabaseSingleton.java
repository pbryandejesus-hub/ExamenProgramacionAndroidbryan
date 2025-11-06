package com.example.examenprogramacionbryan.worker;

import android.content.Context;
import androidx.room.Room;
import com.example.examenprogramacionbryan.database.AppDatabase;

public class AppDatabaseSingleton {
    private static AppDatabase instance = null;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                context.getApplicationContext(),
                AppDatabase.class,
                "app-database"
            )
            .fallbackToDestructiveMigration() // Añadido para manejar la actualización de la versión
            .build();
        }
        return instance;
    }
}
