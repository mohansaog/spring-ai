package com.mohansao.spring_ai.controller;

import com.mohansao.spring_ai.model.Achievement;
import com.mohansao.spring_ai.model.Player;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

@RestController
public class PlayerController {

    private final ChatClient chatClient;

    public PlayerController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    //api that give player name
    //http://localhost:8081/player?name=...
    // In this API we will get the data as json format as response
    @GetMapping("/player")
    public List<Player> getPlayerAchievement(@RequestParam String name) {
        BeanOutputConverter<List<Player>> converter =
                new BeanOutputConverter<List<Player>>(new ParameterizedTypeReference<List<Player>>() {
                });
        String messsage = """
                Generate a list of career achievements for sportsperson {sports}.\s
                Include the Player as the key and achievement as the value for it
                {format}
                """;

        PromptTemplate template = new PromptTemplate(messsage);
        Prompt prompt = template.create(Map.of("sports", name,
                "format", converter.getFormat()));
//        ChatResponse response = chatClient
//                .prompt(prompt)
//                .call()
//                .chatResponse();
//        return response.getResult().getOutput().getText();
        Generation result = chatClient
                .prompt(prompt)
                .call()
                .chatResponse()
                .getResult();
        return converter.convert((result.getOutput().getText()));
    }

    // http://localhost:8081/player?name=sachin tendulakar
    // it will give the list of achievement of sachine tendulakar only
    @GetMapping("/achievement/player")
    public List<Achievement> getAchievement(@RequestParam String name) {
        String message = """
                Provide a List of Achievement for {players}
                """;
        PromptTemplate template = new PromptTemplate(message);
        Prompt prompt = template.create(Map.of("player", name));
        return chatClient.prompt(prompt)
                .call()
                .entity(new ParameterizedTypeReference<List<Achievement>>() {
                });
    }
}
