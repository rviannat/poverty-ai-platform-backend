package com.poverty.ai.controller;

import com.poverty.ai.entity.PovertyRecord;
import com.poverty.ai.repository.PovertyRecordRepository;
import com.poverty.ai.service.DataIngestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ═══════════════════════════════════════════════════════════════════════════
// DATA CONTROLLER
// ═══════════════════════════════════════════════════════════════════════════
@RestController
@RequestMapping("/v1/data")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Dataset", description = "Acesso e consulta ao dataset socioeconômico")
public class DataController {

    private final PovertyRecordRepository repo;
    private final DataIngestionService ingestion;

    @GetMapping("/records")
    @Operation(summary = "Listar registros com paginação e filtros")
    public ResponseEntity<Page<PovertyRecord>> getRecords(
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String incomeGroup,
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("country", "year"));
        return ResponseEntity.ok(repo.findAll(pageRequest));
    }

    @GetMapping("/countries")
    @Operation(summary = "Listar todos os países disponíveis")
    public ResponseEntity<List<String>> getCountries() {
        return ResponseEntity.ok(repo.findDistinctCountries());
    }

    @GetMapping("/regions")
    @Operation(summary = "Listar todas as regiões disponíveis")
    public ResponseEntity<List<String>> getRegions() {
        return ResponseEntity.ok(repo.findDistinctRegions());
    }

    @GetMapping("/years")
    @Operation(summary = "Listar anos disponíveis no dataset")
    public ResponseEntity<List<Integer>> getYears() {
        return ResponseEntity.ok(repo.findDistinctYears());
    }

    @GetMapping("/country/{country}")
    @Operation(summary = "Buscar série temporal completa de um país")
    public ResponseEntity<List<PovertyRecord>> getByCountry(@PathVariable String country) {
        return ResponseEntity.ok(repo.findByCountry(country));
    }

    @GetMapping("/stats/info")
    @Operation(summary = "Informações gerais do dataset")
    public ResponseEntity<Map<String, Object>> getDatasetInfo() {
        return ResponseEntity.ok(Map.of(
                "totalRecords", repo.count(),
                "countries", repo.findDistinctCountries().size(),
                "regions", repo.findDistinctRegions().size(),
                "yearRange", "2015–2024",
                "features", 25,
                "source", "Kaggle — Global Poverty & Economic Inequality (2015-2024)",
                "license", "CC BY 4.0"
        ));
    }

    @PostMapping("/reload")
    @Operation(summary = "Recarregar dataset CSV (admin)")
    public ResponseEntity<Map<String, Object>> reloadData(
            @RequestParam(defaultValue = "data/raw/global_poverty_economic_inequality.csv") String path) {
        try {
            int loaded = ingestion.loadFromCsv(path);
            return ResponseEntity.ok(Map.of("status", "success", "records", loaded));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
}