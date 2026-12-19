package com.example.resumeextractor.service;

import com.example.resumeextractor.entity.ResumeProfile;
import com.example.resumeextractor.repository.ResumeProfileRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ResumeService {

    private static final String SYSTEM_PROMPT =
            "You are a precise resume parser. Use only information present in the resume. "
                    + "Never invent values. Use null for anything that is missing.";

    // The structure we want the AI to return (Spring AI turns this class into a JSON schema)
    public record ExtractedResume(String fullName,
                                  String email,
                                  String phone,
                                  String currentRole,
                                  Integer totalExperienceYears,
                                  List<String> skills,
                                  List<String> education) {}

    private final ChatClient chatClient;
    private final ResumeProfileRepository repository;

    public ResumeService(ChatClient.Builder builder, ResumeProfileRepository repository) {
        this.chatClient = builder.defaultSystem(SYSTEM_PROMPT).build();
        this.repository = repository;
    }

    // 1. Bean output: JSON -> Java object, then saved to MySQL
    public ResumeProfile extractAndSave(String resumeText) {
        ExtractedResume data = chatClient.prompt()
                .user(u -> u.text("Extract the candidate details from this resume:\n{resume}")
                        .param("resume", resumeText))
                .call()
                .entity(ExtractedResume.class);

        ResumeProfile profile = new ResumeProfile();
        profile.setFullName(data.fullName());
        profile.setEmail(data.email());
        profile.setPhone(data.phone());
        profile.setCurrentRole(data.currentRole());
        profile.setTotalExperienceYears(data.totalExperienceYears());
        profile.setSkills(data.skills() == null ? null : String.join(", ", data.skills()));
        profile.setEducation(data.education() == null ? null : String.join("; ", data.education()));
        profile.setRawText(resumeText);
        return repository.save(profile);
    }

    // 2. List output: JSON array -> List<String>
    public List<String> extractSkills(String resumeText) {
        return chatClient.prompt()
                .user(u -> u.text("List every technical skill mentioned in this resume:\n{resume}")
                        .param("resume", resumeText))
                .call()
                .entity(new ParameterizedTypeReference<List<String>>() {});
    }

    // 3. Map output: free-form JSON object -> Map
    public Map<String, Object> summarize(String resumeText) {
        return chatClient.prompt()
                .user(u -> u.text("Return a JSON object with the keys headline (one line), "
                                + "strengths (list of 3 items) and suitableRoles (list) for this resume:\n{resume}")
                        .param("resume", resumeText))
                .call()
                .entity(new ParameterizedTypeReference<Map<String, Object>>() {});
    }

    public List<ResumeProfile> getAll() {
        return repository.findAll();
    }

    public ResumeProfile getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Resume not found: " + id));
    }

    public List<ResumeProfile> searchBySkill(String skill) {
        return repository.findBySkillsContainingIgnoreCase(skill);
    }
}
