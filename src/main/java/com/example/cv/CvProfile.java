package com.example.cv;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** Recognized CV skills plus the normalized CV text used for matching. */
public record CvProfile(Set<String> skills, String normalizedText) {

    public CvProfile {
        skills = skills == null
                ? Collections.emptySet()
                : Collections.unmodifiableSet(new LinkedHashSet<>(skills));
        normalizedText = normalizedText == null ? "" : normalizedText;
    }
}
