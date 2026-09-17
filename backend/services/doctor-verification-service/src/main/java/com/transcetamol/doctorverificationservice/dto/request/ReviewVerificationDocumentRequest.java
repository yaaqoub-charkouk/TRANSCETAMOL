package com.transcetamol.doctorverificationservice.dto.request;

import com.transcetamol.doctorverificationservice.models.enums.DocumentReviewStatus;
import jakarta.validation.constraints.AssertTrue;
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

    @AssertTrue(message = "status must be ACCEPTED or REJECTED")
    public boolean isAllowedStatus() {
        return status == DocumentReviewStatus.ACCEPTED || status == DocumentReviewStatus.REJECTED;
    }

    @AssertTrue(message = "comment is required when rejecting a document")
    public boolean isCommentValidForStatus() {
        return status != DocumentReviewStatus.REJECTED || (comment != null && !comment.isBlank());
    }
}
