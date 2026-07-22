# Knowledge Base (RAG)

Let's interact with the AI Agent:
- `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -d '{"prompt": "What is the weather tomorrow in Hong Kong?"}'`
- The AI Agent cannot access real-time information like weather or current date.
- Stop the application


## Introduction to tool calling
[Tool calling](https://docs.spring.io/spring-ai/reference/api/tools.html) (also known as function calling) allows AI models to interact with external APIs and services. Instead of relying solely on training data, the model can invoke tools to retrieve current information or perform actions.

Tool calling can be used for like:
- Retrieving real-time data (weather, stock prices, database queries)
- Performing actions (sending emails, creating records, triggering workflows)
- Accessing external systems (APIs, file systems, web services)

The flow works as follows:
1. User sends a prompt to the AI Agent
2. The model analyzes the prompt and decides which tools to call
3. The model generates tool call requests with parameters
4. Spring AI executes the tools and returns results
5. The model uses the results to generate the final response
   
Spring AI provides the [@Tool](https://docs.spring.io/spring-ai/reference/api/tools.html#_declarative_specification_tool) annotation to define tools. The description helps the model understand when to use each tool.

## Creating the tools in Java code.
- Create DateTimeTools.java
- Create WeatherTools.java
- Register tools with the ChatClient

## Test with Tools
- `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -d '{"prompt": "What is the weather tomorrow in Hong Kong?"}'`

