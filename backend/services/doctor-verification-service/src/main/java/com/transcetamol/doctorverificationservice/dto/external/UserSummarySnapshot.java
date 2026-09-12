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
    private String firstname;
    private String lastname;
    private String email;
    private UUID profilePictureId;
}