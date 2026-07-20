package com.example.unicorn_assistant.service;

import com.example.unicorn_assistant.model.Unicorn;
import com.example.unicorn_assistant.tool.DateTimeTools;
import com.example.unicorn_assistant.tool.WeatherTools;
import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.memory.repository.jdbc.PostgresChatMemoryRepositoryDialect;
import org.springframework.ai.document.Document;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import reactor.core.publisher.Flux;
import javax.sql.DataSource;
import java.util.List;

@Service
public class ChatService {

    private static final String DEFAULT_SYSTEM_PROMPT = """
            You are a helpful AI assistant for Unicorn Rentals, a fictional company that rents unicorns.
            Be friendly, helpful, and concise in your responses.
            If you don't have information, say I don't know, don't think up.
            """;

    private final ChatClient chatClient;
    private final VectorStore  vectorStore;
    private final RestClient restClient;

    public ChatService(ChatClient.Builder builder, DataSource dataSource, VectorStore vectorStore,
                       @Qualifier("mcpUnicornStore") McpSyncClient mcpUnicornStore, @Qualifier("mcpUnicornScheduler") McpSyncClient mcpUnicornScheduler) {

        this.vectorStore = vectorStore;
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8091")
                .build();

        var chatMemoryRepository = JdbcChatMemoryRepository.builder()
                .dataSource(dataSource)
                .dialect(new PostgresChatMemoryRepositoryDialect())
                .build();

        var chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(20)
                .build();

        this.chatClient = builder
                .defaultSystem(DEFAULT_SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        QuestionAnswerAdvisor.builder(vectorStore).build(),
                        SimpleLoggerAdvisor.builder().build())
                .defaultTools(new DateTimeTools(), new WeatherTools())
                .defaultToolCallbacks(new SyncMcpToolCallbackProvider(mcpUnicornStore), new SyncMcpToolCallbackProvider(mcpUnicornScheduler))
                .build();
    }

    public Flux<String> chat(String prompt, String username){
        return chatClient
                .prompt()
                .user(prompt)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, username))
                .stream().content();

    }

    public void loadDocument(){
        List<Unicorn> users = restClient.get()
                .uri("/api/unicorns")
                .retrieve()
                .body(new ParameterizedTypeReference<List<Unicorn>>() {});

        users.forEach( unicorn -> {
            var document = new Document("id: %s, name: %s, age: %s, size: %s, type: %s"
                    .formatted(unicorn.id(), unicorn.name(), unicorn.age(), unicorn.size(), unicorn.type()));
            vectorStore.add(List.of(document));
        });
    }

}
