package com.transcetamol.userservice.dto;

public class UpdateDoctorPatientRequest {

    private Boolean primaryDoctor;

    public UpdateDoctorPatientRequest() {
    }

    public UpdateDoctorPatientRequest(Boolean primaryDoctor) {
        this.primaryDoctor = primaryDoctor;
    }

    public Boolean getPrimaryDoctor() {
        return primaryDoctor;
    }

    public void setPrimaryDoctor(Boolean primaryDoctor) {
        this.primaryDoctor = primaryDoctor;
    }
}
