package com.poverty.ai.dto;

import lombok.*;
import java.util.*;

// ── Regional Summary ───────────────────────────────────────────────────────
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RegionalSummaryDTO {
    private String region;
    private double avgPovertyRate;
    private double avgGiniCoefficient;
    private double avgGdpPerCapita;
    private double avgHdiScore;
    private int year;
}