package com.example.nansy_mobile.dto;

public class CommandResponseDto {
    private String commandResultData;
    private String mobileReaction;
    private String dataType;

    public void setCommandResultData(String commandResultData) {
        this.commandResultData = commandResultData;
    }

    public void setMobileReaction(String mobileReaction) {
        this.mobileReaction = mobileReaction;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public String getCommandResultData() { return commandResultData; }
    public String getMobileReaction() { return mobileReaction; }
    public String getDataType() { return dataType; }
}