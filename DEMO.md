# Model Context Protocol (MCP)
The [Model Context Protocol (MCP)](https://modelcontextprotocol.io/introduction) is an open standard introduced by Anthropic that enables AI applications to connect with external tools, data sources, and services in a standardized way. It provides a universal interface for AI models to interact with the outside world.

## Updating the configuration and java code
1. Add MCP Server capabilities to an existing Java based application **(unicorn-store)**
   - Add the MCP server configuration to application.yaml:
     - `.spring.ai.mcp.server.protocol = "SSE"`
     - However, use Streamable HTTP transport for Production communication. Works better for long-running operations. Compatible with existing web frameworks like Spring WebMVC.
   - Add the Spring AI BOM to <dependencyManagement>:
     - Spring AI BOM for dependency version management
   - Add the MCP server starter to <dependencies>:
   - Creating the Tools
     - Create UnicornTools.java with Tool method to create a new unicorn and a Tool method to list all unicorns.
     - Register tools with MCP server via ToolCallbackProvider.
   - Start unicorn-store on port 8091.
     - Create a unicorn using its REST API.
     - `curl -N -X POST localhost:8091/api/unicorns -H "Content-Type: application/json" -d '{"name": "unicorn-classic-small", "age": "10", "type": "classic", "size": "small"}'`  

2. Add MCP Client capabilities to the AI Agent **(unicorn-assistant)**
   - **Before adding any MCP client capabilities to AI Assistant. Let's ask what Unicorns are available on port 8090.**
   - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -d '{"prompt" : "What unicorns are available?"}'`
   - The AI Agent cannot access the Unicorn Store data because it's not connected to the MCP server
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
     - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -d '{"prompt" : "Please create a new fancy unicorn. The name is Spring, it is 20 years old, rather small and of type "SUPER FAST"}'`
   - Test partial parameter handling:
     - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -d '{"prompt" : "Please create a new shiny unicorn. The name is AI."}'`
     - *The AI Agent might ask for missing parameters.*
     - The model recognizes parameters from their content and assigns them correctly.






   
