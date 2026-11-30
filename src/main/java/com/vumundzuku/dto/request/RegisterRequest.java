package com.vumundzuku.dto.request;

import com.vumundzuku.Enum.Gender;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must not exceed 50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must not exceed 50 characters")
    private String lastName;

    @NotBlank(message = "Email required")
    @Email(message = "Invalid email address format")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone number must be a valid E.164 format (e.g. +27000000000)")
    private String phone;

    @NotBlank(message = "password is required")
    @Size(min = 8, max = 200, message = "password must be 8 characters and more" )
    private String password;

    @NotBlank(message = "ID number required")
    @Pattern(regexp = "^\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{4}[01]8\\d$")
    @Size(min = 13, max = 13, message = "ID Number must be 13 digits")
    private String idNumber;

    @NotNull(message = "Date of birth is required")
    private Date dateOfBirth;

    private Gender gender;

}
