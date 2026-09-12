package com.transcetamol.doctorverificationservice.dto.request;

import com.transcetamol.doctorverificationservice.models.enums.DocumentReviewStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewVerificationDocumentRequest {

    @NotNull
    private DocumentReviewStatus status;

    @Size(max = 2000)
    private String comment;
}