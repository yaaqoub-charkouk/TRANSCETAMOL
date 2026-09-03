package com.transcetamol.doctorverificationservice.dto.request;

import com.transcetamol.doctorverificationservice.models.enums.VerificationDocumentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class AddVerificationDocumentRequest {

    @NotNull
    private UUID fileId;

    @NotNull
    private VerificationDocumentType documentType;

    @Size(max = 255)
    private String documentNumber;

    @Size(max = 255)
    private String issuingAuthority;

    @Size(min = 2, max = 2)
    @Pattern(regexp = "[A-Za-z]{2}", message = "must be an ISO-3166-1 alpha-2 country code")
    private String issuingCountry;

    private LocalDate issuedOn;

    private LocalDate expiresOn;
}