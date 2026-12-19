package com.example.voicesupport.service;

import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * TEXT TO SPEECH: turns text into mp3 bytes.
 * Model, voice, format and speed come from application.properties.
 */
@Service
public class SpeechService {

    private static final int MAX_CHARACTERS = 4000;   // the speech API accepts up to 4096

    private final OpenAiAudioSpeechModel speechModel;

    public SpeechService(OpenAiAudioSpeechModel speechModel) {
        this.speechModel = speechModel;
    }

    public byte[] speak(String text) {
        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Text must not be empty");
        }
        String limited = text.length() > MAX_CHARACTERS ? text.substring(0, MAX_CHARACTERS) : text;
        return speechModel.call(limited);
    }
}
