package com.mcp.commandexecution.dtos;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "command_types")
public class CommandTypesDto {
    @Id
    private String documentId;
    private int id;
    private String description;
    private String commandType;

    public CommandTypesDto() {
    }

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
