package com.onlinechat.domain.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class UserRegistrationDTO {

    @NotBlank
    @Size(min = 3, max = 30)
    private String username;
    @NotBlank
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;
    @NotBlank
    @Email
    private String email;
    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Invalid phone number format")
    private String phoneNumber;
    private String firstName;
    private String lastName;
    @Past
    private LocalDate dateOfBirth;
    private String gender;
    private String nationality;
    private String country;
    private String city;
    private String state;
    private String status;
    private String postalCode;
    private String addressLine1;
    private String addressLine2;
    private String profileImageUrl;
    private String biography;
    private String jobTitle;
    private String company;
    private String website;
    private String socialFacebook;
    private String socialTwitter;
    private String socialLinkedIn;
    private String socialInstagram;
    private String language;
    private String timezone;
}
