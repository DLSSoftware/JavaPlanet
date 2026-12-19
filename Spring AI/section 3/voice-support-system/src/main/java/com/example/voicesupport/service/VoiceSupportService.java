package com.example.voicesupport.service;

import com.example.voicesupport.entity.AudioFile;
import com.example.voicesupport.entity.VoiceInteraction;
import com.example.voicesupport.repository.AudioFileRepository;
import com.example.voicesupport.repository.VoiceInteractionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

/**
 * The full voice pipeline:
 * customer recording -> speech to text -> AI answer -> text to speech -> saved in MySQL.
 */
@Service
public class VoiceSupportService {

    private final TranscriptionService transcriptionService;
    private final SupportAssistantService assistantService;
    private final SpeechService speechService;
    private final VoiceInteractionRepository interactionRepository;
    private final AudioFileRepository audioFileRepository;

    public VoiceSupportService(TranscriptionService transcriptionService,
                               SupportAssistantService assistantService,
                               SpeechService speechService,
                               VoiceInteractionRepository interactionRepository,
                               AudioFileRepository audioFileRepository) {
        this.transcriptionService = transcriptionService;
        this.assistantService = assistantService;
        this.speechService = speechService;
        this.interactionRepository = interactionRepository;
        this.audioFileRepository = audioFileRepository;
    }

    public VoiceInteraction handleCall(String customerId, MultipartFile recording) {
        if (customerId == null || customerId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId is required");
        }
        String id = customerId.trim();

        String transcript = transcriptionService.transcribe(recording);   // 1. speech to text
        String reply = assistantService.reply(id, transcript);            // 2. AI answer
        byte[] replyAudio = speechService.speak(reply);                   // 3. text to speech

        VoiceInteraction interaction = interactionRepository.save(new VoiceInteraction(id, transcript, reply));
        try {
            audioFileRepository.save(new AudioFile(interaction.getId(), "QUESTION",
                    recording.getOriginalFilename(), recording.getContentType(), recording.getBytes()));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the recording");
        }
        audioFileRepository.save(new AudioFile(interaction.getId(), "REPLY",
                "reply-" + interaction.getId() + ".mp3", "audio/mpeg", replyAudio));
        return interaction;
    }

    public AudioFile getAudio(Long interactionId, String kind) {
        return audioFileRepository.findByInteractionIdAndKind(interactionId, kind)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Audio not found for interaction " + interactionId));
    }

    public VoiceInteraction get(Long id) {
        return interactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Interaction not found: " + id));
    }

    public List<VoiceInteraction> list(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return interactionRepository.findAllByOrderByIdDesc();
        }
        return interactionRepository.findByCustomerIdOrderByIdDesc(customerId.trim());
    }
}
