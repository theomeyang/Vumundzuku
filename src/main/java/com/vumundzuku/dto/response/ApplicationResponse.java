package com.vumundzuku.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApplicationResponse {

    private Long applicationId;

    private List<String> programme;

    private String status;

    private LocalDateTime submittedAt;

    private List<DocumentResponse> documents;

    private List<String> universityNames;

    private String guardianContactNumber;

    private String guardianEmail;

    private String guardianFullname;

    private String address;
}
