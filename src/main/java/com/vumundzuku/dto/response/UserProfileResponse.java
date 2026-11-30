package com.vumundzuku.dto.response;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {

    private Long userId;

    private String firstName;

    private String lastName;

    private String email;

    private String phoneNumber;

    private String address;

    private String role;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String guardianFullname;

    private String guardianContactNumber;


    private String guardianEmail;
}
