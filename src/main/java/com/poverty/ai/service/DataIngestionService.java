package com.poverty.ai.service;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import com.poverty.ai.entity.PovertyRecord;
import com.poverty.ai.repository.PovertyRecordRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Serviço de ingestão de dados CSV → Banco de Dados.
 *
 * Executa automaticamente ao iniciar a aplicação (@PostConstruct).
 * Lê o arquivo CSV do dataset Kaggle e persiste todos os 10.000 registros.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DataIngestionService {

    private final PovertyRecordRepository repository;

    @Value("${app.ml.data-path}")
    private String dataPath;

    @PostConstruct
    @Transactional
    public void loadDataOnStartup() {
        if (repository.count() > 0) {
            log.info("[DATA] Dataset já carregado ({} registros). Pulando ingestão.", repository.count());
            return;
        }
        log.info("[DATA] Iniciando ingestão do dataset CSV...");
        try {
            loadFromCsv(dataPath);
        } catch (Exception e) {
            log.warn("[DATA] Arquivo externo não encontrado ({}). Gerando dados de demonstração.", dataPath);
            loadDemoData();
        }
    }

    @Transactional
    public int loadFromCsv(String csvPath) throws IOException, CsvValidationException {
        Path path = Paths.get(csvPath);
        if (!Files.exists(path)) {
            throw new FileNotFoundException("CSV não encontrado: " + csvPath);
        }

        List<PovertyRecord> batch = new ArrayList<>();
        int loaded = 0;
        int errors = 0;

        try (CSVReader reader = new CSVReader(new FileReader(path.toFile()))) {
            String[] headers = reader.readNext(); // pular cabeçalho
            log.info("[DATA] Colunas detectadas: {}", (Object) headers);

            String[] line;
            while ((line = reader.readNext()) != null) {
                try {
                    PovertyRecord record = parseLine(line);
                    batch.add(record);

                    if (batch.size() == 500) {
                        repository.saveAll(batch);
                        loaded += batch.size();
                        batch.clear();
                        log.debug("[DATA] {} registros carregados...", loaded);
                    }
                } catch (Exception e) {
                    errors++;
                    log.warn("[DATA] Erro ao parsear linha {}: {}", loaded + errors, e.getMessage());
                }
            }
        }

        if (!batch.isEmpty()) {
            repository.saveAll(batch);
            loaded += batch.size();
        }

        log.info("[DATA] Ingestão concluída: {} registros carregados, {} erros.", loaded, errors);
        return loaded;
    }

    private PovertyRecord parseLine(String[] cols) {
        // Ordem das colunas conforme cabeçalho do CSV Kaggle:
        // record_id, year, country, region, income_group, gdp_per_capita_usd,
        // poverty_rate_pct, gini_coefficient, hdi_score, unemployment_rate_pct,
        // inflation_rate_pct, literacy_rate_pct, life_expectancy_years,
        // child_mortality_per_1000, electricity_access_pct, clean_water_access_pct,
        // internet_penetration_pct, female_labor_participation_pct,
        // social_protection_coverage_pct, income_share_top10_pct,
        // income_share_bottom40_pct, urban_population_pct, remittances_pct_of_gdp,
        // foreign_aid_million_usd, co2_per_capita_tonnes

        return PovertyRecord.builder()
                .recordId(cols[0].trim())
                .year(parseInt(cols[1]))
                .country(cols[2].trim())
                .region(cols[3].trim())
                .incomeGroup(cols[4].trim())
                .gdpPerCapitaUsd(parseDouble(cols[5]))
                .povertyRatePct(parseDouble(cols[6]))
                .giniCoefficient(parseDouble(cols[7]))
                .hdiScore(parseDouble(cols[8]))
                .unemploymentRatePct(parseDouble(cols[9]))
                .inflationRatePct(parseDouble(cols[10]))
                .literacyRatePct(parseDouble(cols[11]))
                .lifeExpectancyYears(parseDouble(cols[12]))
                .childMortalityPer1000(parseDouble(cols[13]))
                .electricityAccessPct(parseDouble(cols[14]))
                .cleanWaterAccessPct(parseDouble(cols[15]))
                .internetPenetrationPct(parseDouble(cols[16]))
                .femaleLaborParticipationPct(parseDouble(cols[17]))
                .socialProtectionCoveragePct(parseDouble(cols[18]))
                .incomeShareTop10Pct(parseDouble(cols[19]))
                .incomeShareBottom40Pct(parseDouble(cols[20]))
                .urbanPopulationPct(parseDouble(cols[21]))
                .remittancesPctOfGdp(parseDouble(cols[22]))
                .foreignAidMillionUsd(parseDouble(cols[23]))
                .co2PerCapitaTonnes(parseDouble(cols[24]))
                .build();
    }

    private void loadDemoData() {
        // Dados representativos para demonstração quando o CSV não está disponível
        String[][] demo = {
                {"Bangladesh","South Asia","Lower-Middle Income","2985","23.19","39.22","0.692","5.46","12.39","79.8","66.7","45.0","58.2","86.1","60.7","13.3","40.0","46.5","10.5","58.4","5.8","124","1.78","2020"},
                {"Brazil","Latin America & Caribbean","Upper-Middle Income","8717","11.28","53.40","0.754","13.70","3.50","94.0","75.5","16.5","96.0","97.0","74.0","52.0","77.0","65.0","42.0","17.8","35.0","220","1.10","2020"},
                {"Ethiopia","Sub-Saharan Africa","Low Income","925","68.70","35.00","0.492","3.20","20.40","51.8","65.5","71.4","43.0","57.0","24.0","19.0","43.0","27.4","11.0","47.3","39.2","3100","0.10","2020"},
                {"Germany","Europe","High Income","46208","0.50","31.70","0.947","3.10","2.00","99.0","81.3","3.8","100.0","100.0","89.0","55.0","96.0","77.0","52.0","24.4","23.7","38","8.52","2020"},
                {"India","South Asia","Lower-Middle Income","1901","16.40","35.70","0.633","7.10","6.20","74.4","70.4","37.3","93.2","89.9","43.0","25.0","64.8","23.2","6.0","30.1","19.7","2100","1.96","2020"},
                {"Nigeria","Sub-Saharan Africa","Lower-Middle Income","2097","40.10","35.10","0.539","8.53","13.20","62.0","54.7","76.0","56.0","68.0","33.0","39.0","50.0","15.0","26.0","38.1","10.0","890","0.57","2020"},
                {"USA","North America","High Income","63530","1.20","39.70","0.926","8.10","1.50","99.0","79.2","4.2","100.0","99.0","88.0","56.0","83.0","67.8","73.0","30.0","11.5","38","0.10","2020"},
                {"China","East Asia","Upper-Middle Income","10434","0.50","38.50","0.768","4.50","2.10","97.0","77.0","9.2","100.0","95.0","73.0","43.0","63.0","68.8","53.0","31.4","15.2","480","7.41","2020"}
        };

        int i = 1;
        for (String[] d : demo) {
            for (int year = 2015; year <= 2024; year++) {
                PovertyRecord r = PovertyRecord.builder()
                        .recordId(String.format("DEMO%07d", i++))
                        .country(d[0]).region(d[1]).incomeGroup(d[2])
                        .year(year)
                        .gdpPerCapitaUsd(parseDouble(d[3]) * (0.9 + Math.random() * 0.2))
                        .povertyRatePct(parseDouble(d[4]) * (0.9 + Math.random() * 0.2))
                        .giniCoefficient(parseDouble(d[5])).hdiScore(parseDouble(d[6]))
                        .unemploymentRatePct(parseDouble(d[7])).inflationRatePct(parseDouble(d[8]))
                        .literacyRatePct(parseDouble(d[9])).lifeExpectancyYears(parseDouble(d[10]))
                        .childMortalityPer1000(parseDouble(d[11])).electricityAccessPct(parseDouble(d[12]))
                        .cleanWaterAccessPct(parseDouble(d[13])).internetPenetrationPct(parseDouble(d[14]))
                        .femaleLaborParticipationPct(parseDouble(d[15])).socialProtectionCoveragePct(parseDouble(d[16]))
                        .urbanPopulationPct(parseDouble(d[17])).incomeShareTop10Pct(parseDouble(d[18]))
                        .incomeShareBottom40Pct(parseDouble(d[19])).remittancesPctOfGdp(parseDouble(d[20]))
                        .foreignAidMillionUsd(parseDouble(d[21])).co2PerCapitaTonnes(parseDouble(d[22]))
                        .build();
                repository.save(r);
            }
        }
        log.info("[DATA] {} registros de demonstração carregados.", repository.count());
    }

    private Double parseDouble(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0.0; }
    }
    private Integer parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 2020; }
    }
}