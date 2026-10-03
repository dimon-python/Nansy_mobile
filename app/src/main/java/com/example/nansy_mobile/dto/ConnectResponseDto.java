package com.example.nansy_mobile.dto;

import java.util.List;

public class ConnectResponseDto {
    private boolean connectResponse;
    private List<CommandConnectResponseDto> commandList;

    public boolean isConnectResponse() {
        return connectResponse;
    }
    public void setConnectResponse(boolean connectResponse) {
        this.connectResponse = connectResponse;
    }
    public List<CommandConnectResponseDto> getCommandList() {
        return commandList;
    }
    public void setCommandList(List<CommandConnectResponseDto> commandList) {
        this.commandList = commandList;
    }
}
