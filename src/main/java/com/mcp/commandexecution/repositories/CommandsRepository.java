package com.mcp.commandexecution.repositories;

import org.springframework.stereotype.Repository;

import com.mcp.commandexecution.dtos.CommandTypesDto;
import com.mcp.commandexecution.dtos.CommandsDto;

@Repository
public class CommandsRepository {
    private final CommandTypesMongoRepository commandTypesRepository;
    private final CommandsMongoRepository commandsRepository;

    public CommandsRepository(CommandTypesMongoRepository commandTypesRepository,
            CommandsMongoRepository commandsRepository) {
        this.commandTypesRepository = commandTypesRepository;
        this.commandsRepository = commandsRepository;
    }

    public java.util.List<CommandTypesDto> findAllCommandTypes() {
        return commandTypesRepository.findAll();
    }

    public java.util.List<CommandsDto> findAllCommands() {
        return commandsRepository.findAll();
    }

    public CommandsDto findCommandByTypeId(int commandTypeId) {
        return commandsRepository.findFirstByCommandTypeId(commandTypeId).orElse(null);
    }
}
