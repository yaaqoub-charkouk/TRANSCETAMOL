package com.transcetamol.userservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class SpecialtyResponse {

    private UUID id;
    private String name;
    private String description;
    private Integer displayOrder;
    private Boolean isActive;
}
