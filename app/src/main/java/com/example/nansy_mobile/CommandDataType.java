package com.example.nansy_mobile;

import android.graphics.BitmapFactory;
import android.os.Build;

import java.util.Base64;

public enum CommandDataType {
    STRING {
        public Object convert(String data) {
            return data;
        }
    },
    IMAGE {
        public Object convert(String data) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    byte[] bytes = Base64.getDecoder().decode(data);
                    return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                } else {
                    byte[] bytes = android.util.Base64.decode(data, android.util.Base64.DEFAULT);
                    return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                }
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
    },
    INT {
        public Object convert(String data) {
            try {
                return Integer.parseInt(data);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
    };

    public abstract Object convert(String data);
}
