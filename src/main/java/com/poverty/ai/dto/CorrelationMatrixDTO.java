package com.poverty.ai.dto;

import lombok.*;
import java.util.*;

// ── Correlation Matrix ─────────────────────────────────────────────────────
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CorrelationMatrixDTO {
    private List<String> variables;
    private double[][] matrix;
    private int year;
    private int sampleSize;

    public static CorrelationMatrixDTO empty() {
        return CorrelationMatrixDTO.builder()
                .variables(Collections.emptyList())
                .matrix(new double[0][0])
                .build();
    }
}