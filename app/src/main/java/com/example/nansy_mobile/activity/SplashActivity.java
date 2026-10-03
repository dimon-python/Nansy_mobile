package com.example.nansy_mobile.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nansy_mobile.AuthHttpHandler;
import com.example.nansy_mobile.MyApplication;
import com.example.nansy_mobile.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );

        navigateToNext();
    }

    private void navigateToNext() {

        new Thread(() -> {
            final Intent intent;

            if (!MyApplication.isConnected()) {
                intent = new Intent(this, NoEthernetActivity.class);
            } else if (!MyApplication.hasToken()) {
                intent = new Intent(this, LoginActivity.class);
            } else if (!MyApplication.isVersionActual()) {
                intent = new Intent(this, BadVersionActivity.class);
            } else {
                if (AuthHttpHandler.verify()){
                    intent = new Intent(this, CommandActivity.class);
                } else {
                    intent = new Intent(this, LoginActivity.class);
                }
            }

            runOnUiThread(() -> {
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }).start();
    }
}
