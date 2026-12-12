package com.example.cv;

import java.util.Set;

import com.example.text.SkillExtractor;
import com.example.text.TextNormalizer;

/** Turns raw CV text into a normalized profile using the shared skill gazetteer. */
public class CvAnalyzer {

    private final SkillExtractor extractor;

    public CvAnalyzer() {
        this(new SkillExtractor());
    }

    public CvAnalyzer(SkillExtractor extractor) {
        this.extractor = extractor;
    }

    public CvProfile analyze(String rawCvText) {
        String normalized = TextNormalizer.normalize(rawCvText);
        Set<String> skills = extractor.extract(rawCvText);
        return new CvProfile(skills, normalized);
    }
}
