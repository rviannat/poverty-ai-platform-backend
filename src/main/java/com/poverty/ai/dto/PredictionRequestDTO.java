package com.poverty.ai.dto;

import lombok.*;
import java.util.*;

// ── Prediction Request ─────────────────────────────────────────────────────
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PredictionRequestDTO {
    private Map<String, Double> features;
    private String targetVariable;
    private String modelType;
}