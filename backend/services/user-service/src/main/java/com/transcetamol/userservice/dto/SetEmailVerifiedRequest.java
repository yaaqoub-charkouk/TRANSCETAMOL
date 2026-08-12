package com.transcetamol.userservice.dto;

public class SetEmailVerifiedRequest {

    private boolean verified;

    public SetEmailVerifiedRequest() {
    }

    public SetEmailVerifiedRequest(boolean verified) {
        this.verified = verified;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }
}
