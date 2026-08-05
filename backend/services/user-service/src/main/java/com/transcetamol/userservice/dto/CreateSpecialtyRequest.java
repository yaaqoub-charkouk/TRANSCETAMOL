package com.transcetamol.userservice.dto;

public class CreateSpecialtyRequest {

    private String name;
    private String description;
    private Integer displayOrder;
    private Boolean isActive;

    public CreateSpecialtyRequest() {
    }

    public CreateSpecialtyRequest(String name, String description, Integer displayOrder, Boolean isActive) {
        this.name = name;
        this.description = description;
        this.displayOrder = displayOrder;
        this.isActive = isActive;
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
