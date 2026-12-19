package com.mcp.commandexecution.dtos;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "commands")
public class CommandsDto {
    @Id
    private String documentId;
    private int commandTypeId;
    private String description;
    private String command;

    public CommandsDto() {
    }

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
