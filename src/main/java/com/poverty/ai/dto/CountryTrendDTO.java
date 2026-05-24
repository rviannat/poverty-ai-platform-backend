package com.poverty.ai.dto;

import lombok.*;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CountryTrendDTO {
    private int year;
    private String country;
    private double povertyRate;
    private double giniCoefficient;
    private double hdiScore;
    private double gdpPerCapita;
    private double lifeExpectancy;
    private double internetPenetration;
}