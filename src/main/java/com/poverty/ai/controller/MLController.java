package com.poverty.ai.controller;

import com.poverty.ai.entity.ModelResult;
import com.poverty.ai.ml.MachineLearningService;
import com.poverty.ai.repository.ModelResultRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ═══════════════════════════════════════════════════════════════════════════
// ML CONTROLLER
// ═══════════════════════════════════════════════════════════════════════════
@RestController
@RequestMapping("/v1/ml")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Machine Learning", description = "Treinamento e gestão de modelos de IA")
public class MLController {

    private final MachineLearningService mlService;
    private final ModelResultRepository modelResultRepo;

    @PostMapping("/train/random-forest")
    @Operation(summary = "Treinar Random Forest — Classificação de Income Group")
    public ResponseEntity<Map<String, Object>> trainRandomForest() {
        try {
            mlService.trainRandomForest();
            return ResponseEntity.ok(Map.of(
                    "status", "TRAINING_STARTED",
                    "model", "Random Forest",
                    "task", "Income Group Classification",
                    "message", "Treinamento iniciado em background. Consulte /ml/results para acompanhar."
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/train/svm")
    @Operation(summary = "Treinar SVM (SMO) — Classificação")
    public ResponseEntity<Map<String, Object>> trainSVM() {
        try {
            mlService.trainSVM();
            return ResponseEntity.ok(Map.of("status", "TRAINING_STARTED", "model", "SVM-SMO"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/train/neural-network")
    @Operation(summary = "Treinar Rede Neural (MLP 64-32-16)")
    public ResponseEntity<Map<String, Object>> trainNeuralNetwork() {
        try {
            mlService.trainNeuralNetwork();
            return ResponseEntity.ok(Map.of("status", "TRAINING_STARTED", "model", "MLP Neural Network"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/train/linear-regression")
    @Operation(summary = "Treinar Regressão Linear — Predição de Poverty Rate")
    public ResponseEntity<Map<String, Object>> trainLinearRegression() {
        try {
            mlService.trainLinearRegression();
            return ResponseEntity.ok(Map.of("status", "TRAINING_STARTED", "model", "Linear Regression"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/train/kmeans")
    @Operation(summary = "Treinar K-Means Clustering — Perfis Socioeconômicos")
    public ResponseEntity<Map<String, Object>> trainKMeans(
            @RequestParam(defaultValue = "4") int k) {
        try {
            mlService.trainKMeansClustering(k);
            return ResponseEntity.ok(Map.of("status", "TRAINING_STARTED",
                    "model", "K-Means", "k", k));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/train/all")
    @Operation(summary = "Executar experimento completo — Todos os modelos")
    public ResponseEntity<Map<String, Object>> trainAll() {
        try {
            mlService.runFullExperiment();
            return ResponseEntity.ok(Map.of(
                    "status", "FULL_EXPERIMENT_STARTED",
                    "models", List.of("Random Forest", "SVM", "MLP", "Linear Regression",
                            "RF Regression", "K-Means (k=4,5,6)"),
                    "validation", "10-fold Cross-Validation",
                    "message", "Todos os modelos iniciados em background assíncrono."
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/results")
    @Operation(summary = "Listar todos os resultados de treinamento")
    public ResponseEntity<List<ModelResult>> getResults() {
        return ResponseEntity.ok(modelResultRepo.findTop10ByOrderByTrainedAtDesc());
    }

    @GetMapping("/results/comparison/classification")
    @Operation(summary = "Comparar modelos de classificação")
    public ResponseEntity<?> compareClassification() {
        return ResponseEntity.ok(modelResultRepo.findBestClassificationModels());
    }

    @GetMapping("/results/comparison/regression")
    @Operation(summary = "Comparar modelos de regressão")
    public ResponseEntity<?> compareRegression() {
        return ResponseEntity.ok(modelResultRepo.findBestRegressionModels());
    }

    @PostMapping("/predict/poverty-rate")
    @Operation(summary = "Predizer taxa de pobreza para um conjunto de features")
    public ResponseEntity<Map<String, Object>> predictPoverty(
            @RequestBody Map<String, Double> features) {
        try {
            return ResponseEntity.ok(mlService.predictPovertyRate(features));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}