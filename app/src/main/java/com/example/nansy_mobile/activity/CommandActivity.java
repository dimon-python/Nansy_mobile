package com.example.nansy_mobile.activity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import com.example.nansy_mobile.CommandDataType;
import com.example.nansy_mobile.R;
import com.example.nansy_mobile.StompWebSocketHandler;
import com.example.nansy_mobile.dto.CommandConnectResponseDto;
import com.example.nansy_mobile.dto.CommandResponseDto;
import com.example.nansy_mobile.dto.ConnectResponseDto;
import com.google.gson.Gson;

import java.util.List;

public class CommandActivity extends AppCompatActivity {
    private Button scanQrButton;
    private StompWebSocketHandler stomp;
    private String mobileId;
    private static final int REQUEST_CODE_SCAN_QR = 1002;
    private static final String CONNECT_RESPONSE_TOPIC = "/topic/connect/response/";
    private static final String CONNECT_MOBILE_ENDPOINT = "/app/connect/mobile";
    private static final String COMMAND_REQUEST_ENDPOINT = "/app/command/request";
    private static final String COMMAND_RESPONSE_TOPIC = "/topic/command/response/";
    private GridLayout commandButtons;
    private final ActivityResultLauncher<Intent> qrScannerLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
               String qrResult = result.getData().getStringExtra("qr_result");
               System.out.println("✅ QR Result: " + qrResult);
               connectToPc(qrResult);
            }
        }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_command);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );

        scanQrButton = findViewById(R.id.scanQrButton);
        commandButtons = findViewById(R.id.commandButtons);

        stomp = new StompWebSocketHandler();
        stomp.connect().join();

        stomp.announce();
        mobileId = stomp.getMobileId();
        System.out.println("MOBILE ID: " + mobileId);

        scanQrButton.setOnClickListener(v -> {
            Intent intent = new Intent(CommandActivity.this, QrScannerActivity.class);
            qrScannerLauncher.launch(intent);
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
        stomp.subscribe(CONNECT_RESPONSE_TOPIC + mobileId, this::handleConnectResponse);
        stomp.send(CONNECT_MOBILE_ENDPOINT, pcId);
    }

    private void handleConnectResponse(String jsonResponse) {
        System.out.println(jsonResponse);

        Gson gson = new Gson();
        ConnectResponseDto response = gson.fromJson(jsonResponse, ConnectResponseDto.class);

        boolean connectResponse = response.isConnectResponse();
        if (connectResponse) {
            List<CommandConnectResponseDto> commandList = response.getCommandList();

            if (commandList == null || commandList.isEmpty()) {
                return;
            }

            stomp.subscribe(COMMAND_RESPONSE_TOPIC + mobileId, this::handleCommandResponse);

            runOnUiThread(() -> {
                commandButtons.removeAllViews();

                for (CommandConnectResponseDto command : commandList) {
                    Button button = new AppCompatButton(this);
                    button.setText(command.getName());
                    button.setTag(command.getId());
                    button.setHeight(150);
                    button.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.foreground));
                    button.setOnClickListener(v -> {
                        Long commandId = (Long) v.getTag();
                        stomp.send(COMMAND_REQUEST_ENDPOINT, commandId.toString());
                    });

                    GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                    params.width = 0;
                    params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
                    params.setMargins(8, 8, 8, 8);
                    button.setLayoutParams(params);

                    commandButtons.addView(button);
                }
            });

        }
    }

    private void handleCommandResponse(String responseJson) {
        Gson gson = new Gson();
        CommandResponseDto response = gson.fromJson(responseJson, CommandResponseDto.class);

        if (response.getMobileReaction() != null && response.getCommandResultData() != null) {
            Intent intent = new Intent(this, MobileReactionActivity.class);
            intent.putExtra("resultData", response.getCommandResultData());
            intent.putExtra("dataType", response.getDataType());
            intent.putExtra("mobileReaction", response.getMobileReaction());
            startActivity(intent);
        }
    }
}