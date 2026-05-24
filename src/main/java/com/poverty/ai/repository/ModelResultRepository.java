package com.poverty.ai.repository;

import com.poverty.ai.entity.ModelResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ModelResultRepository extends JpaRepository<ModelResult, Long> {

    List<ModelResult> findByModelTypeOrderByTrainedAtDesc(String modelType);

    List<ModelResult> findByTaskTypeOrderByTrainedAtDesc(String taskType);

    List<ModelResult> findTop10ByOrderByTrainedAtDesc();

    @Query("""
        SELECT m FROM ModelResult m
        WHERE m.taskType = 'CLASSIFICATION'
        ORDER BY m.f1Score DESC
    """)
    List<ModelResult> findBestClassificationModels();

    @Query("""
        SELECT m FROM ModelResult m
        WHERE m.taskType = 'REGRESSION'
        ORDER BY m.rmse ASC
    """)
    List<ModelResult> findBestRegressionModels();

    @Query("""
        SELECT m.modelType, AVG(m.accuracy), AVG(m.f1Score)
        FROM ModelResult m
        WHERE m.taskType = 'CLASSIFICATION'
        GROUP BY m.modelType
    """)
    List<Object[]> findModelComparisonClassification();

    @Query("""
        SELECT m.modelType, AVG(m.rmse), AVG(m.rSquared)
        FROM ModelResult m
        WHERE m.taskType = 'REGRESSION'
        GROUP BY m.modelType
    """)
    List<Object[]> findModelComparisonRegression();
}