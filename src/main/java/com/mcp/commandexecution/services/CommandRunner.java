package com.mcp.commandexecution.services;

import org.springframework.stereotype.Component;

@Component
public class CommandRunner {
    public String execute(String command) {
        return "Command executed: " + command;
    }

}
