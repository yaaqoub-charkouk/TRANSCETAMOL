package com.transcetamol.doctorverificationservice.dto.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSummarySnapshot {

    private UUID id;
    @com.fasterxml.jackson.annotation.JsonAlias("firstName")
    private String firstname;
    @com.fasterxml.jackson.annotation.JsonAlias("lastName")
    private String lastname;
    private String email;
    private UUID profilePictureId;

    public String fullName() {
        String name = (java.util.Objects.toString(firstname, "") + " " + java.util.Objects.toString(lastname, "")).trim();
        return name.isEmpty() ? null : name;
    }
}
