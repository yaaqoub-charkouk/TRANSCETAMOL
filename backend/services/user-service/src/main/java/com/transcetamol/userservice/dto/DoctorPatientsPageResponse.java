package com.transcetamol.userservice.dto;

import java.util.List;

public record DoctorPatientsPageResponse(
        List<DoctorPatientResponse> content,
        int number,
        int size,
        long totalElements,
        int totalPages) {
}
