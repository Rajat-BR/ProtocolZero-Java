package com.protocolzero.dto;

import java.util.List;

public record DiagnosisResult(
        String failure_type,
        String root_cause,
        List<String> fixes,
        int confidence,
        String verdict,
        String validation_notes,
        int processing_time_ms
) {
}
