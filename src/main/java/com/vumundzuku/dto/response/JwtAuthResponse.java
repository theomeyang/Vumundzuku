package com.vumundzuku.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JwtAuthResponse {

    private String token;

    @Builder.Default
    private String tokenType = "Bearer";

    private String userId;

    private String email;

    private String firstName;

    private String lastName;

    private String role;

    private String idNumber;

}
