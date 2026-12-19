package com.example.university;

import java.io.File;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class UniversityAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(UniversityAssistantApplication.class, args);
    }

    // Vector store for the embeddings of syllabus and regulation chunks. Reloaded from file on startup.
    @Bean
    public SimpleVectorStore vectorStore(EmbeddingModel embeddingModel,
                                         @Value("${app.vector-store-file}") String path) {
        SimpleVectorStore store = SimpleVectorStore.builder(embeddingModel).build();
        File file = new File(path);
        if (file.exists()) {
            store.load(file);
        }
        return store;
    }
}
