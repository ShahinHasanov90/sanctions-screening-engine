package com.customs.sanctions.service;

import org.apache.commons.codec.language.DoubleMetaphone;
import org.apache.commons.codec.language.Soundex;
import org.springframework.stereotype.Service;

/**
 * Phonetic matching service using Soundex and Double Metaphone algorithms.
 *
 * Phonetic matching is critical for sanctions screening because names
 * may be transliterated from non-Latin scripts in multiple ways
 * (e.g., "Mohammed" / "Muhammad" / "Mohamed").
 */
@Service
public class PhoneticMatcher {

    private final Soundex soundex;
    private final DoubleMetaphone doubleMetaphone;

    public PhoneticMatcher() {
        this.soundex = new Soundex();
        this.doubleMetaphone = new DoubleMetaphone();
        this.doubleMetaphone.setMaxCodeLen(6);
    }

    /**
     * Check if two names match using Soundex encoding.
     *
     * @param name1 first name
     * @param name2 second name
     * @return true if Soundex codes match
     */
    public boolean soundexMatch(String name1, String name2) {
        if (name1 == null || name2 == null) {
            return false;
        }
        try {
            String code1 = soundex.encode(normalize(name1));
            String code2 = soundex.encode(normalize(name2));
            return code1.equals(code2);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Get the Soundex code for a name.
     *
     * @param name input name
     * @return Soundex code or empty string on failure
     */
    public String getSoundexCode(String name) {
        if (name == null) {
            return "";
        }
        try {
            return soundex.encode(normalize(name));
        } catch (IllegalArgumentException e) {
            return "";
        }
    }

    /**
     * Check if two names match using Double Metaphone encoding.
     * Checks both primary and alternate encodings for a broader match.
     *
     * @param name1 first name
     * @param name2 second name
     * @return true if any Metaphone codes match
     */
    public boolean doubleMetaphoneMatch(String name1, String name2) {
        if (name1 == null || name2 == null) {
            return false;
        }
        String n1 = normalize(name1);
        String n2 = normalize(name2);

        if (n1.isEmpty() || n2.isEmpty()) {
            return false;
        }

        String primary1 = doubleMetaphone.doubleMetaphone(n1, false);
        String primary2 = doubleMetaphone.doubleMetaphone(n2, false);
        String alternate1 = doubleMetaphone.doubleMetaphone(n1, true);
        String alternate2 = doubleMetaphone.doubleMetaphone(n2, true);

        // Match if any combination of primary/alternate codes align
        return matches(primary1, primary2)
                || matches(primary1, alternate2)
                || matches(alternate1, primary2)
                || matches(alternate1, alternate2);
    }

    /**
     * Get the Double Metaphone primary code for a name.
     *
     * @param name input name
     * @return Double Metaphone primary code or empty string
     */
    public String getDoubleMetaphoneCode(String name) {
        if (name == null) {
            return "";
        }
        String normalized = normalize(name);
        if (normalized.isEmpty()) {
            return "";
        }
        String code = doubleMetaphone.doubleMetaphone(normalized, false);
        return code != null ? code : "";
    }

    /**
     * Combined phonetic match: returns true if either Soundex or
     * Double Metaphone considers the names a match.
     *
     * @param name1 first name
     * @param name2 second name
     * @return true if phonetically similar
     */
    public boolean isPhoneticMatch(String name1, String name2) {
        return soundexMatch(name1, name2) || doubleMetaphoneMatch(name1, name2);
    }

    /**
     * Compute a phonetic similarity score (0.0 to 1.0).
     * Returns 1.0 for both-algorithm match, 0.5 for single-algorithm, 0.0 for none.
     */
    public double phoneticScore(String name1, String name2) {
        boolean sx = soundexMatch(name1, name2);
        boolean dm = doubleMetaphoneMatch(name1, name2);
        if (sx && dm) {
            return 1.0;
        } else if (sx || dm) {
            return 0.5;
        }
        return 0.0;
    }

    private String normalize(String input) {
        return input.replaceAll("[^a-zA-Z\\s]", "").trim();
    }

    private boolean matches(String code1, String code2) {
        return code1 != null && code2 != null && !code1.isEmpty() && code1.equals(code2);
    }
}
