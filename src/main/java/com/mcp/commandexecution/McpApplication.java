package com.mcp.commandexecution;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.mcp.commandexecution.config.SshProperties;

@SpringBootApplication
@EnableConfigurationProperties(SshProperties.class)
public class McpApplication {

	public static void main(String[] args) {
		SpringApplication.run(McpApplication.class, args);
	}

}
