package com.customs.sanctions.service;

import com.customs.sanctions.model.SanctionEntry;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Loads and manages sanctions list entries from JSON data files.
 * Supports multiple list sources (OFAC SDN, EU, UN) and provides
 * lookup functionality for the screening engine.
 */
@Service
public class SanctionListLoader {

    private static final Logger log = LoggerFactory.getLogger(SanctionListLoader.class);

    private final ObjectMapper objectMapper;
    private final List<SanctionEntry> allEntries = new ArrayList<>();
    private final Map<String, List<SanctionEntry>> entriesBySource = new HashMap<>();

    @Value("${screening.data.path:data/sample_sanctions.json}")
    private String dataPath;

    public SanctionListLoader() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @PostConstruct
    public void loadLists() {
        loadFromClasspath(dataPath);
        log.info("Loaded {} total sanctions entries from {} sources",
                allEntries.size(), entriesBySource.keySet().size());
        entriesBySource.forEach((source, entries) ->
                log.info("  {} -- {} entries", source, entries.size()));
    }

    /**
     * Load sanctions entries from a classpath JSON resource.
     *
     * @param resourcePath classpath resource path
     */
    public void loadFromClasspath(String resourcePath) {
        try {
            ClassPathResource resource = new ClassPathResource(resourcePath);
            try (InputStream is = resource.getInputStream()) {
                List<SanctionEntry> entries = objectMapper.readValue(is,
                        new TypeReference<List<SanctionEntry>>() {});
                addEntries(entries);
            }
        } catch (IOException e) {
            log.error("Failed to load sanctions list from {}: {}", resourcePath, e.getMessage());
        }
    }

    /**
     * Load sanctions entries from a JSON input stream.
     *
     * @param inputStream JSON data stream
     * @throws IOException if parsing fails
     */
    public void loadFromStream(InputStream inputStream) throws IOException {
        List<SanctionEntry> entries = objectMapper.readValue(inputStream,
                new TypeReference<List<SanctionEntry>>() {});
        addEntries(entries);
    }

    private void addEntries(List<SanctionEntry> entries) {
        allEntries.addAll(entries);
        for (SanctionEntry entry : entries) {
            entriesBySource
                    .computeIfAbsent(entry.getListSource(), k -> new ArrayList<>())
                    .add(entry);
        }
    }

    /**
     * Get all loaded sanctions entries.
     */
    public List<SanctionEntry> getAllEntries() {
        return Collections.unmodifiableList(allEntries);
    }

    /**
     * Get entries filtered by list source.
     *
     * @param source list source identifier (e.g. "OFAC_SDN", "EU", "UN")
     * @return entries from that source, or empty list
     */
    public List<SanctionEntry> getEntriesBySource(String source) {
        return Collections.unmodifiableList(
                entriesBySource.getOrDefault(source, Collections.emptyList()));
    }

    /**
     * Get the names of all loaded list sources.
     */
    public Set<String> getLoadedSources() {
        return Collections.unmodifiableSet(entriesBySource.keySet());
    }

    /**
     * Get summary of loaded lists: source name to entry count.
     */
    public Map<String, Integer> getListSummary() {
        return entriesBySource.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().size()));
    }

    /**
     * Get total count of loaded entries.
     */
    public int getTotalEntryCount() {
        return allEntries.size();
    }

    /**
     * Clear all loaded entries (useful for reloading).
     */
    public void clearAll() {
        allEntries.clear();
        entriesBySource.clear();
    }
}
