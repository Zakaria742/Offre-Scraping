package com.offre_scraping.db;

import java.util.Locale;
import java.util.Set;

/**
 * Single source of truth for what counts as a usable category.
 *
 * <p>The invalid set was derived from values actually observed in {@code jobs.db}:
 * {@code CDD}, {@code CDI} and {@code Bac plus 2} leaked from the contract/education
 * fields into {@code categorie}. Common close variants are included so the same
 * leakage is caught case-insensitively.</p>
 */
public final class CategoryRules {

    public static final String FALLBACK_CATEGORY = "Non classée";

    public static final Set<String> INVALID_CATEGORIES = Set.of(
            "CDD",
            "CDI",
            "BAC PLUS 2",
            "BAC PLUS 3",
            "BAC PLUS 5",
            "NIVEAU BAC",
            "BAC",
            "A DISCUTER",
            "A NEGOCIER");

    private CategoryRules() {
    }

    /** True when the category is null, blank or a known polluted contract/education value. */
    public static boolean isMissingOrInvalid(String categorie) {
        if (categorie == null) {
            return true;
        }
        String trimmed = categorie.trim();
        if (trimmed.isEmpty()) {
            return true;
        }
        return INVALID_CATEGORIES.contains(trimmed.toUpperCase(Locale.ROOT));
    }

    /** Category used for aggregation: real category first, then ML prediction, then a fallback label. */
    public static String effectiveCategory(String categorie, String predictedCategorie) {
        if (!isMissingOrInvalid(categorie)) {
            return categorie.trim();
        }
        if (predictedCategorie != null && !predictedCategorie.isBlank()) {
            return predictedCategorie.trim();
        }
        return FALLBACK_CATEGORY;
    }

    /** Category used for display, marking ML predictions so the source is visible. */
    public static String displayCategory(String categorie, String predictedCategorie) {
        if (!isMissingOrInvalid(categorie)) {
            return categorie.trim();
        }
        if (predictedCategorie != null && !predictedCategorie.isBlank()) {
            return predictedCategorie.trim() + " (prédite)";
        }
        return FALLBACK_CATEGORY;
    }
}
