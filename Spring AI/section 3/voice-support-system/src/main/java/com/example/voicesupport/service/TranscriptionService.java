package com.example.voicesupport.service;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Set;

/** SPEECH TO TEXT: sends the recording to the transcription model (Whisper) and returns the text. */
@Service
public class TranscriptionService {

    private static final Set<String> SUPPORTED = Set.of("mp3", "wav", "m4a", "mp4", "mpeg", "mpga", "webm", "ogg", "flac");

    private final OpenAiAudioTranscriptionModel transcriptionModel;

    public TranscriptionService(OpenAiAudioTranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    public String transcribe(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please upload an audio file");
        }
        String fileName = file.getOriginalFilename() == null ? "audio" : file.getOriginalFilename();
        String extension = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase() : "";
        if (!SUPPORTED.contains(extension)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Supported audio formats: " + SUPPORTED);
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read the uploaded file");
        }

        // the file name must be kept, because the API detects the audio format from it
        Resource resource = new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return fileName;
            }
        };

        AudioTranscriptionResponse response = transcriptionModel.call(new AudioTranscriptionPrompt(resource));
        String text = response.getResult().getOutput();
        if (text == null || text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "No speech was found in the audio");
        }
        return text.trim();
    }
}
