package com.example.nansy_mobile.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nansy_mobile.AuthHttpHandler;
import com.example.nansy_mobile.ConfigManager;
import com.example.nansy_mobile.MyApplication;
import com.example.nansy_mobile.R;

public class NoEthernetActivity extends AppCompatActivity {
    private Button checkEthernetButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_no_ethernet);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );

        AuthHttpHandler.init(this);
        new ConfigManager(this);

        checkEthernetButton = findViewById(R.id.noEthernetButton);

        checkEthernetButton.setOnClickListener(v -> {
            new Thread(() -> {
                boolean isConnected = AuthHttpHandler.checkConnection();

                runOnUiThread(() -> {
                    System.out.println("button is clicked");
                    if (isConnected) {
                        Intent intent;
                        if (MyApplication.getInstance().hasToken()) {
                            intent = new Intent(this, CommandActivity.class);
                        } else {
                            intent = new Intent(this, LoginActivity.class);
                        }
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, R.string.no_ethernet_toast_message, Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        });
    }
}
