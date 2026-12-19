package com.mcp.commandexecution.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.mcp.commandexecution.dtos.CommandTypesDto;

public interface CommandTypesMongoRepository extends MongoRepository<CommandTypesDto, String> {
}
