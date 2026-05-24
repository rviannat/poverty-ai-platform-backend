package com.poverty.ai.service;

import com.poverty.ai.dto.*;
import com.poverty.ai.entity.PovertyRecord;
import com.poverty.ai.repository.PovertyRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.math3.stat.correlation.PearsonsCorrelation;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Serviço de análise estatística e geração de dados para o dashboard.
 *
 * Inclui:
 *  - Estatísticas descritivas (média, desvio padrão, quartis, etc.)
 *  - Correlações de Pearson entre variáveis
 *  - Tendências temporais por país/região
 *  - Rankings comparativos
 *  - Análise de desigualdade (Gini dynamics)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final PovertyRecordRepository repo;

    @Cacheable("dashboard-summary")
    public DashboardSummaryDTO getDashboardSummary() {
        long totalRecords = repo.count();
        List<String> countries = repo.findDistinctCountries();
        List<String> regions = repo.findDistinctRegions();
        List<Integer> years = repo.findDistinctYears();

        List<Object[]> annualAvg = repo.findAnnualAverages();

        // Tendência global de pobreza (último ano vs primeiro ano)
        double firstYearPoverty = annualAvg.isEmpty() ? 0 : ((Number) annualAvg.getFirst()[1]).doubleValue();
        double lastYearPoverty = annualAvg.isEmpty() ? 0 : ((Number) annualAvg.getLast()[1]).doubleValue();
        double povertyTrend = lastYearPoverty - firstYearPoverty;

        return DashboardSummaryDTO.builder()
                .totalRecords((int) totalRecords)
                .totalCountries(countries.size())
                .totalRegions(regions.size())
                .yearRange(years.isEmpty() ? "N/A" : years.getFirst() + "–" + years.getLast())
                .globalAvgPovertyRate(lastYearPoverty)
                .povertyTrendPct(povertyTrend)
                .countries(countries)
                .regions(regions)
                .build();
    }

    @Cacheable("annual-trends")
    public List<AnnualTrendDTO> getAnnualTrends() {
        return repo.findAnnualAverages().stream()
                .map(row -> AnnualTrendDTO.builder()
                        .year(((Number) row[0]).intValue())
                        .avgPovertyRate(round(((Number) row[1]).doubleValue()))
                        .avgGiniCoefficient(round(((Number) row[2]).doubleValue()))
                        .avgHdiScore(round(((Number) row[3]).doubleValue()))
                        .build())
                .collect(Collectors.toList());
    }

    @Cacheable("regional-summary")
    public List<RegionalSummaryDTO> getRegionalSummary(Integer year) {
        int targetYear = year != null ? year : repo.findDistinctYears().stream()
                .max(Integer::compareTo).orElse(2024);

        return repo.findRegionalSummaryByYear(targetYear).stream()
                .map(row -> RegionalSummaryDTO.builder()
                        .region((String) row[0])
                        .avgPovertyRate(round(((Number) row[1]).doubleValue()))
                        .avgGiniCoefficient(round(((Number) row[2]).doubleValue()))
                        .avgGdpPerCapita(round(((Number) row[3]).doubleValue()))
                        .avgHdiScore(round(((Number) row[4]).doubleValue()))
                        .year(targetYear)
                        .build())
                .collect(Collectors.toList());
    }

    public List<CountryTrendDTO> getCountryTrend(String country) {
        return repo.findByCountryAndYearBetween(country, 2015, 2024).stream()
                .sorted(Comparator.comparingInt(PovertyRecord::getYear))
                .map(r -> CountryTrendDTO.builder()
                        .year(r.getYear())
                        .country(r.getCountry())
                        .povertyRate(r.getPovertyRatePct())
                        .giniCoefficient(r.getGiniCoefficient())
                        .hdiScore(r.getHdiScore())
                        .gdpPerCapita(r.getGdpPerCapitaUsd())
                        .lifeExpectancy(r.getLifeExpectancyYears())
                        .internetPenetration(r.getInternetPenetrationPct())
                        .build())
                .collect(Collectors.toList());
    }

    public CorrelationMatrixDTO getCorrelationMatrix(Integer year) {
        int targetYear = year != null ? year : 2024;
        List<Object[]> data = repo.findCorrelationDataByYear(targetYear);

        if (data.isEmpty()) return CorrelationMatrixDTO.empty();

        String[] variables = {"gdp_per_capita", "poverty_rate", "gini",
                "hdi_score", "life_expectancy", "literacy_rate"};

        int n = data.size();
        double[][] matrix = new double[variables.length][n];

        for (int i = 0; i < n; i++) {
            Object[] row = data.get(i);
            for (int j = 0; j < variables.length; j++) {
                matrix[j][i] = row[j] != null ? ((Number) row[j]).doubleValue() : 0.0;
            }
        }

        // Calcular matriz de correlação de Pearson
        double[][] correlations = new double[variables.length][variables.length];
        PearsonsCorrelation pc = new PearsonsCorrelation();
        for (int i = 0; i < variables.length; i++) {
            for (int j = 0; j < variables.length; j++) {
                if (i == j) { correlations[i][j] = 1.0; }
                else { correlations[i][j] = round(pc.correlation(matrix[i], matrix[j])); }
            }
        }

        return CorrelationMatrixDTO.builder()
                .variables(Arrays.asList(variables))
                .matrix(correlations)
                .year(targetYear)
                .sampleSize(n)
                .build();
    }

    public DescriptiveStatsDTO getDescriptiveStats(String variable) {
        List<PovertyRecord> all = repo.findAll();
        DescriptiveStatistics stats = new DescriptiveStatistics();

        all.stream()
                .mapToDouble(r -> getFieldValue(r, variable))
                .filter(v -> !Double.isNaN(v))
                .forEach(stats::addValue);

        return DescriptiveStatsDTO.builder()
                .variable(variable)
                .count((long) stats.getN())
                .mean(round(stats.getMean()))
                .stdDev(round(stats.getStandardDeviation()))
                .min(round(stats.getMin()))
                .max(round(stats.getMax()))
                .q25(round(stats.getPercentile(25)))
                .median(round(stats.getPercentile(50)))
                .q75(round(stats.getPercentile(75)))
                .skewness(round(stats.getSkewness()))
                .kurtosis(round(stats.getKurtosis()))
                .build();
    }

    public List<Map<String, Object>> getCountryRanking(Integer year, String orderBy) {
        int targetYear = year != null ? year : 2024;
        return repo.findCountryRankingByPoverty(targetYear).stream()
                .map(row -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("country", row[0]);
                    m.put("povertyRate", round(((Number) row[1]).doubleValue()));
                    m.put("giniCoefficient", round(((Number) row[2]).doubleValue()));
                    m.put("hdiScore", round(((Number) row[3]).doubleValue()));
                    m.put("gdpPerCapita", round(((Number) row[4]).doubleValue()));
                    return m;
                })
                .collect(Collectors.toList());
    }

    private double getFieldValue(PovertyRecord r, String field) {
        return switch (field) {
            case "poverty_rate_pct" -> r.getPovertyRatePct() != null ? r.getPovertyRatePct() : Double.NaN;
            case "gini_coefficient" -> r.getGiniCoefficient() != null ? r.getGiniCoefficient() : Double.NaN;
            case "hdi_score" -> r.getHdiScore() != null ? r.getHdiScore() : Double.NaN;
            case "gdp_per_capita_usd" -> r.getGdpPerCapitaUsd() != null ? r.getGdpPerCapitaUsd() : Double.NaN;
            case "life_expectancy_years" -> r.getLifeExpectancyYears() != null ? r.getLifeExpectancyYears() : Double.NaN;
            case "literacy_rate_pct" -> r.getLiteracyRatePct() != null ? r.getLiteracyRatePct() : Double.NaN;
            default -> Double.NaN;
        };
    }

    private double round(double v) { return Math.round(v * 10000.0) / 10000.0; }
}