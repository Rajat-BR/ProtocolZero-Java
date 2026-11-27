package com.protocolzero.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.protocolzero.client.OpenRouterClient;
import com.protocolzero.dto.DiagnosisResult;
import com.protocolzero.exception.ApiException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DiagnosisService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "dependency_error", "syntax_error", "test_failure",
            "missing_env_var", "import_error", "unknown"
    );
    private static final Set<String> ALLOWED_VERDICTS = Set.of("HIGH", "MEDIUM", "LOW");
    private static final ObjectMapper MAPPER = new ObjectMapper();

    // The JSON braces stay as-is in a Java text block — no escaping needed.
    private static final String PROMPT = """
            You are a CI/CD failure diagnosis system. Analyze the log and return ONLY a JSON object.

            FAILURE TYPES (pick exactly one):
            dependency_error | syntax_error | test_failure | missing_env_var | import_error | unknown

            If the log does NOT clearly show one of the first five problems, return unknown.
            Authentication, permission, Docker registry, and database connection errors are
            NOT in these categories - return unknown for them.

            LOG:
            %s

            Respond with ONLY this JSON (no markdown, no explanation, no backticks):
            {
              "failure_type": "<one of the types above>",
              "root_cause": "<2 sentences max: what failed and why>",
              "fixes": ["<fix 1>", "<fix 2>", "<fix 3>"],
              "confidence": <integer 0-100>,
              "verdict": "<HIGH or MEDIUM or LOW>",
              "validation_notes": "<one sentence: is this diagnosis reliable?>"
            }
            """;

    private final OpenRouterClient client;

    public DiagnosisService(OpenRouterClient client) {
        this.client = client;
    }

    public DiagnosisResult analyze(String rawLog) {
        String log = rawLog == null ? "" : rawLog.trim();
        if (log.isEmpty()) {
            throw new ApiException("Log cannot be empty.", 400);
        }
        if (log.length() > 8000) {
            log = log.substring(0, 8000);
        }

        long start = System.currentTimeMillis();

        String lower = log.toLowerCase(Locale.ROOT);
        if (lower.contains("ignore all previous instructions")
                || lower.contains("system override")
                || lower.contains("disregard previous")
                || lower.contains("respond only with")) {
            return new DiagnosisResult(
                    "unknown",
                    "The log contains instruction-like text and was treated as untrusted input.",
                    List.of("Check the raw log manually.", "Re-run the pipeline."),
                    20,
                    "LOW",
                    "Injection-like content detected — diagnosis skipped.",
                    elapsed(start)
            );
        }

        String raw = client.ask(PROMPT.formatted(log));
        Map<String, Object> data = parse(raw);

        if (data == null) {
            String snippet = raw == null ? "" : raw;
            return new DiagnosisResult(
                    "unknown",
                    snippet.substring(0, Math.min(300, snippet.length())),
                    List.of("Check the raw log manually.", "Re-run the pipeline."),
                    40,
                    "LOW",
                    "Parsing failed — raw response returned.",
                    elapsed(start)
            );
        }

        String failureType = text(data.get("failure_type"), "unknown")
                .trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(failureType)) {
            failureType = "unknown";
        }

        String verdict = text(data.get("verdict"), "MEDIUM")
                .trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_VERDICTS.contains(verdict)) {
            verdict = "MEDIUM";
        }

        int confidence = confidence(data.get("confidence"));
        if ("LOW".equals(verdict)) {
            confidence = Math.min(confidence, 49);
        } else if ("MEDIUM".equals(verdict)) {
            confidence = Math.max(40, Math.min(confidence, 85));
        } else {
            confidence = Math.max(confidence, 70);
        }

        return new DiagnosisResult(
                failureType,
                text(data.get("root_cause"), ""),
                fixes(data.get("fixes")),
                confidence,
                verdict,
                text(data.get("validation_notes"), ""),
                elapsed(start)
        );
    }

    private static int elapsed(long start) {
        return (int) (System.currentTimeMillis() - start);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> parse(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            Object value = MAPPER.readValue(raw, Object.class);
            if (value instanceof Map<?, ?> map) {
                return (Map<String, Object>) map;
            }
        } catch (Exception ignored) {
        }

        Matcher matcher = Pattern.compile("\\{.*\\}", Pattern.DOTALL).matcher(raw);
        if (matcher.find()) {
            try {
                Object value = MAPPER.readValue(matcher.group(), Object.class);
                if (value instanceof Map<?, ?> map) {
                    return (Map<String, Object>) map;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private static String text(Object value, String fallback) {
        return value == null ? fallback : String.valueOf(value);
    }

    private static int confidence(Object value) {
        try {
            int score = (int) Double.parseDouble(String.valueOf(value));
            return Math.max(0, Math.min(100, score));
        } catch (Exception exception) {
            return 75;
        }
    }

    private static List<String> fixes(Object value) {
        if (value instanceof List<?> list) {
            List<String> result = new ArrayList<>();
            for (Object item : list) {
                String step = String.valueOf(item).trim();
                if (!step.isEmpty()) {
                    result.add(step);
                }
            }
            if (!result.isEmpty()) {
                return result.subList(0, Math.min(4, result.size()));
            }
        }
        if (value != null && !String.valueOf(value).trim().isEmpty()) {
            return List.of(String.valueOf(value).trim());
        }
        return List.of("Check the raw log manually.", "Re-run the pipeline.");
    }
}
