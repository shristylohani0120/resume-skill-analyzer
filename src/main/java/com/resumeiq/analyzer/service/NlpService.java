package com.resumeiq.analyzer.service;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class NlpService {

    // Master skill dictionary grouped by category
    private static final Map<String, List<String>> SKILL_DICTIONARY = new LinkedHashMap<>();

    static {
        SKILL_DICTIONARY.put("Programming Languages", Arrays.asList(
                "java", "python", "javascript", "typescript", "c++", "c#", "kotlin",
                "r", "go", "golang", "rust", "php", "swift", "scala", "ruby", "dart"
        ));
        SKILL_DICTIONARY.put("Web Technologies", Arrays.asList(
                "html", "html5", "css", "css3", "react", "angular", "vue", "vuejs",
                "nodejs", "node.js", "express", "graphql", "rest", "restful", "bootstrap",
                "jquery", "next.js", "nuxt"
        ));
        SKILL_DICTIONARY.put("Backend & Frameworks", Arrays.asList(
                "spring", "spring boot", "spring mvc", "spring security", "hibernate",
                "jpa", "django", "flask", "fastapi", "laravel", "asp.net", "microservices"
        ));
        SKILL_DICTIONARY.put("Databases", Arrays.asList(
                "mysql", "postgresql", "mongodb", "redis", "oracle", "sql", "sqlite",
                "cassandra", "bigquery", "elasticsearch", "firebase", "dynamodb"
        ));
        SKILL_DICTIONARY.put("DevOps & Cloud", Arrays.asList(
                "docker", "kubernetes", "aws", "azure", "gcp", "ci/cd", "jenkins",
                "terraform", "ansible", "linux", "nginx", "apache", "git", "github",
                "gitlab", "bitbucket"
        ));
        SKILL_DICTIONARY.put("Data & ML", Arrays.asList(
                "pandas", "numpy", "tensorflow", "pytorch", "sklearn", "scikit-learn",
                "tableau", "power bi", "excel", "etl", "spark", "hadoop", "machine learning",
                "deep learning", "nlp", "data analysis", "matplotlib", "seaborn"
        ));
        SKILL_DICTIONARY.put("Tools & Testing", Arrays.asList(
                "maven", "gradle", "junit", "jest", "selenium", "mockito", "cypress",
                "postman", "swagger", "jira", "agile", "scrum", "bash", "shell"
        ));
    }

    public Map<String, List<String>> SKILL_DICT() {
        return SKILL_DICTIONARY;
    }

    /**
     * Preprocess text — lowercase and normalize
     */
    public String preprocess(String text) {
        return text.toLowerCase()
                .replaceAll("[^a-z0-9.#+\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    /**
     * Extract all skills from text, grouped by category
     */
    public Map<String, List<String>> extractSkillsByCategory(String text) {
        String processed = preprocess(text);
        Map<String, List<String>> result = new LinkedHashMap<>();

        for (Map.Entry<String, List<String>> entry : SKILL_DICTIONARY.entrySet()) {
            List<String> found = new ArrayList<>();
            for (String skill : entry.getValue()) {
                if (containsSkill(processed, skill)) {
                    found.add(capitalize(skill));
                }
            }
            if (!found.isEmpty()) {
                result.put(entry.getKey(), found);
            }
        }
        return result;
    }

    /**
     * Extract flat list of all skills from text
     */
    public List<String> extractSkills(String text) {
        Map<String, List<String>> byCategory = extractSkillsByCategory(text);
        List<String> all = new ArrayList<>();
        byCategory.values().forEach(all::addAll);
        return all;
    }

    /**
     * Check if text contains skill (whole word match)
     */
    private boolean containsSkill(String text, String skill) {
        // Use word boundary for single words, substring for multi-word skills
        if (skill.contains(" ")) {
            return text.contains(skill);
        }
        return Arrays.asList(text.split("\\s+")).contains(skill) ||
                text.contains(" " + skill + " ") ||
                text.startsWith(skill + " ") ||
                text.endsWith(" " + skill);
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Arrays.stream(s.split(" "))
                .map(w -> w.isEmpty() ? w :
                        Character.toUpperCase(w.charAt(0)) + w.substring(1))
                .reduce("", (a, b) -> a.isEmpty() ? b : a + " " + b);
    }
}