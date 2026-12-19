package com.mcp.commandexecution.services;

import org.springframework.stereotype.Component;

import com.mcp.commandexecution.dtos.MessageRecord;

@Component
public class CommandRunner {
    public MessageRecord execute(String description, String command) {
        return new MessageRecord("Command executed: " + description, "Command executed successfully.");
    }

}
