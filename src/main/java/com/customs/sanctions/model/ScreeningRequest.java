package com.customs.sanctions.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request payload for screening an entity against sanctions lists.
 */
public class ScreeningRequest {

    @JsonProperty("entityName")
    private String entityName;

    @JsonProperty("entityType")
    private EntityType entityType;

    @JsonProperty("country")
    private String country;

    public ScreeningRequest() {
    }

    public ScreeningRequest(String entityName, EntityType entityType, String country) {
        this.entityName = entityName;
        this.entityType = entityType;
        this.country = country;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public void setEntityType(EntityType entityType) {
        this.entityType = entityType;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public enum EntityType {
        INDIVIDUAL,
        ORGANIZATION,
        VESSEL,
        AIRCRAFT
    }
}
