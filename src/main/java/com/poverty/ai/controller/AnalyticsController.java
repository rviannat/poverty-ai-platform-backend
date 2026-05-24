package com.poverty.ai.controller;

import com.poverty.ai.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ═══════════════════════════════════════════════════════════════════════════
// ANALYTICS CONTROLLER
// ═══════════════════════════════════════════════════════════════════════════
@RestController
@RequestMapping("/v1/analytics")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Analytics", description = "Análises estatísticas e dados para dashboard")
public class AnalyticsController {

    private final AnalyticsService analytics;

    @GetMapping("/dashboard")
    @Operation(summary = "Resumo geral para o dashboard principal")
    public ResponseEntity<?> getDashboard() {
        return ResponseEntity.ok(analytics.getDashboardSummary());
    }

    @GetMapping("/trends/annual")
    @Operation(summary = "Tendências anuais globais (média de todos os países)")
    public ResponseEntity<?> getAnnualTrends() {
        return ResponseEntity.ok(analytics.getAnnualTrends());
    }

    @GetMapping("/trends/country/{country}")
    @Operation(summary = "Série temporal de indicadores para um país específico")
    public ResponseEntity<?> getCountryTrend(@PathVariable String country) {
        return ResponseEntity.ok(analytics.getCountryTrend(country));
    }

    @GetMapping("/regional-summary")
    @Operation(summary = "Resumo por região geográfica")
    public ResponseEntity<?> getRegionalSummary(
            @RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(analytics.getRegionalSummary(year));
    }

    @GetMapping("/correlation-matrix")
    @Operation(summary = "Matriz de correlação de Pearson entre indicadores")
    public ResponseEntity<?> getCorrelationMatrix(
            @RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(analytics.getCorrelationMatrix(year));
    }

    @GetMapping("/descriptive-stats/{variable}")
    @Operation(summary = "Estatísticas descritivas de uma variável (média, dp, quartis...)")
    public ResponseEntity<?> getDescriptiveStats(@PathVariable String variable) {
        return ResponseEntity.ok(analytics.getDescriptiveStats(variable));
    }

    @GetMapping("/ranking")
    @Operation(summary = "Ranking de países por taxa de pobreza")
    public ResponseEntity<?> getRanking(
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = "poverty") String orderBy) {
        return ResponseEntity.ok(analytics.getCountryRanking(year, orderBy));
    }
}