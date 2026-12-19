package com.example.gatewayservice.controller;

import com.example.gatewayservice.service.GatewaySimulatorService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/gateway")
public class GatewayController {

    private final GatewaySimulatorService simulatorService;

    public GatewayController(GatewaySimulatorService simulatorService) {
        this.simulatorService = simulatorService;
    }

    // POST /api/gateway/charge
    @PostMapping("/charge")
    public Map<String, Object> charge(@RequestBody Map<String, Object> request) {
        return simulatorService.charge(request);
    }

    // POST /api/gateway/mode?mode=FAIL   (NORMAL | FAIL | SLOW | FLAKY)
    @PostMapping("/mode")
    public Map<String, Object> setMode(@RequestParam String mode) {
        simulatorService.setMode(mode);
        return simulatorService.getStatus();
    }

    // GET /api/gateway/status
    @GetMapping("/status")
    public Map<String, Object> getStatus() {
        return simulatorService.getStatus();
    }

    // POST /api/gateway/reset   (back to NORMAL, counter 0)
    @PostMapping("/reset")
    public Map<String, Object> reset() {
        simulatorService.reset();
        return simulatorService.getStatus();
    }
}
