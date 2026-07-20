# Introduction to Spring AI
[Spring AI](https://spring.io/projects/spring-ai) is an application framework for AI engineering. Its core purpose is connecting your enterprise data and APIs with AI models.

## Key features:
- Portable API across AI providers (Amazon Bedrock, OpenAI, Anthropic, Google, Ollama) with both synchronous and streaming support
- Structured outputs mapping AI responses to POJOs
- Tools/Function calling for real-time data access
- Advisors API encapsulating recurring GenAI patterns like memory and RAG
- Vector store integration for semantic search
- Observability for AI operations
- Spring Boot auto-configuration and starters

Spring AI applies Spring ecosystem design principles - portability, modular design, and POJOs as building blocks - to the AI domain.

Spring AI handles the complexity of AI model integration, letting you focus on building application logic.

1. Using [Spring Initializr](https://start.spring.io/) and pull in required dependencies:
   - javaVersion=25
   - bootVersion=4.1.0
   - dependencies=spring-ai-bedrock-converse,web,webflux,actuator *spring-ai-bedrock-converse for Amazon Bedrock, web for REST API, webflux for streaming, actuator for health checks and metrics*
   - look at project structure


## Introduction to Amazon Bedrock
[Amazon Bedrock](https://docs.aws.amazon.com/bedrock/latest/userguide/what-is-bedrock.html) is a fully managed service that provides secure, enterprise-grade access to high-performing foundation models from leading AI companies, enabling you to build and scale generative AI applications.
- Bedrock supports 100+ foundation models from industry-leading providers, including Amazon, Anthropic, DeepSeek, Moonshot AI, MiniMax, and OpenAI.
- Access to foundation models from Anthropic, Meta, Mistral AI, and others
- A unified API for seamless integration
- Serverless architecture with no infrastructure management

## Introduction to ChatClient - Spring AI
The [ChatClient](https://docs.spring.io/spring-ai/reference/api/chatclient.html) interface is the main entry point for interacting with AI models in Spring AI. It provides:
- Unified API to switch between AI providers without code changes
- Support for both synchronous and streaming responses
- Fluent builder pattern for configuring prompts, system messages, and advisors

### Key methods:
- call() - Sends a prompt and waits for the complete response.
- stream() - Sends a prompt and returns tokens as they arrive (faster perceived response time).
- The ChatClient.Builder is auto-configured by Spring AI based on your application.properties settings.

## Configuring Amazon Bedrock
1. Add the configuration:
   - spring.ai.bedrock.converse.chat.model=global.anthropic.claude-sonnet-4-5-20250929-v1:0
   - [Anthropic — Claude Sonnet 4](https://docs.aws.amazon.com/bedrock/latest/userguide/model-card-anthropic-claude-sonnet-4.html) for cross-region inference.
2. Creating the ChatService
   - ChatClient is the main interface for AI model interaction
   - Spring AI auto-configures ChatClient.Builder with Bedrock settings
   - stream().content() enables streaming responses
3. Adding the REST API
   - POST endpoint at /invocations returning plain text
   - REST controller with CORS enabled *don't do this for production*
   

## Test with REST API (in a new terminal):
- `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -d '{"prompt": "Write a short story about unicorns"}'`
