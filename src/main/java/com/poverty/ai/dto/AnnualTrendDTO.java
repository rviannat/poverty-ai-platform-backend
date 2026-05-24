package com.poverty.ai.dto;

import lombok.*;
import java.util.*;

// ── Annual Trend ───────────────────────────────────────────────────────────
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AnnualTrendDTO {
    private int year;
    private double avgPovertyRate;
    private double avgGiniCoefficient;
    private double avgHdiScore;
}