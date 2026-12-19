package com.mcp.example.demo.presentation;

import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.mcp.example.demo.dtos.CommandsDto;
import com.mcp.example.demo.dtos.MessageRecord;
import com.mcp.example.demo.repositories.CommandsRepository;
import com.mcp.example.demo.services.CommandService;

import tools.jackson.databind.ObjectMapper;

@Component
public class CommandMCP {

    @Autowired
    CommandService commandService;

    @McpResource(uri = "getCommandTypesToExecute", name = "getCommandTypesToExecute", mimeType = "application/json", description = "Get the types of commands that can be executed")
    public String getCommandTypesToExecute() {
        return commandService.getCommandTypesToExecute();
    }

    @McpTool(name = "executeCommand", description = "Execute a shell command based on the provided command type")
    public MessageRecord executeCommand(
            @McpToolParam(description = "The command type id to execute") int commandTypeId) {

        return commandService.executeCommand(commandTypeId);
    }
}
