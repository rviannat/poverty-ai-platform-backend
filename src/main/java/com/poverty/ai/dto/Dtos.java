//package com.poverty.ai.dto;
//
//import lombok.*;
//import java.util.*;
//
//public class Dtos {
//
//
//    // ── Dashboard Summary ──────────────────────────────────────────────────────
//    @Data @Builder @NoArgsConstructor @AllArgsConstructor
//    static
//    class DashboardSummaryDTO {
//        private int totalRecords;
//        private int totalCountries;
//        private int totalRegions;
//        private String yearRange;
//        private double globalAvgPovertyRate;
//        private double povertyTrendPct;
//        private List<String> countries;
//        private List<String> regions;
//    }
//
//    // ── Annual Trend ───────────────────────────────────────────────────────────
//    @Data @Builder @NoArgsConstructor @AllArgsConstructor
//    static
//    class AnnualTrendDTO {
//        private int year;
//        private double avgPovertyRate;
//        private double avgGiniCoefficient;
//        private double avgHdiScore;
//    }
//
//    // ── Regional Summary ───────────────────────────────────────────────────────
//    @Data @Builder @NoArgsConstructor @AllArgsConstructor
//    static
//    class RegionalSummaryDTO {
//        private String region;
//        private double avgPovertyRate;
//        private double avgGiniCoefficient;
//        private double avgGdpPerCapita;
//        private double avgHdiScore;
//        private int year;
//    }
//
//    // ── Country Trend ──────────────────────────────────────────────────────────
//    @Data @Builder @NoArgsConstructor @AllArgsConstructor
//    static
//    class CountryTrendDTO {
//        private int year;
//        private String country;
//        private double povertyRate;
//        private double giniCoefficient;
//        private double hdiScore;
//        private double gdpPerCapita;
//        private double lifeExpectancy;
//        private double internetPenetration;
//    }
//
//    // ── Correlation Matrix ─────────────────────────────────────────────────────
//    @Data @Builder @NoArgsConstructor @AllArgsConstructor
//    static
//    class CorrelationMatrixDTO {
//        private List<String> variables;
//        private double[][] matrix;
//        private int year;
//        private int sampleSize;
//
//        public static CorrelationMatrixDTO empty() {
//            return CorrelationMatrixDTO.builder()
//                    .variables(Collections.emptyList())
//                    .matrix(new double[0][0])
//                    .build();
//        }
//    }
//
//    // ── Descriptive Statistics ─────────────────────────────────────────────────
//    @Data @Builder @NoArgsConstructor @AllArgsConstructor
//    static
//    class DescriptiveStatsDTO {
//        private String variable;
//        private long count;
//        private double mean;
//        private double stdDev;
//        private double min;
//        private double max;
//        private double q25;
//        private double median;
//        private double q75;
//        private double skewness;
//        private double kurtosis;
//    }
//
//    // ── ML Training Request ────────────────────────────────────────────────────
//    @Data @Builder @NoArgsConstructor @AllArgsConstructor
//    static
//    class TrainingRequestDTO {
//        private String modelType;       // RANDOM_FOREST, SVM, MLP, LINEAR_REGRESSION, KMEANS
//        private String taskType;        // CLASSIFICATION, REGRESSION, CLUSTERING
//        private String targetVariable;
//        private Map<String, Object> hyperparameters;
//        private Integer kClusters;      // Only for K-Means
//    }
//
//    // ── Prediction Request ─────────────────────────────────────────────────────
//    @Data @Builder @NoArgsConstructor @AllArgsConstructor
//    static
//    class PredictionRequestDTO {
//        private Map<String, Double> features;
//        private String targetVariable;
//        private String modelType;
//    }
//
//    // ── API Response Wrapper ───────────────────────────────────────────────────
//    @Data @Builder @NoArgsConstructor @AllArgsConstructor
//    static
//    class ApiResponseDTO<T> {
//        private boolean success;
//        private String message;
//        private T data;
//        private long timestamp;
//
//        public static <T> ApiResponseDTO<T> ok(T data) {
//            return ApiResponseDTO.<T>builder()
//                    .success(true).data(data).timestamp(System.currentTimeMillis()).build();
//        }
//
//        public static <T> ApiResponseDTO<T> ok(String message, T data) {
//            return ApiResponseDTO.<T>builder()
//                    .success(true).message(message).data(data).timestamp(System.currentTimeMillis()).build();
//        }
//
//        public static <T> ApiResponseDTO<T> error(String message) {
//            return ApiResponseDTO.<T>builder()
//                    .success(false).message(message).timestamp(System.currentTimeMillis()).build();
//        }
//    }
//}