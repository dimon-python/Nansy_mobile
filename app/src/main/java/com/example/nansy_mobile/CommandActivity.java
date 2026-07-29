package com.example.nansy_mobile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class CommandActivity extends AppCompatActivity {
    private ImageButton commandButton;
    private StompWebSocketHandler stomp;
    private String mobileId;
    private static final int REQUEST_CODE_SCAN_QR = 1002;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_command);

        commandButton = findViewById(R.id.commandButton);

        String serverUrl = ConfigManager.getSystemProperty("websocket.server.url");
        String username = "Dimond";
        String jwtToken = JwtHandler.getJwtToken();

        stomp = new StompWebSocketHandler();
        stomp.connect(serverUrl, username, jwtToken).join();

        stomp.announce();
        mobileId = stomp.getMobileId();
        System.out.println("MOBILE ID: " + mobileId);

        commandButton.setOnClickListener(v -> {
            Intent intent = new Intent(CommandActivity.this, QrScannerActivity.class);
            startActivityForResult(intent, 1002);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_SCAN_QR && resultCode == RESULT_OK && data != null) {
            String qrResult = data.getStringExtra("qr_result");
            System.out.println("✅ QR Result: " + qrResult);
            connectToPc(qrResult);
        }
    }

    private void connectToPc(String pcId) {
        stomp.subscribe("/topic/connect/" + mobileId, this::handleConnectResponse);
        stomp.send("/app/connect/mobile", pcId);
    }

    private void handleConnectResponse(String response) {
        System.out.println(response);
    }
}