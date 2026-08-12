package com.transcetamol.userservice.dto;

public class SetPhoneVerifiedRequest {

    private boolean verified;

    public SetPhoneVerifiedRequest() {
    }

    public SetPhoneVerifiedRequest(boolean verified) {
        this.verified = verified;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }
}
