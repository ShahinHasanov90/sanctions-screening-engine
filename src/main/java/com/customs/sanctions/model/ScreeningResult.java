package com.customs.sanctions.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

/**
 * Result of screening an entity against sanctions lists.
 * Contains matched entries with similarity scores and risk classification.
 */
public class ScreeningResult {

    @JsonProperty("queryName")
    private String queryName;

    @JsonProperty("matchedEntries")
    private List<MatchDetail> matchedEntries = new ArrayList<>();

    @JsonProperty("highestScore")
    private double highestScore;

    @JsonProperty("riskLevel")
    private RiskLevel riskLevel;

    @JsonProperty("totalMatches")
    private int totalMatches;

    public ScreeningResult() {
    }

    public ScreeningResult(String queryName) {
        this.queryName = queryName;
    }

    public String getQueryName() {
        return queryName;
    }

    public void setQueryName(String queryName) {
        this.queryName = queryName;
    }

    public List<MatchDetail> getMatchedEntries() {
        return matchedEntries;
    }

    public void setMatchedEntries(List<MatchDetail> matchedEntries) {
        this.matchedEntries = matchedEntries;
        this.totalMatches = matchedEntries.size();
    }

    public void addMatch(MatchDetail match) {
        this.matchedEntries.add(match);
        this.totalMatches = this.matchedEntries.size();
        if (match.getCompositeScore() > this.highestScore) {
            this.highestScore = match.getCompositeScore();
        }
    }

    public double getHighestScore() {
        return highestScore;
    }

    public void setHighestScore(double highestScore) {
        this.highestScore = highestScore;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public int getTotalMatches() {
        return totalMatches;
    }

    public void setTotalMatches(int totalMatches) {
        this.totalMatches = totalMatches;
    }

    public enum RiskLevel {
        HIGH,
        MEDIUM,
        LOW,
        NO_MATCH
    }

    /**
     * Detail of a single match against a sanctions list entry.
     */
    public static class MatchDetail {

        @JsonProperty("sanctionEntry")
        private SanctionEntry sanctionEntry;

        @JsonProperty("exactMatch")
        private boolean exactMatch;

        @JsonProperty("levenshteinScore")
        private double levenshteinScore;

        @JsonProperty("jaroWinklerScore")
        private double jaroWinklerScore;

        @JsonProperty("phoneticMatch")
        private boolean phoneticMatch;

        @JsonProperty("compositeScore")
        private double compositeScore;

        @JsonProperty("listSource")
        private String listSource;

        @JsonProperty("matchedName")
        private String matchedName;

        public MatchDetail() {
        }

        public SanctionEntry getSanctionEntry() {
            return sanctionEntry;
        }

        public void setSanctionEntry(SanctionEntry sanctionEntry) {
            this.sanctionEntry = sanctionEntry;
        }

        public boolean isExactMatch() {
            return exactMatch;
        }

        public void setExactMatch(boolean exactMatch) {
            this.exactMatch = exactMatch;
        }

        public double getLevenshteinScore() {
            return levenshteinScore;
        }

        public void setLevenshteinScore(double levenshteinScore) {
            this.levenshteinScore = levenshteinScore;
        }

        public double getJaroWinklerScore() {
            return jaroWinklerScore;
        }

        public void setJaroWinklerScore(double jaroWinklerScore) {
            this.jaroWinklerScore = jaroWinklerScore;
        }

        public boolean isPhoneticMatch() {
            return phoneticMatch;
        }

        public void setPhoneticMatch(boolean phoneticMatch) {
            this.phoneticMatch = phoneticMatch;
        }

        public double getCompositeScore() {
            return compositeScore;
        }

        public void setCompositeScore(double compositeScore) {
            this.compositeScore = compositeScore;
        }

        public String getListSource() {
            return listSource;
        }

        public void setListSource(String listSource) {
            this.listSource = listSource;
        }

        public String getMatchedName() {
            return matchedName;
        }

        public void setMatchedName(String matchedName) {
            this.matchedName = matchedName;
        }
    }
}
