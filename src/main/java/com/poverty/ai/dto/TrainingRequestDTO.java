package com.poverty.ai.dto;

import lombok.*;
import java.util.*;

// ── ML Training Request ────────────────────────────────────────────────────
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TrainingRequestDTO {
    private String modelType;       // RANDOM_FOREST, SVM, MLP, LINEAR_REGRESSION, KMEANS
    private String taskType;        // CLASSIFICATION, REGRESSION, CLUSTERING
    private String targetVariable;
    private Map<String, Object> hyperparameters;
    private Integer kClusters;      // Only for K-Means
}