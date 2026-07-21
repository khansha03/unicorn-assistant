# Conversation memory

Let's interact with the AI Agent:
- `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: alan" -d '{"prompt": "My name is Alan"}'`
- `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: alan" -d '{"prompt": "What is my name?"}'`

### Note:
- The AI Agent cannot remember previous messages in the conversation.

## Introduction to conversation memory
AI models are stateless - each request is independent with no knowledge of previous interactions. To create conversational experiences, applications must manage conversation history and include it with each request.

Spring AI provides the [MessageChatMemoryAdvisor](https://docs.spring.io/spring-ai/reference/api/chat-memory.html) to handle this automatically. It intercepts requests, retrieves conversation history, and appends it to the prompt.

Spring AI offers several storage options for conversation memory:
- InMemoryChatMemoryRepository - *Development, testing or single-instance apps,  lost on restart*
- JdbcChatMemoryRepository - *Relational databases, PostgreSQL*
- CassandraChatMemoryRepository -  *High-scale distributed systems, like Apache Cassandra*
- Neo4jChatMemoryRepository - *Graph-based applications, like Neo4j*

## Updating the configuration
- Add the JDBC memory configuration and datasource
- `spring.ai.chat.memory.repository.jdbc.initialize-schema=always`  
  `spring.datasource.password=secret`  
  `spring.datasource.username=postgres`  
  `spring.datasource.url=jdbc:postgresql://localhost:5432/unicorn`
- Adding dependencies
- `spring-ai-starter-model-chat-memory-repository-jdbc`  
- `postgresql`
- Spring AI starter for JDBC-based chat memory with auto-configuration.
- PostgreSQL JDBC driver for database connectivity

## Now interact with the AI Agent again
- The AI Agent now remembers previous messages in the conversation
- `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: alan" -d '{"prompt": "My name is Alan"}'`
- `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: alan" -d '{"prompt": "What is my name"}'`
- `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: carl" -d '{"prompt": "What is my name"}'`
