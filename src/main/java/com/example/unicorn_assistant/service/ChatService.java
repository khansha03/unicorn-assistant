package com.example.unicorn_assistant.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.memory.repository.jdbc.PostgresChatMemoryRepositoryDialect;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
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
    //  Inject VectorStore (auto-configured as PgVector)
    private final VectorStore vectorStore;

    // Add VectorStore reference for document loading
    public ChatService(ChatClient.Builder builder , DataSource dataSource, VectorStore vectorStore) {

        this.vectorStore = vectorStore;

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
                        SimpleLoggerAdvisor.builder().build(),
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        // Add RAG advisor to the client
                        QuestionAnswerAdvisor.builder(vectorStore).build())
                .build();
    }

    public Flux<String> chat(String prompt, String username) {
        return chatClient
                .prompt()
                .user(prompt)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, username))
                .stream().content();
    }

    // Method to load documents into the vector store
    public void loadDocument(String content) {
        vectorStore.add(List.of(new Document(content)));
    }

}
