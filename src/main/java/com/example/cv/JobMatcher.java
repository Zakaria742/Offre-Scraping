package com.example.cv;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.example.Job;
import com.example.text.SkillExtractor;
import com.example.text.TextNormalizer;

/**
 * Deterministic, explainable CV-to-job ranking.
 *
 * <p>Formula: {@code score = number of CV skills found in the job text}
 * (title + description + exigences, plus the stored {@code skills} column when
 * it is populated). Jobs with a zero score are excluded.</p>
 */
public class JobMatcher {

    public static final int MAX_RESULTS = 20;

    private final SkillExtractor extractor;

    public JobMatcher() {
        this(new SkillExtractor());
    }

    public JobMatcher(SkillExtractor extractor) {
        this.extractor = extractor;
    }

    public List<MatchedJob> rank(CvProfile cv, List<Job> candidateJobs) {
        if (cv == null || cv.skills().isEmpty() || candidateJobs == null) {
            return List.of();
        }

        List<MatchedJob> matches = new ArrayList<>();
        for (Job job : candidateJobs) {
            String normalizedJobText = TextNormalizer.normalize(jobSearchText(job));
            var sharedSkills = extractor.match(normalizedJobText, cv.skills());
            if (!sharedSkills.isEmpty()) {
                matches.add(new MatchedJob(job, sharedSkills.size(), sharedSkills));
            }
        }

        matches.sort(Comparator.comparingInt(MatchedJob::score).reversed()
                .thenComparing(match -> safe(match.job().getTitle()))
                .thenComparing(match -> match.job().getId()));

        return matches.size() <= MAX_RESULTS
                ? List.copyOf(matches)
                : List.copyOf(matches.subList(0, MAX_RESULTS));
    }

    private static String jobSearchText(Job job) {
        StringBuilder text = new StringBuilder();
        append(text, job.getTitle());
        append(text, job.getDescription());
        append(text, job.getSkills());
        if (job.getExigences() != null) {
            for (String exigence : job.getExigences()) {
                append(text, exigence);
            }
        }
        return text.toString();
    }

    private static void append(StringBuilder target, String value) {
        if (value != null && !value.isBlank()) {
            target.append(value).append(' ');
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
