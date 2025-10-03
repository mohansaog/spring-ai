package com.mohansao.spring_ai.controller;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AudioController {
    private final OpenAiAudioTranscriptionModel openAiAudioTranscriptionModel;


    public AudioController(OpenAiAudioTranscriptionModel openAiAudioTranscriptionModel) {
        this.openAiAudioTranscriptionModel = openAiAudioTranscriptionModel;
    }

    @GetMapping("/audio-to-text")
    public String audioTranscription() {

        OpenAiAudioTranscriptionOptions options = OpenAiAudioTranscriptionOptions
                .builder()
                .language("en")
                .responseFormat(OpenAiAudioApi.TranscriptResponseFormat.TEXT)
                .temperature(0.5f)
                .build();
        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(new ClassPathResource("audio/sampleaudio.mp3", options.getClass()));
        return openAiAudioTranscriptionModel.call(prompt)
                .getResult()
                .getOutput();

    }
}
