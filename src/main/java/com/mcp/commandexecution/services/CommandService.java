package com.mcp.commandexecution.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.mcp.commandexecution.dtos.CommandsDto;
import com.mcp.commandexecution.dtos.MessageRecord;
import com.mcp.commandexecution.repositories.CommandsRepository;

import tools.jackson.databind.ObjectMapper;

@Component
public class CommandService {

    @Autowired
    CommandsRepository commandTypesRepository;

    @Autowired
    CommandRunner commandRunner;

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
            return commandRunner.execute(command.getDescription(), command.getCommand());
        }
        return new MessageRecord("Command not found", "The command with type ID " + commandTypeId + " does not exist.");
    }

}
