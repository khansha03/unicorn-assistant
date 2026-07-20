package com.example.unicorn_assistant.controller;

import com.example.unicorn_assistant.model.InvocationRequest;
import com.example.unicorn_assistant.service.ChatService;
import org.apache.http.protocol.HTTP;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@CrossOrigin(origins = "*")
public class InvocationController {

    private final ChatService chatService;

    public InvocationController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping(value = "invocations", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> handleInvocation(
            @RequestBody InvocationRequest invocationRequest,
            @AuthenticationPrincipal Jwt jwt){
        if (jwt == null) {
            chatService.chat(invocationRequest.prompt(), "default");
        }
        String visitorId = jwt.getSubject().replace("-", "").substring(0, 25);
        String sessionId = jwt.getClaim("auth_time").toString();

        return chatService.chat(invocationRequest.prompt(), visitorId + ":" + sessionId);
    }

    @GetMapping(value = "load", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> loadDocument(){
        chatService.loadDocument();
        return ResponseEntity.ok("Successfully loaded to vector store");
    }
}
