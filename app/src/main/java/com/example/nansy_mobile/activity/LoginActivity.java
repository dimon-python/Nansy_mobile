package com.example.nansy_mobile.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nansy_mobile.AuthHttpHandler;
import com.example.nansy_mobile.ConfigManager;
import com.example.nansy_mobile.R;

public class LoginActivity extends AppCompatActivity {
    private EditText loginUsernameInput;
    private EditText loginPasswordInput;
    private Button loginButton;
    private Button openRegistryWindowButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );

        new ConfigManager(this);
        AuthHttpHandler.init(this);

        loginUsernameInput = findViewById(R.id.loginUsernameInput);
        loginPasswordInput = findViewById(R.id.loginPasswordInput);
        loginButton = findViewById(R.id.loginButton);
        openRegistryWindowButton = findViewById(R.id.openRegistryWindowButton);

        loginButton.setOnClickListener(v -> {
            loginButton.setClickable(false);
            String username = loginUsernameInput.getText().toString();
            String password = loginPasswordInput.getText().toString();
            new Thread(() -> {
                if (username.trim().isEmpty() || password.trim().isEmpty()) {
                    runOnUiThread(() ->
                            Toast.makeText(this, R.string.no_data_login_error, Toast.LENGTH_SHORT).show()
                    );
                } else {
                    boolean success = AuthHttpHandler.login(username, password);
                    runOnUiThread(() -> {
                        if (success) {
                            startActivity(new Intent(this, CommandActivity.class));
                        } else {
                            Toast.makeText(this, R.string.not_logged_error, Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }).start();
        });

        openRegistryWindowButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegistryActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

}
