package com.example.multimodal.service;

import com.example.multimodal.entity.AnalysisRecord;
import com.example.multimodal.repository.AnalysisRecordRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** DOCUMENT + TEXT: the text is read from the file in Java, then the model works on that text. */
@Service
public class DocumentAnalysisService {

    private static final int MAX_CHARS_SENT_TO_MODEL = 12000;
    private static final String DEFAULT_QUESTION =
            "Summarize this document in 5 bullet points and list the important names, dates and amounts.";

    private final ChatClient chatClient;
    private final AnalysisRecordRepository recordRepository;

    public DocumentAnalysisService(ChatClient.Builder builder, AnalysisRecordRepository recordRepository) {
        this.chatClient = builder
                .defaultSystem("You are a document understanding assistant. Answer only from the document text given. "
                        + "If the answer is not in the document, say that it is not in the document.")
                .build();
        this.recordRepository = recordRepository;
    }

    public AnalysisRecord analyze(MultipartFile file, String question) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please upload a PDF or text file");
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String text = extractText(file, name.toLowerCase());
        if (text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "No readable text found. A scanned PDF has only pictures: upload a page as an image instead");
        }
        String task = (question == null || question.isBlank()) ? DEFAULT_QUESTION : question.trim();

        AnalysisRecord record = new AnalysisRecord("DOCUMENT", name, file.getContentType(), file.getSize(), task);
        record.setExtractedText(text);
        record.setResult(ask(text, task));
        return recordRepository.save(record);
    }

    /** Also used by the follow-up question endpoint. */
    public String ask(String documentText, String question) {
        String text = documentText.length() > MAX_CHARS_SENT_TO_MODEL
                ? documentText.substring(0, MAX_CHARS_SENT_TO_MODEL)
                : documentText;

        // UserMessage is sent as plain text, so { } characters inside the document are safe
        return chatClient.prompt()
                .messages(new UserMessage("Document:\n---\n" + text + "\n---\nTask: " + question))
                .call()
                .content();
    }

    private String extractText(MultipartFile file, String lowerName) {
        try {
            if (lowerName.endsWith(".pdf")) {
                try (PDDocument document = Loader.loadPDF(file.getBytes())) {
                    return new PDFTextStripper().getText(document).trim();
                }
            }
            if (lowerName.endsWith(".txt") || lowerName.endsWith(".md") || lowerName.endsWith(".csv")) {
                return new String(file.getBytes(), StandardCharsets.UTF_8).trim();
            }
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read the file: " + e.getMessage());
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only pdf, txt, md and csv files are supported");
    }
}
