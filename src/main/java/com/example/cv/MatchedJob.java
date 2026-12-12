package com.example.cv;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import com.example.Job;

/** A job ranked by the number of CV skills found in its text. */
public record MatchedJob(Job job, int score, Set<String> sharedSkills) {

    public MatchedJob {
        sharedSkills = sharedSkills == null
                ? Collections.emptySet()
                : Collections.unmodifiableSet(new LinkedHashSet<>(sharedSkills));
    }
}
