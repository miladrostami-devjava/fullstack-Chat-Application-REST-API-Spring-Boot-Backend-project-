package com.onlinechat.domain.model;

import com.onlinechat.domain.model.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ChatUser {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password; // hashed password

    @Column(nullable = false, unique = true)
    private String email;

    @Column(unique = true)
    private String phoneNumber;


    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String gender;
    private String nationality;
    private String country;
    private String city;
    private String state;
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

    //@Enumerated(EnumType.STRING)
   // private Role role;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @ManyToMany(mappedBy = "participants")
    private Set<ChatRoom> rooms = new HashSet<>();

    private Instant lastActiveAt;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<com.onlinechat.domain.model.Role> roles = new HashSet<>();


    public void addRole(Role role) {
        this.roles.add(role);
        role.getUsers().add(this); // دوطرفه کردن ارتباط
    }



}
