# Model Context Protocol (MCP)
The [Model Context Protocol (MCP)](https://modelcontextprotocol.io/introduction) is an open standard introduced by Anthropic that enables AI applications to connect with external tools, data sources, and services in a standardized way. It provides a universal interface for AI models to interact with the outside world.

## In this module we will:
1. Add MCP Server capabilities to an existing Java based application **(unicorn-store)**
   - Add the MCP server configuration to application.yaml:
     - `.spring.ai.mcp.server.protocol = "SSE"`
     - However, use Streamable HTTP transport for Production communication. Works better for long-running operations. Compatible with existing web frameworks like Spring WebMVC.
   - Add the Spring AI BOM to <dependencyManagement>:
     - Spring AI BOM for dependency version management
   - Add the MCP server starter to <dependencies>:
   - Creating the Tools
     - Create UnicornTools.java
     - Register tools with MCP server via ToolCallbackProvider.
     - Add a Tool method to create a new unicorn and a Tool method to list all unicorns.
   - Start unicorn-store on port 8091.
     - Create a unicorn using its REST API.
     - `curl -N -X POST localhost:8091/api/unicorns -H "Content-Type: application/json" -d '{"name": "unicorn-classic-small", "age": "10", "type": "classic", "size": "small"}'`  

2. Add MCP Client capabilities to the AI Agent **(unicorn-assistant)**
   - **Before adding any MCP client capabilities to AI Assistant. Let's ask what Unicorns are available on port 8090.**
   - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -d '{"prompt" : "What unicorns are available?", "username": "user1"}'`
   - The AI Agent cannot access the Unicorn Store data because it's not connected to the MCP server
   - **Now checkout MCP branch.**
     - Add [Spring AI MCP Client starter](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-client-boot-starter-docs.html) dependency. This will also provide auto configuration of MCP Client capabilities.
     - Management of multiple client instances.
     - Support for multiple named transports (STDIO, Http/SSE and Streamable HTTP)
   - Add the MCP client configuration:
     - By `spring.ai.mcp.client.toolcallback.enabled=true`
   - Update ChatService.java to register MCP tools:
   - Update the constructor to inject ToolCallbackProvider and register it:
   - **Now interact with the AI Agent again:**
   - The AI Agent now retrieves unicorn data from the MCP server.
   - Let's create a new unicorn via the AI Agent:
     - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -d '{"prompt" : "Please create a new fancy unicorn. The name is Spring, it is 20 years old, rather small and of type "SUPER FAST", "username": "user1"}'`
   - Test partial parameter handling:
     - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -d '{"prompt" : "Please create a new shiny unicorn. The name is AI.", "username": "user1"}'`
     - *The AI Agent might ask for missing parameters.*
     - The model recognizes parameters from their content and assigns them correctly.


# Adding Spring Security (Amazon Cognito)
1. Currently, the AI Agent accepts requests from anyone. We will use [Amazon Cognito](https://aws.amazon.com/cognito/) to provide authentication, authorization, and user management. It integrates with Spring Security to protect API endpoints using OAuth 2.0 and JWT tokens.
   - The authentication flow works as follows:
     - User authenticates with Amazon Cognito and receives a JWT token
     - User sends requests to the AI Agent with the token in the Authorization header
     - Spring Security validates the token against Cognito
     - The AI Agent extracts the user identity from the token for conversation tracking
2. **Checkout security branch**
    - Add the security configuration:
      - By adding spring.security.oauth2.resourceserver.jwt.issuer-uri=${COGNITO_ISSUER_URI:}
      - Cognito issuer URI for JWT validation (empty disables security for local development)
        - When COGNITO_ISSUER_URI is set: Spring Security requires valid JWT for /invocations
        - When COGNITO_ISSUER_URI is empty: Spring Security permits all requests (local development)
      - Add Spring Security OAuth2 Resource Server dependency *spring-boot-starter-oauth2-resource-server*
      - Add a new SecurityConfig.java
      - Update InvocationController.java:
    - Test without token (should fail with 401):
      - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -d '{"prompt" : "Hello"}'`
    - **Now obtain a JWT token and test authenticated requests:**
      - `export IDE_PASSWORD=testUser01`
      - `USER_POOL_ID=$(aws cognito-idp list-user-pools --max-results 60 --no-cli-pager --query "UserPools[?Name=='unicorn-agent-user-pool'].Id | [0]" --output text)`
      - `CLIENT_ID=$(aws cognito-idp list-user-pool-clients --user-pool-id "${USER_POOL_ID}" --no-cli-pager --query "UserPoolClients[?ClientName=='unicorn-agent-client'].ClientId | [0]" --output text)`
      - `TOKEN=$(aws cognito-idp initiate-auth --client-id ${CLIENT_ID} --auth-flow USER_PASSWORD_AUTH --auth-parameters USERNAME=ayesha,PASSWORD=${IDE_PASSWORD} --region ${AWS_REGION} --no-cli-pager --query 'AuthenticationResult.IdToken' --output text)`
      -  `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: Bearer ${TOKEN}" -d '{"prompt": "My name is Ayesha, how are you?"}'`
    - **Using Token find all available unicorns in the store.**
      - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: Bearer ${TOKEN}" -d '{"prompt": "What unicorns are available in the rental store?"}'`
    - **Do a schedule pick of a unicorn**
      - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: Bearer ${TOKEN}" -d '{"prompt": "Great, I want to schedule a pick up for Princess Cupcake."}'`
      

    

More curls commands:
- `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: Bearer ${TOKEN}"  -d '{"prompt" : "List all Unicorns in a table"}'`
- `curl -N -X GET localhost:8090/load` 
- `curl -N -X POST localhost:8091/api/unicorns -H "Content-Type: application/json" -d '{"name": "unicorn-classic-small", "age": "10", "type": "classic", "size": "small"}'`







   
