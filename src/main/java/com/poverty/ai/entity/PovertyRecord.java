package com.poverty.ai.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidade principal que representa um registro socioeconômico de um país/ano.
 *
 * Cada linha do dataset CSV é mapeada para esta entidade.
 * 25 indicadores por país × 10 anos (2015–2024) × 40 países = 10.000 registros.
 */
@Entity
@Table(name = "poverty_records",
        indexes = {
                @Index(name = "idx_country", columnList = "country"),
                @Index(name = "idx_year", columnList = "year"),
                @Index(name = "idx_region", columnList = "region"),
                @Index(name = "idx_income_group", columnList = "income_group")
        })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PovertyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "record_id", unique = true)
    private String recordId;

    @Column(nullable = false)
    @Min(2015) @Max(2024)
    private Integer year;

    @Column(nullable = false, length = 100)
    @NotBlank
    private String country;

    @Column(nullable = false, length = 100)
    private String region;

    @Column(name = "income_group", nullable = false, length = 50)
    private String incomeGroup;

    // ── Indicadores Econômicos ──
    @Column(name = "gdp_per_capita_usd")
    private Double gdpPerCapitaUsd;

    @Column(name = "poverty_rate_pct")
    @DecimalMin("0.0") @DecimalMax("100.0")
    private Double povertyRatePct;

    @Column(name = "gini_coefficient")
    @DecimalMin("0.0") @DecimalMax("100.0")
    private Double giniCoefficient;

    @Column(name = "hdi_score")
    @DecimalMin("0.0") @DecimalMax("1.0")
    private Double hdiScore;

    @Column(name = "unemployment_rate_pct")
    private Double unemploymentRatePct;

    @Column(name = "inflation_rate_pct")
    private Double inflationRatePct;

    // ── Indicadores Sociais ──
    @Column(name = "literacy_rate_pct")
    private Double literacyRatePct;

    @Column(name = "life_expectancy_years")
    private Double lifeExpectancyYears;

    @Column(name = "child_mortality_per_1000")
    private Double childMortalityPer1000;

    @Column(name = "electricity_access_pct")
    private Double electricityAccessPct;

    @Column(name = "clean_water_access_pct")
    private Double cleanWaterAccessPct;

    @Column(name = "internet_penetration_pct")
    private Double internetPenetrationPct;

    @Column(name = "female_labor_participation_pct")
    private Double femaleLaborParticipationPct;

    @Column(name = "social_protection_coverage_pct")
    private Double socialProtectionCoveragePct;

    // ── Distribuição de Renda ──
    @Column(name = "income_share_top10_pct")
    private Double incomeShareTop10Pct;

    @Column(name = "income_share_bottom40_pct")
    private Double incomeShareBottom40Pct;

    // ── Fatores Estruturais ──
    @Column(name = "urban_population_pct")
    private Double urbanPopulationPct;

    @Column(name = "remittances_pct_of_gdp")
    private Double remittancesPctOfGdp;

    @Column(name = "foreign_aid_million_usd")
    private Double foreignAidMillionUsd;

    @Column(name = "co2_per_capita_tonnes")
    private Double co2PerCapitaTonnes;

    // ── Metadata ──
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}