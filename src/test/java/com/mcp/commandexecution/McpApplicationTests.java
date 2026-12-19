package com.mcp.commandexecution;

import org.mockito.MockedStatic;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

import static org.mockito.Mockito.mockStatic;

@SpringBootTest(classes = McpApplication.class)
class McpApplicationTests {

	@Test
	void applicationContextLoads() {
	}

	@Test
	void mainStartsMcpApplication() {
		String[] args = { "--spring.main.banner-mode=off" };

		try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
			McpApplication.main(args);

			springApplication.verify(() -> SpringApplication.run(McpApplication.class, args));
		}
	}

}
