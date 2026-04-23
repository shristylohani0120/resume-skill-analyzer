package com.resumeiq.analyzer.controller;

import com.resumeiq.analyzer.dto.AnalysisResultDto;
import com.resumeiq.analyzer.model.Resume;
import com.resumeiq.analyzer.repository.ResumeRepository;
import com.resumeiq.analyzer.service.ResumeParserService;
import com.resumeiq.analyzer.service.SkillMatcherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequiredArgsConstructor
public class AnalyzerController {

    private final ResumeParserService resumeParserService;
    private final SkillMatcherService skillMatcherService;
    private final ResumeRepository    resumeRepository;

    @GetMapping("/analyzer")
    public String analyzerPage() {
        return "analyzer";
    }

    @PostMapping("/analyze")
    public String analyze(@RequestParam("resumeFile")    MultipartFile resumeFile,
                          @RequestParam("jobDescription") String jobDescription,
                          Model model) {
        try {
            // 1. Extract text from uploaded file
            String extractedText = resumeParserService.extractText(resumeFile);

            // 2. Save resume to DB
            Resume resume = new Resume();
            resume .setFileName(resumeFile.getOriginalFilename());
            resume.setFileType(resumeFile.getOriginalFilename()
                    .substring(resumeFile.getOriginalFilename().lastIndexOf('.') + 1)
                    .toUpperCase());
            resume.setExtractedText(extractedText);
            resumeRepository.save(resume);

            // 3. Run skill matching
            AnalysisResultDto result = skillMatcherService.analyze(
                    extractedText, jobDescription, resume);

            // 4. Pass result to results page
            model.addAttribute("result", result);
            return "results";

        } catch (Exception e) {
            model.addAttribute("error", "Error processing resume: " + e.getMessage());
            return "analyzer";
        }
    }
}