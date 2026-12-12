package com.example.text;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gazetteer-based skill extractor shared by CV analysis and live job matching.
 *
 * <p>Each {@code skills.txt} line has the form {@code Canonical|alias|alias}.
 * Every skill is matched with normalized word boundaries so, for example,
 * {@code Java} does not match {@code JavaScript}.</p>
 */
public class SkillExtractor {

    private static final Logger LOG = LoggerFactory.getLogger(SkillExtractor.class);
    private static final String RESOURCE = "/skills.txt";

    private final List<Skill> skills;
    private final Map<String, Skill> byCanonicalName;

    public SkillExtractor() {
        this.skills = loadSkills();
        Map<String, Skill> index = new LinkedHashMap<>();
        for (Skill skill : skills) {
            index.put(skill.canonicalName(), skill);
        }
        this.byCanonicalName = Collections.unmodifiableMap(index);
    }

    /** Extracts every known skill present in the text. */
    public Set<String> extract(String rawText) {
        String normalized = TextNormalizer.normalize(rawText);
        if (normalized.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> found = new LinkedHashSet<>();
        for (Skill skill : skills) {
            if (skill.matches(normalized)) {
                found.add(skill.canonicalName());
            }
        }
        return Collections.unmodifiableSet(found);
    }

    /**
     * Returns the subset of {@code candidates} that appears in already-normalized
     * text. Used by live job matching so only CV skills are checked per job.
     */
    public Set<String> match(String normalizedText, Collection<String> candidates) {
        if (normalizedText == null || normalizedText.isEmpty() || candidates == null) {
            return Collections.emptySet();
        }
        Set<String> found = new LinkedHashSet<>();
        for (String candidate : candidates) {
            Skill skill = byCanonicalName.get(candidate);
            if (skill != null && skill.matches(normalizedText)) {
                found.add(candidate);
            }
        }
        return Collections.unmodifiableSet(found);
    }

    /** Number of gazetteer entries, useful for diagnostics. */
    public int size() {
        return skills.size();
    }

    private static List<Skill> loadSkills() {
        InputStream in = SkillExtractor.class.getResourceAsStream(RESOURCE);
        if (in == null) {
            throw new IllegalStateException("Missing skill gazetteer resource: " + RESOURCE);
        }

        List<Skill> loaded = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                Skill skill = parseLine(trimmed);
                if (skill != null) {
                    loaded.add(skill);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + RESOURCE, e);
        }

        if (loaded.isEmpty()) {
            throw new IllegalStateException("Skill gazetteer is empty: " + RESOURCE);
        }
        LOG.info("Loaded {} skills from {}", loaded.size(), RESOURCE);
        return List.copyOf(loaded);
    }

    private static Skill parseLine(String line) {
        String[] parts = line.split("\\|");
        String canonical = parts[0].trim();
        if (canonical.isEmpty()) {
            return null;
        }

        Set<String> normalizedAliases = new LinkedHashSet<>();
        normalizedAliases.add(TextNormalizer.normalize(canonical));
        for (int i = 1; i < parts.length; i++) {
            String alias = TextNormalizer.normalize(parts[i]);
            if (!alias.isEmpty()) {
                normalizedAliases.add(alias);
            }
        }

        List<Pattern> patterns = new ArrayList<>();
        for (String alias : normalizedAliases) {
            if (alias.isEmpty()) {
                continue;
            }
            patterns.add(Pattern.compile("(?<![a-z0-9])" + Pattern.quote(alias) + "(?![a-z0-9])"));
        }
        return patterns.isEmpty() ? null : new Skill(canonical, List.copyOf(patterns));
    }

    private record Skill(String canonicalName, List<Pattern> aliases) {
        boolean matches(String normalizedText) {
            for (Pattern alias : aliases) {
                if (alias.matcher(normalizedText).find()) {
                    return true;
                }
            }
            return false;
        }
    }
}
