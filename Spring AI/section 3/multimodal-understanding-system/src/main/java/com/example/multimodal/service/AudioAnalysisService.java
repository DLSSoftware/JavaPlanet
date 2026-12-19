package com.example.multimodal.service;

import com.example.multimodal.entity.AnalysisRecord;
import com.example.multimodal.repository.AnalysisRecordRepository;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Set;

/** AUDIO -> TEXT -> UNDERSTANDING: first speech-to-text (Whisper), then the chat model works on the transcript. */
@Service
public class AudioAnalysisService {

    private static final Set<String> SUPPORTED = Set.of("mp3", "wav", "m4a", "mp4", "mpeg", "mpga", "webm", "ogg", "flac");
    private static final String DEFAULT_QUESTION =
            "Summarize this recording in 5 bullet points and list any action items.";

    private final OpenAiAudioTranscriptionModel transcriptionModel;
    private final ChatClient chatClient;
    private final AnalysisRecordRepository recordRepository;

    public AudioAnalysisService(OpenAiAudioTranscriptionModel transcriptionModel,
                                ChatClient.Builder builder,
                                AnalysisRecordRepository recordRepository) {
        this.transcriptionModel = transcriptionModel;
        this.chatClient = builder
                .defaultSystem("You are an assistant that understands spoken recordings. Work only from the transcript given.")
                .build();
        this.recordRepository = recordRepository;
    }

    public AnalysisRecord analyze(MultipartFile file, String question) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please upload an audio file");
        }
        String fileName = file.getOriginalFilename() == null ? "audio" : file.getOriginalFilename();
        String extension = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase() : "";
        if (!SUPPORTED.contains(extension)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Supported audio formats: " + SUPPORTED);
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

        // step 1: speech to text
        AudioTranscriptionResponse response = transcriptionModel.call(new AudioTranscriptionPrompt(resource));
        String transcript = response.getResult().getOutput();
        if (transcript == null || transcript.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "No speech was found in the audio");
        }

        // step 2: understand the transcript
        String task = (question == null || question.isBlank()) ? DEFAULT_QUESTION : question.trim();
        String answer = chatClient.prompt()
                .messages(new UserMessage("Transcript:\n---\n" + transcript + "\n---\nTask: " + task))
                .call()
                .content();

        AnalysisRecord record = new AnalysisRecord("AUDIO", fileName, file.getContentType(), file.getSize(), task);
        record.setExtractedText(transcript);
        record.setResult(answer);
        return recordRepository.save(record);
    }
}
