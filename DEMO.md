# Adding Spring Security (Amazon Cognito)
1. Currently, the AI Agent accepts requests from anyone. We will use [Amazon Cognito](https://aws.amazon.com/cognito/) to provide authentication, authorization, and user management. It integrates with Spring Security to protect API endpoints using OAuth 2.0 and JWT tokens.
   - The authentication flow works as follows:
     - User authenticates with Amazon Cognito and receives a JWT token
     - User sends requests to the AI Agent with the token in the Authorization header
     - Spring Security validates the token against Cognito
     - The AI Agent extracts the user identity from the token for conversation tracking
2. Add the security configuration:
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
     - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: Bearer ${TOKEN}" -d '{"prompt": "My name is Ayesha, how are you?"}'`
     - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: Bearer ${TOKEN}" -d '{"prompt": "What is my name?"}'`
     - **Using Token lets add a new unicorn and then ask for all available unicorns in the store.**
       - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: Bearer ${TOKEN}" -d '{"prompt": "I want to register another unicorn for rent"}'`
       - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: Bearer ${TOKEN}" -d '{"prompt" : "Please add a new fancy baby unicorn. The name is Luckey, it is 8 years old, rather small and of type Goat."}'`
       - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: Bearer ${TOKEN}" -d '{"prompt": "What unicorns are available in the rental store?"}'`
     - **Let's do a schedule pick of unicorn**
     - `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: Bearer ${TOKEN}" -d '{"prompt": "Great, I want to schedule a pick up for Luckey."}'`
      

    

More curls commands:
- `curl -N -X POST localhost:8090/invocations -H "Content-Type: application/json" -H "Authorization: Bearer ${TOKEN}"  -d '{"prompt" : "List all Unicorns in a table"}'`
- `curl -N -X GET localhost:8090/load` 
- `curl -N -X POST localhost:8091/api/unicorns -H "Content-Type: application/json" -d '{"name": "unicorn-classic-small", "age": "10", "type": "classic", "size": "small"}'`







   
