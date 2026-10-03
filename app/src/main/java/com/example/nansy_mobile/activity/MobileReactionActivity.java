package com.example.nansy_mobile.activity;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nansy_mobile.CommandDataType;
import com.example.nansy_mobile.R;
import com.example.nansy_mobile.dto.CommandResponseDto;

public class MobileReactionActivity extends AppCompatActivity {
    private TextView commandResponseTextView;
    private Button commandResponseCloseButton;
    private Button commandResponseCopyButton;
    private String resultData;
    private String dataType;
    private String mobileReaction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mobile_reaction);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );

        commandResponseTextView = findViewById(R.id.commandResponseText);
        commandResponseCloseButton = findViewById(R.id.commandResponseCloseButton);
        commandResponseCopyButton = findViewById(R.id.commandResponseCopyButton);
        commandResponseCloseButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, CommandActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
        commandResponseCopyButton.setOnClickListener(this::handleCopyButton);

        resultData = getIntent().getStringExtra("resultData");
        dataType = getIntent().getStringExtra("dataType");
        mobileReaction = getIntent().getStringExtra("mobileReaction");

        handleCommandResponse();
    }

    private void handleCommandResponse() {
        System.out.println(dataType);
        System.out.println(resultData);

        CommandDataType commandDataType = CommandDataType.valueOf(dataType.toUpperCase());
        Object commandDataObject = commandDataType.convert(resultData);

        switch (mobileReaction) {
            case "copy":
                commandResponseTextView.setText(resultData);
                break;

            case "errorOrDone": // ТУТ ПАДАЕТ
                int data = (int) commandDataObject;
                if (data == 0) {
                    commandResponseTextView.setText(R.string.command_success);
                    commandResponseCopyButton.setVisibility(TextView.GONE);
                    break;
                } else {
                    String errorText = getString(R.string.command_error, String.valueOf(data));
                    commandResponseTextView.setText(errorText);
                    commandResponseCopyButton.setVisibility(TextView.GONE);
                    break;
                }
        }
    }

    private void handleCopyButton(View view) {
        String commandResponseText = commandResponseTextView.getText().toString();

        if (!TextUtils.isEmpty(commandResponseText)) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clipData = ClipData.newPlainText("commandResponse", commandResponseText);
            clipboard.setPrimaryClip(clipData);

            Toast.makeText(this, "Текст скопирован", Toast.LENGTH_SHORT).show();
        }
    }
}
