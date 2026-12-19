package com.mcp.example.demo.dtos;

public class CommandTypesDto {
    int id;
    String description;
    String commandType;

    public CommandTypesDto(int id, String description, String commandType) {
        this.id = id;
        this.description = description;
        this.commandType = commandType;
    }

    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public String getCommandType() {
        return commandType;
    }
}
