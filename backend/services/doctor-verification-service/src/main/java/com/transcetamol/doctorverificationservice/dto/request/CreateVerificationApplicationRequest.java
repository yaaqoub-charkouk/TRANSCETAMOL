package com.transcetamol.doctorverificationservice.dto.request;

import com.transcetamol.doctorverificationservice.models.enums.ProfessionalCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CreateVerificationApplicationRequest {

    @NotNull
    private ProfessionalCategory professionalCategory;

    @NotBlank
    @Size(max = 255)
    private String licenseIssuingAuthority;

    @NotBlank
    @Size(min = 2, max = 2)
    @Pattern(regexp = "[A-Za-z]{2}", message = "must be an ISO-3166-1 alpha-2 country code")
    private String licenseIssuingCountry;

    @NotNull
    private LocalDate licenseIssuedOn;

    private LocalDate licenseExpiresOn;

    @Size(max = 2000)
    private String applicantNote;
}