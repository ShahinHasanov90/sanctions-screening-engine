package com.customs.sanctions.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single entry on a sanctions list.
 */
public class SanctionEntry {

    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("aliases")
    private List<String> aliases = new ArrayList<>();

    @JsonProperty("entityType")
    private String entityType;

    @JsonProperty("country")
    private String country;

    @JsonProperty("listSource")
    private String listSource;

    @JsonProperty("entryDate")
    private LocalDate entryDate;

    @JsonProperty("program")
    private String program;

    @JsonProperty("remarks")
    private String remarks;

    public SanctionEntry() {
    }

    public SanctionEntry(String id, String name, List<String> aliases, String entityType,
                         String country, String listSource, LocalDate entryDate) {
        this.id = id;
        this.name = name;
        this.aliases = aliases != null ? aliases : new ArrayList<>();
        this.entityType = entityType;
        this.country = country;
        this.listSource = listSource;
        this.entryDate = entryDate;
    }

    /**
     * Returns all searchable names (primary name + aliases).
     */
    public List<String> getAllNames() {
        List<String> allNames = new ArrayList<>();
        allNames.add(name);
        allNames.addAll(aliases);
        return allNames;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getAliases() {
        return aliases;
    }

    public void setAliases(List<String> aliases) {
        this.aliases = aliases;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getListSource() {
        return listSource;
    }

    public void setListSource(String listSource) {
        this.listSource = listSource;
    }

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
