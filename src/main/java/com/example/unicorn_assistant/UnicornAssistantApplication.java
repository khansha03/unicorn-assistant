package com.example.unicorn_assistant;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class UnicornAssistantApplication {

	public static void main(String[] args) {
		SpringApplication.run(UnicornAssistantApplication.class, args);
	}

	@Bean
	@Qualifier("mcpUnicornStore")
	public McpSyncClient unicornClient(){
		var mcp = McpClient
				.sync(HttpClientSseClientTransport.builder("http://localhost:8091/api/unicorns").build())
				.build();
		mcp.initialize();
		return mcp;
	}

	@Bean
	@Qualifier("mcpUnicornScheduler")
	public McpSyncClient schedulerClient(){
		var mcp = McpClient
				.sync(HttpClientSseClientTransport.builder("http://localhost:8092/api/schedule").build())
				.build();
		mcp.initialize();
		return mcp;
	}

}
