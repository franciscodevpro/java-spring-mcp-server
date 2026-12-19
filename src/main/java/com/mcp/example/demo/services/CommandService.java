package com.mcp.example.demo.services;

import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.mcp.example.demo.dtos.CommandsDto;
import com.mcp.example.demo.dtos.MessageRecord;
import com.mcp.example.demo.repositories.CommandsRepository;

import tools.jackson.databind.ObjectMapper;

@Component
public class CommandService {

    @Autowired
    CommandsRepository commandTypesRepository;

    public String getCommandTypesToExecute() {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(commandTypesRepository.findAllCommandTypes());
        } catch (Exception e) {
            e.printStackTrace();
            return "Error retrieving command types";
        }
    }

    public MessageRecord executeCommand(int commandTypeId) {
        CommandsDto command = commandTypesRepository.findCommandByTypeId(commandTypeId);
        if (command != null) {
            return new MessageRecord("Command executed", command.getDescription());
        }
        return new MessageRecord("Command not found", "Description 1");
    }

}
