package com.mcp.commandexecution.dtos;

public record SshCommandResult(int exitCode, String stdout, String stderr) {

    public boolean isSuccess() {
        return exitCode == 0;
    }
}
