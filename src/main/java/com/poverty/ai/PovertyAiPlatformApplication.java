package com.poverty.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * PovertyAIPlatform — Academic Research System
 *
 * Plataforma de pesquisa em Inteligência Artificial aplicada à análise
 * de pobreza global e desigualdade econômica (2015–2024).
 *
 * Nível: Mestrado / Doutorado
 * Dataset: 10.000 registros · 40 países · 25 indicadores socioeconômicos
 *
 * Funcionalidades principais:
 *  - Treinamento de modelos ML (Random Forest, SVM, Regressão, Redes Neurais)
 *  - Análise de clustering de países por perfil socioeconômico
 *  - Predição de pobreza e Gini para anos futuros (séries temporais)
 *  - Dashboard interativo com visualizações avançadas
 *  - API REST documentada via OpenAPI/Swagger
 *
 * @author Poverty AI Research Team
 * @version 1.0.0-SNAPSHOT
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableScheduling
public class PovertyAiPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(PovertyAiPlatformApplication.class, args);
    }
}