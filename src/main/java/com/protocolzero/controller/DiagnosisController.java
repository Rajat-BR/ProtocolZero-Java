package com.protocolzero.controller;

import com.protocolzero.dto.DiagnosisResult;
import com.protocolzero.dto.LogInput;
import com.protocolzero.service.DiagnosisService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class DiagnosisController {

    private final DiagnosisService service;

    public DiagnosisController(DiagnosisService service) {
        this.service = service;
    }

    @GetMapping("/")
    public Map<String, String> health() {
        return Map.of("status", "ok", "message", "ProtocolZero API running");
    }

    @PostMapping("/analyze")
    public DiagnosisResult analyze(@RequestBody LogInput input) {
        return service.analyze(input.log());
    }
}
