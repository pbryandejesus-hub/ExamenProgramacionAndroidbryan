package com.example.examenprogramacionbryan;

import android.app.Application;
import com.example.examenprogramacionbryan.ui.ThemeManager;

public class MainApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.applyTheme(this);
    }
}
