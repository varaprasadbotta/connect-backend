package com.connect.user.dto.request;

import com.fasterxml.jackson.annotation.JsonSetter;

import jakarta.validation.constraints.Size;

public class UpdateUserRequest {

    @Size(min = 1, max = 80)
    private String displayName;

    @Size(max = 160)
    private String bio;

    private boolean displayNamePresent;
    private boolean bioPresent;

    @JsonSetter
    public void setDisplayName(String displayName) {
        this.displayName = displayName == null ? null : displayName.strip();
        displayNamePresent = true;
    }

    @JsonSetter
    public void setBio(String bio) {
        this.bio = bio;
        bioPresent = true;
    }

    public String displayName() {
        return displayName;
    }

    public String bio() {
        return bio;
    }

    public boolean hasDisplayName() {
        return displayNamePresent;
    }

    public boolean hasBio() {
        return bioPresent;
    }
}
