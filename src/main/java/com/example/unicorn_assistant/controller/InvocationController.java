package com.example.unicorn_assistant.controller;

import com.example.unicorn_assistant.model.InvocationRequest;
import com.example.unicorn_assistant.service.ChatService;
import org.springframework.http.MediaType;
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
            @RequestHeader(value = "Authorization", required = false) String auth) {

        String username = auth != null ? auth : "default";
        return chatService.chat(invocationRequest.prompt(), username);

    }
}
