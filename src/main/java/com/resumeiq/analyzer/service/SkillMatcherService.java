package com.resumeiq.analyzer.service;

import com.resumeiq.analyzer.dto.AnalysisResultDto;
import com.resumeiq.analyzer.dto.AnalysisResultDto.RecommendationDto;
import com.resumeiq.analyzer.model.AnalysisResult;
import com.resumeiq.analyzer.model.Resume;
import com.resumeiq.analyzer.repository.AnalysisResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkillMatcherService {

    private final NlpService nlpService;
    private final AnalysisResultRepository analysisResultRepository;

    public AnalysisResultDto analyze(String resumeText, String jobDescription, Resume resume) {

        // Extract skills from both
        List<String> resumeSkills = nlpService.extractSkills(resumeText);
        List<String> jdSkills     = new ArrayList<>(new LinkedHashSet<>(nlpService.extractSkills(jobDescription)));

        // Calculate matched, missing, extra
        List<String> matched = jdSkills.stream()
                .filter(resumeSkills::contains)
                .collect(Collectors.toList());

        List<String> missing = jdSkills.stream()
                .filter(s -> !resumeSkills.contains(s))
                .collect(Collectors.toList());

        List<String> extra = resumeSkills.stream()
                .filter(s -> !jdSkills.contains(s))
                .distinct()
                .limit(10)
                .collect(Collectors.toList());

        // Calculate score
        int score = jdSkills.isEmpty() ? 0 :
                (int) Math.round((matched.size() / (double) jdSkills.size()) * 100);

        // Category breakdown
        Map<String, Integer> categoryScores = buildCategoryScores(resumeText, jobDescription);

        // Build recommendations
        List<RecommendationDto> recommendations = buildRecommendations(matched, missing, extra, score);

        // Build DTO
        AnalysisResultDto dto = new AnalysisResultDto();
        dto.setResumeFileName(resume.getFileName());
        dto.setMatchScore(score);
        dto.setTotalRequired(jdSkills.size());
        dto.setMatchedCount(matched.size());
        dto.setMissingCount(missing.size());
        dto.setExtraCount(extra.size());
        dto.setMatchedSkills(matched);
        dto.setMissingSkills(missing);
        dto.setExtraSkills(extra);
        dto.setCategoryScores(categoryScores);
        dto.setRecommendations(recommendations);

        // Save to DB
        saveToDb(resume, jobDescription, score, matched, missing, extra);

        return dto;
    }

    private Map<String, Integer> buildCategoryScores(String resumeText, String jdText) {
        Map<String, List<String>> resumeCats = nlpService.extractSkillsByCategory(resumeText);
        Map<String, List<String>> jdCats     = nlpService.extractSkillsByCategory(jdText);

        Map<String, Integer> scores = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : jdCats.entrySet()) {
            List<String> jdSkills  = entry.getValue();
            List<String> resSkills = resumeCats.getOrDefault(entry.getKey(), Collections.emptyList());
            long matchCount = jdSkills.stream().filter(resSkills::contains).count();
            int pct = jdSkills.isEmpty() ? 0 :
                    (int) Math.round((matchCount / (double) jdSkills.size()) * 100);
            scores.put(entry.getKey(), pct);
        }
        return scores;
    }

    private List<RecommendationDto> buildRecommendations(
            List<String> matched, List<String> missing, List<String> extra, int score) {

        List<RecommendationDto> recs = new ArrayList<>();

        if (!missing.isEmpty()) {
            String top3 = missing.stream().limit(3).collect(Collectors.joining(", "));
            recs.add(new RecommendationDto("warn", "⚠",
                    "<strong>Add " + top3 + "</strong> to your resume — these are required by the job description."));
        }

        if (score < 50 && !missing.isEmpty()) {
            String top2 = missing.stream().limit(2).collect(Collectors.joining(" and "));
            recs.add(new RecommendationDto("info", "ℹ",
                    "Consider online courses to learn <strong>" + top2 + "</strong> before applying."));
        }

        if (!extra.isEmpty()) {
            recs.add(new RecommendationDto("success", "✓",
                    "You have <strong>" + extra.size() + " bonus skills</strong> not in the JD — highlight them as added value."));
        }

        recs.add(new RecommendationDto("info", "✎",
                "Tailor your resume to <strong>mirror the exact terminology</strong> in the job description for better ATS visibility."));

        if (score >= 70) {
            recs.add(new RecommendationDto("success", "✓",
                    "Your match score is strong. <strong>Apply with confidence</strong> and prepare for technical interviews."));
        }

        return recs;
    }

    private void saveToDb(Resume resume, String jd, int score,
                          List<String> matched, List<String> missing, List<String> extra) {
        AnalysisResult result = new AnalysisResult();
        result.setResume(resume);
        result.setJobDescription(jd);
        result.setMatchScore(score);
        result.setMatchedSkills(String.join(", ", matched));
        result.setMissingSkills(String.join(", ", missing));
        result.setExtraSkills(String.join(", ", extra));
        analysisResultRepository.save(result);
    }
}