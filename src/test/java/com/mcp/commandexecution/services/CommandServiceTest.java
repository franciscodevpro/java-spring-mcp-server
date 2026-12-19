package com.mcp.commandexecution.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mcp.commandexecution.dtos.CommandTypesDto;
import com.mcp.commandexecution.dtos.CommandsDto;
import com.mcp.commandexecution.dtos.MessageRecord;
import com.mcp.commandexecution.repositories.CommandsRepository;

@ExtendWith(MockitoExtension.class)
class CommandServiceTest {

    @Mock
    private CommandsRepository commandTypesRepository;

    @Mock
    private CommandRunner commandRunner;

    @InjectMocks
    private CommandService commandService;

    @Test
    void getCommandTypesToExecuteSerializesRepositoryResults() {
        when(commandTypesRepository.findAllCommandTypes())
                .thenReturn(List.of(new CommandTypesDto(7, "Deploy", "deploy-app")));

        String result = commandService.getCommandTypesToExecute();

        assertTrue(result.contains("\"id\":7"));
        assertTrue(result.contains("\"description\":\"Deploy\""));
        assertTrue(result.contains("\"commandType\":\"deploy-app\""));
        verify(commandTypesRepository).findAllCommandTypes();
    }

    @Test
    void getCommandTypesToExecuteReturnsErrorWhenRepositoryThrowsException() {
        doThrow(new RuntimeException("Repository unavailable"))
                .when(commandTypesRepository).findAllCommandTypes();

        String result = commandService.getCommandTypesToExecute();

        assertEquals("Error retrieving command types", result);
        verify(commandTypesRepository).findAllCommandTypes();
    }

    @Test
    void executeCommandDelegatesToRunnerWhenCommandExists() {
        CommandsDto command = new CommandsDto(7, "Deploy", "deploy-app");
        MessageRecord expected = new MessageRecord("Command executed: Deploy", "Command executed successfully.");
        when(commandTypesRepository.findCommandByTypeId(7)).thenReturn(command);
        when(commandRunner.execute("Deploy", "deploy-app")).thenReturn(expected);

        MessageRecord result = commandService.executeCommand(7);

        assertEquals(expected, result);
        verify(commandTypesRepository).findCommandByTypeId(7);
        verify(commandRunner).execute("Deploy", "deploy-app");
    }

    @Test
    void executeCommandReturnsNotFoundMessageWhenCommandDoesNotExist() {
        when(commandTypesRepository.findCommandByTypeId(99)).thenReturn(null);

        MessageRecord result = commandService.executeCommand(99);

        assertNotNull(result);
        assertEquals("Command not found", result.title());
        assertEquals("The command with type ID 99 does not exist.", result.description());
        verify(commandTypesRepository).findCommandByTypeId(99);
        verifyNoInteractions(commandRunner);
    }
}
