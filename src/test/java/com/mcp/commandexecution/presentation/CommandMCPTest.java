package com.mcp.commandexecution.presentation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mcp.commandexecution.dtos.MessageRecord;
import com.mcp.commandexecution.services.CommandService;

@ExtendWith(MockitoExtension.class)
class CommandMCPTest {

    @Mock
    private CommandService commandService;

    @InjectMocks
    private CommandMCP commandMCP;

    @Test
    void getCommandTypesToExecuteReturnsServiceResult() {
        String expected = "[{\"id\":1,\"description\":\"Deploy\",\"commandType\":\"deploy-app\"}]";
        when(commandService.getCommandTypesToExecute()).thenReturn(expected);

        String result = commandMCP.getCommandTypesToExecute();

        assertEquals(expected, result);
        verify(commandService).getCommandTypesToExecute();
    }

    @Test
    void executeCommandReturnsServiceResult() {
        int commandTypeId = 4;
        MessageRecord expected = new MessageRecord("Command executed: Deploy", "Command executed successfully.");
        when(commandService.executeCommand(commandTypeId)).thenReturn(expected);

        MessageRecord result = commandMCP.executeCommand(commandTypeId);

        assertEquals(expected, result);
        verify(commandService).executeCommand(commandTypeId);
    }
}
