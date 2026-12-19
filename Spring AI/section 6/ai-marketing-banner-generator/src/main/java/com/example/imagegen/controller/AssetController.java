package com.example.imagegen.controller;

import com.example.imagegen.entity.GeneratedAsset;
import com.example.imagegen.service.ImageGenerationService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final ImageGenerationService service;

    public AssetController(ImageGenerationService service) {
        this.service = service;
    }

    @PostMapping("/generate")
    public GeneratedAsset generate(@RequestBody Map<String, String> body) {
        return service.generate(
                body.get("brand"),
                body.get("product"),
                body.get("assetType"),
                body.get("idea"),
                body.get("style"),
                body.get("quality"),
                body.get("model"));
    }

    @GetMapping
    public List<GeneratedAsset> list(@RequestParam(required = false) String assetType) {
        return service.list(assetType);
    }

    @GetMapping("/{id}")
    public GeneratedAsset get(@PathVariable Long id) {
        return service.get(id);
    }

    // Open this url in the browser to see the generated picture
    @GetMapping(value = "/{id}/image", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] image(@PathVariable Long id) {
        return service.loadImage(id);
    }

    @GetMapping("/statistics")
    public Map<String, Object> statistics() {
        return service.statistics();
    }

    @GetMapping("/options")
    public Map<String, Object> options() {
        return service.options();
    }
}
