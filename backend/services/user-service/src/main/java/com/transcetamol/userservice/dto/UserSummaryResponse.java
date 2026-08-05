package com.transcetamol.userservice.dto;

import java.util.UUID;

public class UserSummaryResponse {

    private UUID id;
    private String firstname;
    private String lastname;
    private String email;
    private UUID profilePictureId;

    public UserSummaryResponse() {
    }

    public UserSummaryResponse(UUID id, String firstname, String lastname, String email, UUID profilePictureId) {
        this.id = id;
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.profilePictureId = profilePictureId;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UUID getProfilePictureId() {
        return profilePictureId;
    }

    public void setProfilePictureId(UUID profilePictureId) {
        this.profilePictureId = profilePictureId;
    }
}
