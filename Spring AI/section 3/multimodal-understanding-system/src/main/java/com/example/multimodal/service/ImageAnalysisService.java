package com.example.multimodal.service;

import com.example.multimodal.entity.AnalysisRecord;
import com.example.multimodal.repository.AnalysisRecordRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Map;

/** IMAGE + TEXT: the image and the question travel together in one user message. */
@Service
public class ImageAnalysisService {

    private static final String DEFAULT_QUESTION =
            "Describe this image in detail. If it contains text, such as an invoice, receipt, form or ID card, "
                    + "extract the text and the key fields as a list.";

    private static final Map<String, String> EXTENSION_TO_MIME = Map.of(
            "png", "image/png", "jpg", "image/jpeg", "jpeg", "image/jpeg",
            "gif", "image/gif", "webp", "image/webp");

    private final ChatClient chatClient;
    private final AnalysisRecordRepository recordRepository;

    public ImageAnalysisService(ChatClient.Builder builder, AnalysisRecordRepository recordRepository) {
        this.chatClient = builder
                .defaultSystem("You are an image understanding assistant. Be accurate and do not guess text that is not readable.")
                .build();
        this.recordRepository = recordRepository;
    }

    public AnalysisRecord analyze(MultipartFile file, String question) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please upload an image file");
        }
        MimeType mimeType = MimeType.valueOf(resolveMimeType(file));
        String task = (question == null || question.isBlank()) ? DEFAULT_QUESTION : question.trim();

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read the uploaded file");
        }

        // text + image in the same message
        String answer = chatClient.prompt()
                .user(u -> u.text(task).media(mimeType, new ByteArrayResource(bytes)))
                .call()
                .content();

        AnalysisRecord record = new AnalysisRecord("IMAGE", file.getOriginalFilename(),
                mimeType.toString(), file.getSize(), task);
        record.setResult(answer);
        return recordRepository.save(record);
    }

    private String resolveMimeType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType != null && contentType.startsWith("image/")) {
            return contentType;
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        String extension = name.contains(".") ? name.substring(name.lastIndexOf('.') + 1) : "";
        String mime = EXTENSION_TO_MIME.get(extension);
        if (mime == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only png, jpg, jpeg, gif and webp images are supported");
        }
        return mime;
    }
}
