package com.example.voicesupport.controller;

import com.example.voicesupport.entity.AudioFile;
import com.example.voicesupport.entity.CustomerOrder;
import com.example.voicesupport.entity.FaqEntry;
import com.example.voicesupport.entity.VoiceInteraction;
import com.example.voicesupport.service.SpeechService;
import com.example.voicesupport.service.SupportAssistantService;
import com.example.voicesupport.service.SupportDataService;
import com.example.voicesupport.service.TranscriptionService;
import com.example.voicesupport.service.VoiceSupportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class VoiceSupportController {

    public record SpeakRequest(String text) {
    }

    public record TextSupportRequest(String customerId, String message) {
    }

    public record FaqRequest(String topic, String answer) {
    }

    private final TranscriptionService transcriptionService;
    private final SpeechService speechService;
    private final SupportAssistantService assistantService;
    private final VoiceSupportService voiceSupportService;
    private final SupportDataService supportDataService;

    public VoiceSupportController(TranscriptionService transcriptionService,
                                  SpeechService speechService,
                                  SupportAssistantService assistantService,
                                  VoiceSupportService voiceSupportService,
                                  SupportDataService supportDataService) {
        this.transcriptionService = transcriptionService;
        this.speechService = speechService;
        this.assistantService = assistantService;
        this.voiceSupportService = voiceSupportService;
        this.supportDataService = supportDataService;
    }

    // ---------- 1. speech to text only (form-data: file) ----------

    @PostMapping("/audio/transcribe")
    public Map<String, String> transcribe(@RequestParam("file") MultipartFile file) {
        return Map.of("fileName", String.valueOf(file.getOriginalFilename()),
                "transcript", transcriptionService.transcribe(file));
    }

    // ---------- 2. text to speech only (JSON body, returns an mp3 file) ----------

    @PostMapping("/audio/speak")
    public ResponseEntity<byte[]> speak(@RequestBody SpeakRequest request) {
        byte[] audio = speechService.speak(request.text());
        return audioResponse(audio, "audio/mpeg", "speech.mp3");
    }

    // ---------- 3. the complete voice support call (form-data: file, customerId) ----------

    @PostMapping("/voice/support")
    public Map<String, Object> voiceSupport(@RequestParam("file") MultipartFile file,
                                            @RequestParam("customerId") String customerId) {
        VoiceInteraction interaction = voiceSupportService.handleCall(customerId, file);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("interactionId", interaction.getId());
        body.put("customerId", interaction.getCustomerId());
        body.put("transcript", interaction.getTranscript());
        body.put("reply", interaction.getReply());
        body.put("replyAudioUrl", "/api/voice/" + interaction.getId() + "/reply-audio");
        body.put("questionAudioUrl", "/api/voice/" + interaction.getId() + "/question-audio");
        return body;
    }

    @GetMapping("/voice/{id}/reply-audio")
    public ResponseEntity<byte[]> replyAudio(@PathVariable Long id) {
        AudioFile audio = voiceSupportService.getAudio(id, "REPLY");
        return audioResponse(audio.getData(), audio.getContentType(), audio.getFileName());
    }

    @GetMapping("/voice/{id}/question-audio")
    public ResponseEntity<byte[]> questionAudio(@PathVariable Long id) {
        AudioFile audio = voiceSupportService.getAudio(id, "QUESTION");
        return audioResponse(audio.getData(), audio.getContentType(), audio.getFileName());
    }

    @GetMapping("/voice/interactions")
    public List<VoiceInteraction> interactions(@RequestParam(required = false) String customerId) {
        return voiceSupportService.list(customerId);
    }

    @GetMapping("/voice/{id}")
    public VoiceInteraction interaction(@PathVariable Long id) {
        return voiceSupportService.get(id);
    }

    // ---------- 4. same assistant over text (handy for testing without audio) ----------

    @PostMapping("/support/text")
    public Map<String, String> textSupport(@RequestBody TextSupportRequest request) {
        String reply = assistantService.reply(request.customerId(), request.message());
        return Map.of("customerId", request.customerId(), "message", request.message(), "reply", reply);
    }

    // ---------- support data ----------

    @GetMapping("/faqs")
    public List<FaqEntry> faqs() {
        return supportDataService.faqs();
    }

    @PostMapping("/faqs")
    public FaqEntry addFaq(@RequestBody FaqRequest request) {
        return supportDataService.addFaq(request.topic(), request.answer());
    }

    @GetMapping("/orders/{customerId}")
    public List<CustomerOrder> orders(@PathVariable String customerId) {
        return supportDataService.orders(customerId);
    }

    private ResponseEntity<byte[]> audioResponse(byte[] data, String contentType, String fileName) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType == null ? "audio/mpeg" : contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .body(data);
    }
}
