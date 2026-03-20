package com.customs.sanctions.service;

import com.customs.sanctions.model.SanctionEntry;
import com.customs.sanctions.model.ScreeningRequest;
import com.customs.sanctions.model.ScreeningRequest.EntityType;
import com.customs.sanctions.model.ScreeningResult;
import com.customs.sanctions.model.ScreeningResult.MatchDetail;
import com.customs.sanctions.model.ScreeningResult.RiskLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the ScreeningEngine service.
 */
class ScreeningEngineTest {

    private ScreeningEngine engine;
    private SanctionListLoader listLoader;
    private PhoneticMatcher phoneticMatcher;

    @BeforeEach
    void setUp() {
        listLoader = new SanctionListLoader();
        phoneticMatcher = new PhoneticMatcher();
        engine = new ScreeningEngine(listLoader, phoneticMatcher);

        // Configure thresholds
        engine.setHighRiskThreshold(0.90);
        engine.setMediumRiskThreshold(0.75);
        engine.setLowRiskThreshold(0.60);
        engine.setExactWeight(1.0);
        engine.setLevenshteinWeight(0.8);
        engine.setJaroWinklerWeight(0.85);
        engine.setPhoneticWeight(0.7);
        engine.setMaxResults(10);
    }

    private SanctionEntry createEntry(String id, String name, List<String> aliases,
                                       String country, String listSource) {
        return new SanctionEntry(id, name, aliases, "ORGANIZATION", country,
                listSource, LocalDate.of(2022, 1, 1));
    }

    @Test
    void testExactMatch() {
        listLoader.clearAll();
        SanctionEntry entry = createEntry("T-001", "Viktor Petrov Trading LLC",
                Arrays.asList("V. Petrov Trading"), "RU", "OFAC_SDN");
        // Load via stream simulation - add entry directly
        addEntryToLoader(entry);

        ScreeningRequest request = new ScreeningRequest(
                "Viktor Petrov Trading LLC", EntityType.ORGANIZATION, "RU");
        ScreeningResult result = engine.screen(request);

        assertEquals(RiskLevel.HIGH, result.getRiskLevel());
        assertEquals(1.0, result.getHighestScore(), 0.01);
        assertTrue(result.getTotalMatches() > 0);
        assertTrue(result.getMatchedEntries().get(0).isExactMatch());
    }

    @Test
    void testExactMatchCaseInsensitive() {
        listLoader.clearAll();
        addEntryToLoader(createEntry("T-002", "Silk Route Enterprises",
                Collections.emptyList(), "SY", "OFAC_SDN"));

        ScreeningRequest request = new ScreeningRequest(
                "silk route enterprises", EntityType.ORGANIZATION, "SY");
        ScreeningResult result = engine.screen(request);

        assertEquals(RiskLevel.HIGH, result.getRiskLevel());
        assertTrue(result.getMatchedEntries().get(0).isExactMatch());
    }

    @Test
    void testFuzzyMatchHighSimilarity() {
        listLoader.clearAll();
        addEntryToLoader(createEntry("T-003", "Golden Crescent Shipping Co",
                Collections.emptyList(), "IR", "OFAC_SDN"));

        // Minor typo in query
        ScreeningRequest request = new ScreeningRequest(
                "Golden Crescnt Shipping Co", EntityType.ORGANIZATION, "IR");
        ScreeningResult result = engine.screen(request);

        assertTrue(result.getTotalMatches() > 0);
        assertTrue(result.getHighestScore() > 0.80);
    }

    @Test
    void testFuzzyMatchMediumSimilarity() {
        listLoader.clearAll();
        addEntryToLoader(createEntry("T-004", "Caspian Star Logistics",
                Collections.emptyList(), "IR", "OFAC_SDN"));

        ScreeningRequest request = new ScreeningRequest(
                "Kaspian Star Logistics", EntityType.ORGANIZATION, "IR");
        ScreeningResult result = engine.screen(request);

        assertTrue(result.getTotalMatches() > 0);
        assertTrue(result.getHighestScore() > 0.70);
    }

    @Test
    void testAliasMatch() {
        listLoader.clearAll();
        addEntryToLoader(createEntry("T-005", "Borislav Draganov Industrial",
                Arrays.asList("BD Industrial", "Draganov Industries"), "RU", "EU"));

        ScreeningRequest request = new ScreeningRequest(
                "BD Industrial", EntityType.ORGANIZATION, "RU");
        ScreeningResult result = engine.screen(request);

        assertEquals(RiskLevel.HIGH, result.getRiskLevel());
        assertTrue(result.getMatchedEntries().get(0).isExactMatch());
    }

    @Test
    void testNoMatch() {
        listLoader.clearAll();
        addEntryToLoader(createEntry("T-006", "Crimson Dawn Defense Systems",
                Collections.emptyList(), "KP", "UN"));

        ScreeningRequest request = new ScreeningRequest(
                "Sunshine Bakery Ltd", EntityType.ORGANIZATION, "US");
        ScreeningResult result = engine.screen(request);

        assertEquals(RiskLevel.NO_MATCH, result.getRiskLevel());
        assertEquals(0, result.getTotalMatches());
    }

    @Test
    void testCountryBoost() {
        listLoader.clearAll();
        addEntryToLoader(createEntry("T-007", "Tempest Sea Carriers Ltd",
                Collections.emptyList(), "IR", "UN"));

        // Same country should give slight score boost
        ScreeningRequest requestWithCountry = new ScreeningRequest(
                "Tempst Sea Carriers Ltd", EntityType.ORGANIZATION, "IR");
        ScreeningResult resultWithCountry = engine.screen(requestWithCountry);

        ScreeningRequest requestNoCountry = new ScreeningRequest(
                "Tempst Sea Carriers Ltd", EntityType.ORGANIZATION, "US");
        ScreeningResult resultNoCountry = engine.screen(requestNoCountry);

        assertTrue(resultWithCountry.getHighestScore() >= resultNoCountry.getHighestScore());
    }

    @Test
    void testBatchScreening() {
        listLoader.clearAll();
        addEntryToLoader(createEntry("T-008", "Viktor Petrov Trading LLC",
                Collections.emptyList(), "RU", "OFAC_SDN"));
        addEntryToLoader(createEntry("T-009", "Silk Route Enterprises",
                Collections.emptyList(), "SY", "OFAC_SDN"));

        List<ScreeningRequest> requests = Arrays.asList(
                new ScreeningRequest("Viktor Petrov Trading LLC", EntityType.ORGANIZATION, "RU"),
                new ScreeningRequest("Silk Route Enterprises", EntityType.ORGANIZATION, "SY"),
                new ScreeningRequest("Completely Unrelated Company", EntityType.ORGANIZATION, "US")
        );

        List<ScreeningResult> results = engine.screenBatch(requests);

        assertEquals(3, results.size());
        assertEquals(RiskLevel.HIGH, results.get(0).getRiskLevel());
        assertEquals(RiskLevel.HIGH, results.get(1).getRiskLevel());
        assertEquals(RiskLevel.NO_MATCH, results.get(2).getRiskLevel());
    }

    @Test
    void testRiskClassificationHigh() {
        assertEquals(RiskLevel.HIGH, engine.classifyRisk(0.95));
        assertEquals(RiskLevel.HIGH, engine.classifyRisk(0.90));
        assertEquals(RiskLevel.HIGH, engine.classifyRisk(1.0));
    }

    @Test
    void testRiskClassificationMedium() {
        assertEquals(RiskLevel.MEDIUM, engine.classifyRisk(0.85));
        assertEquals(RiskLevel.MEDIUM, engine.classifyRisk(0.75));
    }

    @Test
    void testRiskClassificationLow() {
        assertEquals(RiskLevel.LOW, engine.classifyRisk(0.65));
        assertEquals(RiskLevel.LOW, engine.classifyRisk(0.60));
    }

    @Test
    void testRiskClassificationNoMatch() {
        assertEquals(RiskLevel.NO_MATCH, engine.classifyRisk(0.50));
        assertEquals(RiskLevel.NO_MATCH, engine.classifyRisk(0.0));
    }

    @Test
    void testLevenshteinSimilarity() {
        double identical = engine.computeLevenshteinSimilarity("test", "test");
        assertEquals(1.0, identical, 0.01);

        double oneEdit = engine.computeLevenshteinSimilarity("test", "tset");
        assertTrue(oneEdit > 0.4);
        assertTrue(oneEdit < 1.0);

        double different = engine.computeLevenshteinSimilarity("abcdef", "zyxwvu");
        assertTrue(different < 0.5);
    }

    @Test
    void testNormalization() {
        assertEquals("viktor petrov trading llc", engine.normalize("Viktor Petrov Trading LLC"));
        assertEquals("test company", engine.normalize("  Test   Company  "));
        assertEquals("name with numbers 123", engine.normalize("Name with numbers 123!"));
        assertEquals("", engine.normalize(null));
    }

    @Test
    void testCompositeScoreExactMatch() {
        double score = engine.computeCompositeScore(true, 1.0, 1.0, 1.0, 0.0);
        assertEquals(1.0, score, 0.01);
    }

    @Test
    void testCompositeScorePartialMatch() {
        double score = engine.computeCompositeScore(false, 0.8, 0.85, 0.5, 0.0);
        assertTrue(score > 0.5);
        assertTrue(score < 1.0);
    }

    /**
     * Helper: add a single entry to the loader by using loadFromStream.
     */
    private void addEntryToLoader(SanctionEntry entry) {
        String json = String.format(
                "[{\"id\":\"%s\",\"name\":\"%s\",\"aliases\":%s,\"entityType\":\"%s\"," +
                        "\"country\":\"%s\",\"listSource\":\"%s\",\"entryDate\":\"%s\"}]",
                entry.getId(),
                entry.getName(),
                aliasesToJson(entry.getAliases()),
                entry.getEntityType(),
                entry.getCountry(),
                entry.getListSource(),
                entry.getEntryDate().toString()
        );
        try {
            listLoader.loadFromStream(new java.io.ByteArrayInputStream(json.getBytes()));
        } catch (java.io.IOException e) {
            throw new RuntimeException("Failed to load test entry", e);
        }
    }

    private String aliasesToJson(List<String> aliases) {
        if (aliases == null || aliases.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < aliases.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(aliases.get(i)).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }
}
