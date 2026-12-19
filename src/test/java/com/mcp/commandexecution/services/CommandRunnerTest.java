package com.mcp.commandexecution.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.mcp.commandexecution.dtos.MessageRecord;

class CommandRunnerTest {

    private final CommandRunner commandRunner = new CommandRunner();

    @Test
    void executeReturnsSuccessfulMessageUsingDescription() {
        MessageRecord result = commandRunner.execute("Deploy authentication", "deploy-auth");

        assertEquals("Command executed: Deploy authentication", result.title());
        assertEquals("Command executed successfully.", result.description());
    }
}
