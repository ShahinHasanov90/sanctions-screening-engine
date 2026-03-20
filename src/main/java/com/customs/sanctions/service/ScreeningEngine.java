package com.customs.sanctions.service;

import com.customs.sanctions.model.SanctionEntry;
import com.customs.sanctions.model.ScreeningRequest;
import com.customs.sanctions.model.ScreeningResult;
import com.customs.sanctions.model.ScreeningResult.MatchDetail;
import com.customs.sanctions.model.ScreeningResult.RiskLevel;
import org.apache.commons.text.similarity.JaroWinklerSimilarity;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Core screening engine that matches entity names against sanctions lists
 * using multiple algorithms: exact match, Levenshtein distance,
 * Jaro-Winkler similarity, and phonetic matching (Soundex/Metaphone).
 *
 * Produces a weighted composite score and classifies risk level based
 * on configurable thresholds.
 */
@Service
public class ScreeningEngine {

    private static final Logger log = LoggerFactory.getLogger(ScreeningEngine.class);

    private final SanctionListLoader listLoader;
    private final PhoneticMatcher phoneticMatcher;
    private final LevenshteinDistance levenshteinDistance;
    private final JaroWinklerSimilarity jaroWinklerSimilarity;

    @Value("${screening.threshold.high-risk:0.90}")
    private double highRiskThreshold;

    @Value("${screening.threshold.medium-risk:0.75}")
    private double mediumRiskThreshold;

    @Value("${screening.threshold.low-risk:0.60}")
    private double lowRiskThreshold;

    @Value("${screening.weights.exact:1.0}")
    private double exactWeight;

    @Value("${screening.weights.levenshtein:0.8}")
    private double levenshteinWeight;

    @Value("${screening.weights.jaro-winkler:0.85}")
    private double jaroWinklerWeight;

    @Value("${screening.weights.phonetic:0.7}")
    private double phoneticWeight;

    @Value("${screening.max-results:10}")
    private int maxResults;

    public ScreeningEngine(SanctionListLoader listLoader, PhoneticMatcher phoneticMatcher) {
        this.listLoader = listLoader;
        this.phoneticMatcher = phoneticMatcher;
        this.levenshteinDistance = new LevenshteinDistance();
        this.jaroWinklerSimilarity = new JaroWinklerSimilarity();
    }

    /**
     * Screen a single entity against all loaded sanctions lists.
     *
     * @param request the screening request
     * @return screening result with matches and risk classification
     */
    public ScreeningResult screen(ScreeningRequest request) {
        String queryName = request.getEntityName();
        String normalizedQuery = normalize(queryName);
        ScreeningResult result = new ScreeningResult(queryName);

        List<MatchDetail> allMatches = new ArrayList<>();

        for (SanctionEntry entry : listLoader.getAllEntries()) {
            MatchDetail bestMatch = findBestMatch(normalizedQuery, entry, request.getCountry());
            if (bestMatch != null && bestMatch.getCompositeScore() >= lowRiskThreshold) {
                allMatches.add(bestMatch);
            }
        }

        // Sort by composite score descending, take top results
        allMatches.sort(Comparator.comparingDouble(MatchDetail::getCompositeScore).reversed());
        int limit = Math.min(allMatches.size(), maxResults);
        for (int i = 0; i < limit; i++) {
            result.addMatch(allMatches.get(i));
        }

        // Classify risk level
        result.setRiskLevel(classifyRisk(result.getHighestScore()));

        log.debug("Screened '{}': {} matches, risk={}, highest score={}",
                queryName, result.getTotalMatches(), result.getRiskLevel(), result.getHighestScore());

        return result;
    }

    /**
     * Screen multiple entities in a batch.
     *
     * @param requests list of screening requests
     * @return list of screening results
     */
    public List<ScreeningResult> screenBatch(List<ScreeningRequest> requests) {
        List<ScreeningResult> results = new ArrayList<>();
        for (ScreeningRequest request : requests) {
            results.add(screen(request));
        }
        return results;
    }

    /**
     * Find the best matching name variant within a sanctions entry.
     */
    MatchDetail findBestMatch(String normalizedQuery, SanctionEntry entry, String queryCountry) {
        MatchDetail bestMatch = null;
        double bestScore = 0.0;

        for (String entryName : entry.getAllNames()) {
            String normalizedEntry = normalize(entryName);
            if (normalizedEntry.isEmpty()) {
                continue;
            }

            // Exact match check
            boolean exact = normalizedQuery.equalsIgnoreCase(normalizedEntry);

            // Levenshtein similarity (normalized to 0-1)
            double levenshteinScore = computeLevenshteinSimilarity(normalizedQuery, normalizedEntry);

            // Jaro-Winkler similarity
            double jaroWinkler = jaroWinklerSimilarity.apply(normalizedQuery, normalizedEntry);

            // Phonetic match
            boolean phonetic = phoneticMatcher.isPhoneticMatch(normalizedQuery, normalizedEntry);
            double phoneticScore = phoneticMatcher.phoneticScore(normalizedQuery, normalizedEntry);

            // Country boost: small bonus if countries match
            double countryBoost = 0.0;
            if (queryCountry != null && entry.getCountry() != null
                    && queryCountry.equalsIgnoreCase(entry.getCountry())) {
                countryBoost = 0.05;
            }

            // Composite score: weighted combination
            double composite = computeCompositeScore(exact, levenshteinScore,
                    jaroWinkler, phoneticScore, countryBoost);

            if (composite > bestScore) {
                bestScore = composite;
                bestMatch = new MatchDetail();
                bestMatch.setSanctionEntry(entry);
                bestMatch.setMatchedName(entryName);
                bestMatch.setExactMatch(exact);
                bestMatch.setLevenshteinScore(levenshteinScore);
                bestMatch.setJaroWinklerScore(jaroWinkler);
                bestMatch.setPhoneticMatch(phonetic);
                bestMatch.setCompositeScore(composite);
                bestMatch.setListSource(entry.getListSource());
            }
        }

        return bestMatch;
    }

    /**
     * Compute Levenshtein similarity normalized to 0.0 - 1.0.
     */
    double computeLevenshteinSimilarity(String s1, String s2) {
        if (s1.isEmpty() && s2.isEmpty()) {
            return 1.0;
        }
        int maxLen = Math.max(s1.length(), s2.length());
        if (maxLen == 0) {
            return 1.0;
        }
        int distance = levenshteinDistance.apply(s1, s2);
        return 1.0 - ((double) distance / maxLen);
    }

    /**
     * Compute weighted composite score from individual algorithm scores.
     */
    double computeCompositeScore(boolean exactMatch, double levenshteinScore,
                                 double jaroWinklerScore, double phoneticScore,
                                 double countryBoost) {
        if (exactMatch) {
            return Math.min(1.0, 1.0 + countryBoost);
        }

        double totalWeight = levenshteinWeight + jaroWinklerWeight + phoneticWeight;
        double weightedSum = (levenshteinScore * levenshteinWeight)
                + (jaroWinklerScore * jaroWinklerWeight)
                + (phoneticScore * phoneticWeight);

        double score = (weightedSum / totalWeight) + countryBoost;
        return Math.min(score, 1.0);
    }

    /**
     * Classify risk level based on the highest composite score.
     */
    RiskLevel classifyRisk(double score) {
        if (score >= highRiskThreshold) {
            return RiskLevel.HIGH;
        } else if (score >= mediumRiskThreshold) {
            return RiskLevel.MEDIUM;
        } else if (score >= lowRiskThreshold) {
            return RiskLevel.LOW;
        }
        return RiskLevel.NO_MATCH;
    }

    /**
     * Normalize a name string for comparison: lowercase, remove punctuation,
     * collapse whitespace.
     */
    String normalize(String name) {
        if (name == null) {
            return "";
        }
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    // Setters for testing

    public void setHighRiskThreshold(double highRiskThreshold) {
        this.highRiskThreshold = highRiskThreshold;
    }

    public void setMediumRiskThreshold(double mediumRiskThreshold) {
        this.mediumRiskThreshold = mediumRiskThreshold;
    }

    public void setLowRiskThreshold(double lowRiskThreshold) {
        this.lowRiskThreshold = lowRiskThreshold;
    }

    public void setExactWeight(double exactWeight) {
        this.exactWeight = exactWeight;
    }

    public void setLevenshteinWeight(double levenshteinWeight) {
        this.levenshteinWeight = levenshteinWeight;
    }

    public void setJaroWinklerWeight(double jaroWinklerWeight) {
        this.jaroWinklerWeight = jaroWinklerWeight;
    }

    public void setPhoneticWeight(double phoneticWeight) {
        this.phoneticWeight = phoneticWeight;
    }

    public void setMaxResults(int maxResults) {
        this.maxResults = maxResults;
    }
}
