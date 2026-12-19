package com.mcp.commandexecution.repositories;

import org.springframework.stereotype.Component;

import com.mcp.commandexecution.dtos.CommandTypesDto;
import com.mcp.commandexecution.dtos.CommandsDto;

@Component
public class CommandsRepository {
    private java.util.List<CommandTypesDto> commandTypes;
    private java.util.List<CommandsDto> commands;

    public CommandsRepository() {
        commandTypes = java.util.Arrays.asList(
                new CommandTypesDto(1, "subir nova versão do sistema de autenticação", "subir sistema de autenticação"),
                new CommandTypesDto(2, "Subir nova versão do sistema de perguntas e respostas",
                        "Subir sistema de perguntas e respostas"),
                new CommandTypesDto(3, "Subir nova versão do sistema de odontograma", "Subir sistema de odontograma"));

        commands = java.util.Arrays.asList(
                new CommandsDto(1, "Subir nova versão do sistema de autenticação", "Subir sistema de autenticação"),
                new CommandsDto(2, "Subir nova versão do sistema de perguntas e respostas",
                        "Subir sistema de perguntas e respostas"),
                new CommandsDto(3, "Subir nova versão do sistema de odontograma", "Subir sistema de odontograma"));
    }

    public java.util.List<CommandTypesDto> findAllCommandTypes() {
        return commandTypes;
    }

    public java.util.List<CommandsDto> findAllCommands() {
        return commands;
    }

    public CommandsDto findCommandByTypeId(int commandTypeId) {
        return commands.stream()
                .filter(command -> command.getCommandTypeId() == commandTypeId)
                .findFirst()
                .orElse(null);
    }
}
