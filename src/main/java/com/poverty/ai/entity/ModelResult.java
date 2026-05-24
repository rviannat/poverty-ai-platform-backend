package com.poverty.ai.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Armazena os resultados de cada experimento de treinamento de ML.
 * Permite comparação histórica de modelos — requisito fundamental em pesquisas acadêmicas.
 */
@Entity
@Table(name = "model_results")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ModelResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "model_type", nullable = false, length = 60)
    private String modelType;             // e.g. RANDOM_FOREST, SVM, MLP, LINEAR_REGRESSION

    @Column(name = "task_type", nullable = false, length = 40)
    private String taskType;              // CLASSIFICATION | REGRESSION | CLUSTERING

    @Column(name = "target_variable", length = 80)
    private String targetVariable;        // poverty_rate_pct, gini_coefficient, income_group, etc.

    // ── Métricas de Classificação ──
    @Column(name = "accuracy")
    private Double accuracy;

    @Column(name = "precision_score")
    private Double precisionScore;

    @Column(name = "recall_score")
    private Double recallScore;

    @Column(name = "f1_score")
    private Double f1Score;

    @Column(name = "auc_roc")
    private Double aucRoc;

    // ── Métricas de Regressão ──
    @Column(name = "rmse")
    private Double rmse;

    @Column(name = "mae")
    private Double mae;

    @Column(name = "r_squared")
    private Double rSquared;

    @Column(name = "mape")
    private Double mape;                  // Mean Absolute Percentage Error

    // ── Métricas de Clustering ──
    @Column(name = "silhouette_score")
    private Double silhouetteScore;

    @Column(name = "num_clusters")
    private Integer numClusters;

    // ── Cross-Validation ──
    @Column(name = "cv_folds")
    private Integer cvFolds;

    @Column(name = "cv_mean_score")
    private Double cvMeanScore;

    @Column(name = "cv_std_dev")
    private Double cvStdDev;

    // ── Configuração do Experimento ──
    @Column(name = "hyperparameters", columnDefinition = "TEXT")
    private String hyperparameters;       // JSON string

    @Column(name = "feature_importance", columnDefinition = "TEXT")
    private String featureImportance;     // JSON string

    @Column(name = "training_samples")
    private Integer trainingSamples;

    @Column(name = "test_samples")
    private Integer testSamples;

    @Column(name = "training_duration_ms")
    private Long trainingDurationMs;

    @Column(name = "trained_at")
    private LocalDateTime trainedAt;

    @PrePersist
    protected void onCreate() {
        this.trainedAt = LocalDateTime.now();
    }
}