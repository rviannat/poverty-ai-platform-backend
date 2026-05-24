package com.poverty.ai.dto;

import lombok.*;
import java.util.*;

// ── Descriptive Statistics ─────────────────────────────────────────────────
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DescriptiveStatsDTO {
    private String variable;
    private long count;
    private double mean;
    private double stdDev;
    private double min;
    private double max;
    private double q25;
    private double median;
    private double q75;
    private double skewness;
    private double kurtosis;
}