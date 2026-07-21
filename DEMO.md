# Agent persona

Let's interact with the AI Agent:
- `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -d '{"prompt": "Hi, my name is Alan. Who are you?"}'`

## Note:
- The AI Agent provides answers, but they are generic and not specific to unicorn business domain.

## Introduction to system prompt
A system prompt defines the AI Agent's persona, behavior, and constraints. It is sent with every request and shapes how the model responds.

System prompts can:
- Define the agent's role and personality
- Set boundaries on what the agent should or shouldn't do
- Provide context about the business domain
- Specify response format and tone.
- Let's add system prompt ` You are a helpful AI assistant for Unicorn Rentals, a fictional company that rents unicorns.
        Be friendly, helpful, and concise in your responses.
        If you don't have information, say I don't know, don't think up.`

In Spring AI, the system prompt is configured via ChatClient.Builder.defaultSystem().

## Updating the code
- Uncomment system prompt.
- System prompt defines the agent persona for Unicorn Rentals
- defaultSystem() applies the prompt to all requests

## Testing the application
- uncomment ln 21 and strat application
- ``curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -d '{"prompt": "Hi, my name is Alan. Who are you?"}'``
