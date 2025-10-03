package com.mohansao.spring_ai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
public class ICSController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore; // commen


    public ICSController(ChatClient.Builder builder, VectorStore vectorStore) {
        /*this.chatClient = builder
                .defaultAdvisors()
                .build();*/
        this.chatClient = builder.build();
        this.vectorStore = vectorStore;
    }

    private String prompt = """
            you task is to answer the questions about Indian Constitution. Use the init
            section to provide accurate answers. If unsure or if the answer isn't found, 
            simply state that you don't allow the answer.
                        
            QUESTION:
            {input}
                        
            DOCUMENTS:
            {documents}
                        
            """;

    @GetMapping("/ics")
    public String icsQuestion(@RequestParam String q) {
        return chatClient
                .prompt()
                .user(q)
                .call()
                .content();
    }

    @GetMapping("/ic")
    public String simplifyIC(@RequestParam String q) {
        PromptTemplate template = new PromptTemplate(prompt);
        Map<String, Object> promptParam = new HashMap<>();
        promptParam.put("input", q);
        promptParam.put("documents", findSimilarData(q));
        return chatClient
                .prompt(template.create(promptParam))
                .call().content();
    }

    private String findSimilarData(String q) {
        List<Document> documents = vectorStore.similaritySearch(SearchRequest.builder().build());
        return documents
                .stream()
                .map(document -> document.getContentFormatter().toString())
                .collect(Collectors.joining());
    }
}
