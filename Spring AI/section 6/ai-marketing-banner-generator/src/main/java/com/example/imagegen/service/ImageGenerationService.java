package com.example.imagegen.service;

import com.example.imagegen.entity.GeneratedAsset;
import com.example.imagegen.repository.GeneratedAssetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.image.Image;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ImageGenerationService {

    private static final Logger log = LoggerFactory.getLogger(ImageGenerationService.class);

    private static final List<String> QUALITIES = List.of("low", "medium", "high");

    private final ImageModel imageModel;
    private final GeneratedAssetRepository repository;

    @Value("${app.image.model:gpt-image-1}")
    private String defaultModel;

    @Value("${app.image.storage-dir:generated-images}")
    private String storageDir;

    public ImageGenerationService(ImageModel imageModel, GeneratedAssetRepository repository) {
        this.imageModel = imageModel;
        this.repository = repository;
    }

    // ------------------------------------------------------------------
    // Generate one marketing image with runtime options
    // ------------------------------------------------------------------
    public GeneratedAsset generate(String brand, String product, String assetType, String idea,
                                   String style, String quality, String model) {
        if (isBlank(brand) || isBlank(product) || isBlank(idea)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "brand, product and idea are required");
        }

        String type = isBlank(assetType) ? "BANNER" : assetType.trim().toUpperCase();
        int[] size = sizeFor(type);
        String imageQuality = isBlank(quality) ? "medium" : quality.trim().toLowerCase();
        if (!QUALITIES.contains(imageQuality)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quality must be one of " + QUALITIES);
        }
        String imageModelName = isBlank(model) ? defaultModel : model.trim();

        String finalPrompt = buildPrompt(brand, product, type, idea, style);

        GeneratedAsset asset = new GeneratedAsset();
        asset.setBrandName(brand);
        asset.setProductName(product);
        asset.setAssetType(type);
        asset.setUserIdea(idea);
        asset.setFinalPrompt(finalPrompt);
        asset.setModelName(imageModelName);
        asset.setQuality(imageQuality);
        asset.setSize(size[0] + "x" + size[1]);

        long start = System.nanoTime();
        try {
            // Runtime options override the defaults from application.properties
            OpenAiImageOptions options = OpenAiImageOptions.builder()
                    .model(imageModelName)
                    .quality(imageQuality)
                    .N(1)
                    .width(size[0])
                    .height(size[1])
                    .build();

            ImageResponse response = imageModel.call(new ImagePrompt(finalPrompt, options));
            Image image = response.getResult().getOutput();

            if (!isBlank(image.getB64Json())) {
                asset.setImageFile(saveImage(image.getB64Json()));
            } else if (!isBlank(image.getUrl())) {
                asset.setImageUrl(image.getUrl());
            } else {
                throw new IllegalStateException("The model returned neither image data nor an image url");
            }

            asset.setStatus("SUCCESS");
            asset.setLatencyMs((System.nanoTime() - start) / 1_000_000);
            log.info("Image SUCCESS type={} model={} size={} quality={} latencyMs={}",
                    type, imageModelName, asset.getSize(), imageQuality, asset.getLatencyMs());
            return repository.save(asset);

        } catch (Exception ex) {
            String message = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
            if (message.length() > 900) {
                message = message.substring(0, 900);
            }
            asset.setStatus("FAILED");
            asset.setErrorMessage(message);
            asset.setLatencyMs((System.nanoTime() - start) / 1_000_000);
            repository.save(asset);

            log.error("Image FAILED type={} model={} reason={}", type, imageModelName, message);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Image generation failed: " + message);
        }
    }

    public List<GeneratedAsset> list(String assetType) {
        if (isBlank(assetType)) {
            return repository.findTop20ByOrderByCreatedAtDesc();
        }
        return repository.findByAssetTypeOrderByCreatedAtDesc(assetType.trim().toUpperCase());
    }

    public GeneratedAsset get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asset " + id + " not found"));
    }

    // Reads the saved image so the controller can show it in the browser
    public byte[] loadImage(Long id) {
        GeneratedAsset asset = get(id);
        if (isBlank(asset.getImageFile())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No image file is stored for asset " + id);
        }
        try {
            return Files.readAllBytes(Paths.get(storageDir, asset.getImageFile()));
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image file is missing on disk");
        }
    }

    public Map<String, Object> statistics() {
        Double avg = repository.averageLatency();
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("totalImages", repository.count());
        map.put("successful", repository.countByStatus("SUCCESS"));
        map.put("failed", repository.countByStatus("FAILED"));
        map.put("averageLatencyMs", avg == null ? 0 : Math.round(avg));
        return map;
    }

    // The runtime options the API accepts
    public Map<String, Object> options() {
        Map<String, Object> assetTypes = new LinkedHashMap<>();
        assetTypes.put("BANNER", "1536x1024 (wide website banner)");
        assetTypes.put("SOCIAL_POST", "1024x1024 (square social media post)");
        assetTypes.put("POSTER", "1024x1536 (tall poster or story)");

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("defaultModel", defaultModel);
        map.put("assetTypes", assetTypes);
        map.put("qualities", QUALITIES);
        return map;
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------
    private int[] sizeFor(String type) {
        switch (type) {
            case "BANNER":
                return new int[]{1536, 1024};
            case "SOCIAL_POST":
                return new int[]{1024, 1024};
            case "POSTER":
                return new int[]{1024, 1536};
            default:
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "assetType must be BANNER, SOCIAL_POST or POSTER");
        }
    }

    // Turns the marketer's short idea into a complete image prompt
    private String buildPrompt(String brand, String product, String type, String idea, String style) {
        String kind;
        switch (type) {
            case "SOCIAL_POST":
                kind = "square social media post image";
                break;
            case "POSTER":
                kind = "tall vertical promotional poster";
                break;
            default:
                kind = "wide website hero banner";
        }
        StringBuilder prompt = new StringBuilder();
        prompt.append("Create a ").append(kind).append(" for the brand ").append(brand)
                .append(" promoting ").append(product).append(". ")
                .append(idea).append(". ");
        if (!isBlank(style)) {
            prompt.append("Visual style: ").append(style).append(". ");
        }
        prompt.append("Professional marketing quality, clean composition, "
                + "empty space left for a headline, no watermark.");
        return prompt.toString();
    }

    private String saveImage(String base64) throws IOException {
        Path folder = Paths.get(storageDir);
        Files.createDirectories(folder);
        String fileName = "asset-" + UUID.randomUUID() + ".png";
        Files.write(folder.resolve(fileName), Base64.getDecoder().decode(base64));
        return fileName;
    }

    private boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
