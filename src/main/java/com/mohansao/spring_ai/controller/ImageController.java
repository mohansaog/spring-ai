package com.mohansao.spring_ai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ImageController {

    private final ChatModel chatModel;
    private final ImageModel imageModel;

    public ImageController(ChatModel chatModel, ImageModel imageModel) {
        this.chatModel = chatModel;
        this.imageModel = imageModel;
    }

    // http://localhost:8081/image-to-text
    // this api take the images and read by chat gpt and given description everything what is actually images are there
    @GetMapping("/image-to-text")
    public String describeImage() {
        String response = ChatClient.create(chatModel)
                .prompt()
                .user(userSpec -> userSpec.text("Explain what you see in this image") // this text is important to explain the images
                        .media(MimeTypeUtils.IMAGE_JPEG,
                                new ClassPathResource("images/horse.jpg")))
                .call()
                .content();
        return response;
    }

    // http://localhost:8081/prompt/trigress playing football
    // It will generate images base on inputs
    @GetMapping("/image/{prompt}")
    public String generateImage(@PathVariable String prompt) {
        ImageResponse response = imageModel.call(
                new ImagePrompt(prompt, OpenAiImageOptions
                        .builder()
                        .N(1)
                        .width(1024)
                        .height(1024)
                        .quality("hd")
                        .build())
        );
        return response.getResult().getOutput().getUrl();
    }
}
