package com.poverty.ai.dto;

import lombok.*;
import java.util.*;

// ── Dashboard Summary ──────────────────────────────────────────────────────
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DashboardSummaryDTO {
    private int totalRecords;
    private int totalCountries;
    private int totalRegions;
    private String yearRange;
    private double globalAvgPovertyRate;
    private double povertyTrendPct;
    private List<String> countries;
    private List<String> regions;
}