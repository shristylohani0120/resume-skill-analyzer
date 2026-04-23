package com.resumeiq.analyzer.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class AnalysisResultDto {

    private String resumeFileName;
    private int matchScore;
    private int totalRequired;
    private int matchedCount;
    private int missingCount;
    private int extraCount;

    private List<String> matchedSkills;
    private List<String> missingSkills;
    private List<String> extraSkills;

    private Map<String, Integer> categoryScores;
    private List<RecommendationDto> recommendations;

    @Data
    public static class RecommendationDto {
        private String type;   // warn / info / success
        private String icon;
        private String text;

        public RecommendationDto(String type, String icon, String text) {
            this.type = type;
            this.icon = icon;
            this.text = text;
        }
    }
}