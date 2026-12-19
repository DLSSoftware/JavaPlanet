package com.example.multimodal.service;

import com.example.multimodal.entity.AnalysisRecord;
import com.example.multimodal.repository.AnalysisRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AnalysisHistoryService {

    private final AnalysisRecordRepository recordRepository;
    private final DocumentAnalysisService documentAnalysisService;

    public AnalysisHistoryService(AnalysisRecordRepository recordRepository,
                                  DocumentAnalysisService documentAnalysisService) {
        this.recordRepository = recordRepository;
        this.documentAnalysisService = documentAnalysisService;
    }

    public List<AnalysisRecord> list(String inputType) {
        if (inputType == null || inputType.isBlank()) {
            return recordRepository.findAllByOrderByIdDesc();
        }
        return recordRepository.findByInputTypeOrderByIdDesc(inputType.trim().toUpperCase());
    }

    public AnalysisRecord get(Long id) {
        return recordRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Analysis not found: " + id));
    }

    /** Follow-up question on a document or an audio recording that was analyzed earlier. */
    public String ask(Long id, String question) {
        if (question == null || question.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question must not be empty");
        }
        AnalysisRecord record = get(id);
        if (record.getExtractedText() == null || record.getExtractedText().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Follow-up questions work for documents and audio. For an image, upload it again with a new question");
        }
        return documentAnalysisService.ask(record.getExtractedText(), question.trim());
    }
}
