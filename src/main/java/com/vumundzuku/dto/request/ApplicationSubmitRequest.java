package com.vumundzuku.dto.request;

import com.vumundzuku.dto.response.DocumentResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationSubmitRequest {

    @NotBlank(message = "ID number required")
    @Pattern(regexp = "^\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{4}[01]8\\d$")
    @Size(min = 13, max = 13, message = "ID Number must be 13 digits")
    private String idNumber;

    @NotEmpty(message = "At least one programme choice must be specified")
    private List<String> programme;

    @NotEmpty(message = "At least one University choice must be specified")
    private List<String> universityNames;

    @NotBlank(message = "Guardian full name is required")
    @Size(max = 100)
    private String guardianFullname;

    @NotBlank(message = "Guardian contact number is required")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone number must be a valid E.164 format (e.g. +27000000000)")
    private String guardianContactNumber;

    private List<DocumentResponse> documents;

    private String guardianEmail;

    private String address;
}
