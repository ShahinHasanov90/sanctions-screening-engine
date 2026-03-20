package com.customs.sanctions.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the PhoneticMatcher service.
 */
class PhoneticMatcherTest {

    private PhoneticMatcher matcher;

    @BeforeEach
    void setUp() {
        matcher = new PhoneticMatcher();
    }

    @Test
    void testSoundexMatchIdenticalNames() {
        assertTrue(matcher.soundexMatch("Robert", "Robert"));
    }

    @Test
    void testSoundexMatchSimilarNames() {
        // Soundex groups phonetically similar names
        assertTrue(matcher.soundexMatch("Robert", "Rupert"));
    }

    @Test
    void testSoundexMatchDifferentNames() {
        assertFalse(matcher.soundexMatch("Robert", "Khalil"));
    }

    @Test
    void testSoundexNullHandling() {
        assertFalse(matcher.soundexMatch(null, "test"));
        assertFalse(matcher.soundexMatch("test", null));
        assertFalse(matcher.soundexMatch(null, null));
    }

    @Test
    void testDoubleMetaphoneMatchIdentical() {
        assertTrue(matcher.doubleMetaphoneMatch("Smith", "Smith"));
    }

    @Test
    void testDoubleMetaphoneMatchTransliterations() {
        // Metaphone handles spelling variations well
        assertTrue(matcher.doubleMetaphoneMatch("Schmidt", "Smith"));
    }

    @Test
    void testDoubleMetaphoneMatchDifferent() {
        assertFalse(matcher.doubleMetaphoneMatch("Johnson", "Petrov"));
    }

    @Test
    void testDoubleMetaphoneNullHandling() {
        assertFalse(matcher.doubleMetaphoneMatch(null, "test"));
        assertFalse(matcher.doubleMetaphoneMatch("test", null));
    }

    @Test
    void testIsPhoneticMatchCombined() {
        // Should return true if either algorithm matches
        assertTrue(matcher.isPhoneticMatch("Robert", "Rupert"));
        assertFalse(matcher.isPhoneticMatch("Alpha", "Zulu"));
    }

    @Test
    void testPhoneticScoreBothMatch() {
        // Identical names should score high on both algorithms
        double score = matcher.phoneticScore("Viktor", "Viktor");
        assertEquals(1.0, score, 0.01);
    }

    @Test
    void testPhoneticScoreNoMatch() {
        double score = matcher.phoneticScore("Alpha", "Zulu");
        assertEquals(0.0, score, 0.01);
    }

    @Test
    void testGetSoundexCode() {
        String code = matcher.getSoundexCode("Robert");
        assertNotNull(code);
        assertFalse(code.isEmpty());
        assertEquals(code, matcher.getSoundexCode("Rupert"));
    }

    @Test
    void testGetSoundexCodeNull() {
        assertEquals("", matcher.getSoundexCode(null));
    }

    @Test
    void testGetDoubleMetaphoneCode() {
        String code = matcher.getDoubleMetaphoneCode("Smith");
        assertNotNull(code);
        assertFalse(code.isEmpty());
    }

    @Test
    void testGetDoubleMetaphoneCodeNull() {
        assertEquals("", matcher.getDoubleMetaphoneCode(null));
    }
}
