package com.transcetamol.userservice.dto;

import java.util.UUID;

public class SpecialtyResponse {

    private UUID id;
    private String name;
    private String description;
    private Integer displayOrder;
    private Boolean isActive;

    public SpecialtyResponse() {
    }

    public SpecialtyResponse(UUID id, String name, String description, Integer displayOrder, Boolean isActive) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.displayOrder = displayOrder;
        this.isActive = isActive;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
