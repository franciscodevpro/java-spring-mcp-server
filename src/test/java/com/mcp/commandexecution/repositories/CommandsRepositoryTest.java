package com.mcp.commandexecution.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mcp.commandexecution.dtos.CommandTypesDto;
import com.mcp.commandexecution.dtos.CommandsDto;

@ExtendWith(MockitoExtension.class)
class CommandsRepositoryTest {

    @Mock
    private CommandTypesMongoRepository commandTypesMongoRepository;

    @Mock
    private CommandsMongoRepository commandsMongoRepository;

    private CommandsRepository createRepository() {
        return new CommandsRepository(commandTypesMongoRepository, commandsMongoRepository);
    }

    @Test
    void findAllCommandTypesReturnsConfiguredCommandTypes() {
        List<CommandTypesDto> expected = List.of(new CommandTypesDto(1, "Deploy", "deploy-app"));
        when(commandTypesMongoRepository.findAll()).thenReturn(expected);

        List<CommandTypesDto> commandTypes = createRepository().findAllCommandTypes();

        assertEquals(expected, commandTypes);
        verify(commandTypesMongoRepository).findAll();
    }

    @Test
    void findAllCommandsReturnsConfiguredCommands() {
        List<CommandsDto> expected = List.of(new CommandsDto(1, "Deploy", "deploy-app"));
        when(commandsMongoRepository.findAll()).thenReturn(expected);

        List<CommandsDto> commands = createRepository().findAllCommands();

        assertEquals(expected, commands);
        verify(commandsMongoRepository).findAll();
    }

    @Test
    void findCommandByTypeIdReturnsMatchingCommand() {
        CommandsDto expected = new CommandsDto(2, "Deploy", "deploy-app");
        when(commandsMongoRepository.findFirstByCommandTypeId(2)).thenReturn(Optional.of(expected));

        CommandsDto command = createRepository().findCommandByTypeId(2);

        assertNotNull(command);
        assertEquals(2, command.getCommandTypeId());
        assertEquals(expected, command);
        verify(commandsMongoRepository).findFirstByCommandTypeId(2);
    }

    @Test
    void findCommandByTypeIdReturnsNullWhenIdDoesNotExist() {
        when(commandsMongoRepository.findFirstByCommandTypeId(99)).thenReturn(Optional.empty());

        assertNull(createRepository().findCommandByTypeId(99));
        verify(commandsMongoRepository).findFirstByCommandTypeId(99);
    }
}
