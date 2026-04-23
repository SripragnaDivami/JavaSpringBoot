package com.divami.userexpensetracker.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User profile data transfer object")
public class UserProfileDTO {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Auto-generated profile ID — do not send in POST/PUT")
    @JsonProperty(access = Access.READ_ONLY)
    private Long id;

    @Schema(description = "Home or work address", example = "123 Main St, New York")
    private String address;

    @Schema(description = "Contact phone number", example = "+1-555-0100")
    private String phoneNumber;

    @Schema(description = "Gender of the user", example = "Male")
    private String gender;

    @Schema(description = "Short bio of the user", example = "Software developer from New York")
    private String bio;

    @Schema(description = "ID of the user this profile belongs to", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Name of the user — returned in response only")
    @JsonProperty(access = Access.READ_ONLY)
    private String userName;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
}
