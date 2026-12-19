package com.mcp.commandexecution.repositories;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.mcp.commandexecution.dtos.CommandsDto;

public interface CommandsMongoRepository extends MongoRepository<CommandsDto, String> {
    Optional<CommandsDto> findFirstByCommandTypeId(int commandTypeId);
}
