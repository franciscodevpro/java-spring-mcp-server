package com.mcp.commandexecution.dtos;

public class CommandsDto {
    int commandTypeId;
    String description;
    String command;

    public CommandsDto(int commandTypeId, String description, String command) {
        this.commandTypeId = commandTypeId;
        this.description = description;
        this.command = command;
    }

    public int getCommandTypeId() {
        return commandTypeId;
    }

    public String getDescription() {
        return description;
    }

    public String getCommand() {
        return command;
    }
}
