package com.example.groceryshop.activities;

import android.os.Bundle;

import com.example.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends BaseMenuActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_settings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        SwitchMaterial switchDarkMode = findViewById(R.id.switch_dark_mode);
        SwitchMaterial switchNotifications = findViewById(R.id.switch_notifications);

        switchDarkMode.setChecked(sessionManager.isDarkModeEnabled());
        switchNotifications.setChecked(sessionManager.isNotificationsEnabled());

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) ->
                sessionManager.setDarkModeEnabled(isChecked));

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) ->
                sessionManager.setNotificationsEnabled(isChecked));
    }
}
