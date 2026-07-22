# Knowledge Base (RAG)

Let's interact with the AI Agent:
- `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -d '{"prompt": "Do you have a rental location in Hong Kong?"}'`
- The AI Agent doesn't have access to business-specific knowledge and relies only on its training data.
- Stop the application


## Introduction to RAG
[Retrieval-Augmented Generation (RAG)](https://aws.amazon.com/what-is/retrieval-augmented-generation/) enhances AI models by grounding responses in external data sources. Instead of relying solely on training data, the model retrieves relevant information from a knowledge base before generating responses.

The RAG flow works as follows:

1. Documents are split into chunks and converted to vector [embeddings](https://aws.amazon.com/what-is/embeddings-in-machine-learning/)
2. Embeddings are stored in a [vector database](https://aws.amazon.com/what-is/vector-databases/)
3. When a user asks a question, it's converted to an embedding
4. Similar document chunks are retrieved via similarity search
5. Retrieved chunks are added to the prompt as context
6. The model generates a response grounded in the retrieved information

Spring AI provides the [QuestionAnswerAdvisor](https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html) to handle this automatically. It intercepts requests, performs similarity search, and augments the prompt with relevant context.

For vector storage, Spring AI supports [multiple backends](https://docs.spring.io/spring-ai/reference/api/vectordbs.html)
- PgVectorStore (PostgreSQL with pgvector extension)
- OpenSearchVectorStore (Amazon OpenSearch)
- RedisVectorStore

## Updating the configuration and code
- Add the RAG configuration in properties.
- Configure Amazon Titan as the embedding model for converting text to vectors. [Amazon Titan Model](https://docs.aws.amazon.com/bedrock/latest/userguide/titan-embedding-models.html)
- Update ChatService.java to add RAG support
- Add a document loading endpoint to InvocationController

## Load business specific knowledge into the vector store:
- `curl -X POST localhost:8090/load -H "Content-Type: text/plain" -d "Unicorn rentals have rental locations in Seoul, Tokyo, Singapore, Hong Kong, Paris, Barcelona, St. Louis, San Francisco and London."`
