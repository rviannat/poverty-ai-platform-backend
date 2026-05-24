package com.poverty.ai.repository;

import com.poverty.ai.entity.PovertyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PovertyRecordRepository extends JpaRepository<PovertyRecord, Long> {

    List<PovertyRecord> findByCountry(String country);

    List<PovertyRecord> findByYear(Integer year);

    List<PovertyRecord> findByRegion(String region);

    List<PovertyRecord> findByIncomeGroup(String incomeGroup);

    List<PovertyRecord> findByCountryAndYearBetween(String country, Integer startYear, Integer endYear);

    Optional<PovertyRecord> findByCountryAndYear(String country, Integer year);

    @Query("SELECT DISTINCT p.country FROM PovertyRecord p ORDER BY p.country")
    List<String> findDistinctCountries();

    @Query("SELECT DISTINCT p.region FROM PovertyRecord p ORDER BY p.region")
    List<String> findDistinctRegions();

    @Query("SELECT DISTINCT p.incomeGroup FROM PovertyRecord p ORDER BY p.incomeGroup")
    List<String> findDistinctIncomeGroups();

    @Query("SELECT DISTINCT p.year FROM PovertyRecord p ORDER BY p.year")
    List<Integer> findDistinctYears();

    @Query("""
        SELECT p FROM PovertyRecord p
        WHERE (:region IS NULL OR p.region = :region)
          AND (:incomeGroup IS NULL OR p.incomeGroup = :incomeGroup)
          AND (:year IS NULL OR p.year = :year)
        ORDER BY p.country, p.year
    """)
    List<PovertyRecord> findByFilters(
            @Param("region") String region,
            @Param("incomeGroup") String incomeGroup,
            @Param("year") Integer year
    );

    // ── Agregações para Dashboard ──

    @Query("""
        SELECT p.year, AVG(p.povertyRatePct), AVG(p.giniCoefficient), AVG(p.hdiScore)
        FROM PovertyRecord p
        GROUP BY p.year
        ORDER BY p.year
    """)
    List<Object[]> findAnnualAverages();

    @Query("""
        SELECT p.region,
               AVG(p.povertyRatePct),
               AVG(p.giniCoefficient),
               AVG(p.gdpPerCapitaUsd),
               AVG(p.hdiScore)
        FROM PovertyRecord p
        WHERE p.year = :year
        GROUP BY p.region
        ORDER BY AVG(p.povertyRatePct) DESC
    """)
    List<Object[]> findRegionalSummaryByYear(@Param("year") Integer year);

    @Query("""
        SELECT p.country, p.povertyRatePct, p.giniCoefficient, p.hdiScore, p.gdpPerCapitaUsd
        FROM PovertyRecord p
        WHERE p.year = :year
        ORDER BY p.povertyRatePct DESC
    """)
    List<Object[]> findCountryRankingByPoverty(@Param("year") Integer year);

    @Query("""
        SELECT p.incomeGroup, COUNT(p), AVG(p.povertyRatePct), AVG(p.giniCoefficient)
        FROM PovertyRecord p
        GROUP BY p.incomeGroup
    """)
    List<Object[]> findIncomeGroupStats();

    @Query("""
        SELECT p.country, p.year, p.povertyRatePct
        FROM PovertyRecord p
        WHERE p.country IN :countries
        ORDER BY p.country, p.year
    """)
    List<Object[]> findPovertyTrendForCountries(@Param("countries") List<String> countries);

    // ── Correlações ──
    @Query("""
        SELECT p.gdpPerCapitaUsd, p.povertyRatePct, p.giniCoefficient,
               p.hdiScore, p.lifeExpectancyYears, p.literacyRatePct
        FROM PovertyRecord p
        WHERE p.year = :year
    """)
    List<Object[]> findCorrelationDataByYear(@Param("year") Integer year);
}