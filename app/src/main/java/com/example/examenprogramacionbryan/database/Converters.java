package com.example.examenprogramacionbryan.database;

import androidx.room.TypeConverter;

public class Converters {
    @TypeConverter
    public static String fromLogStatus(LogStatus status) {
        return status == null ? null : status.name();
    }

    @TypeConverter
    public static LogStatus toLogStatus(String status) {
        return status == null ? null : LogStatus.valueOf(status);
    }
}
