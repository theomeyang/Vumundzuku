package com.vumundzuku.controller;

import com.vumundzuku.dto.request.ApplicationSubmitRequest;
import com.vumundzuku.dto.response.ApplicationResponse;
import com.vumundzuku.services.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApplicationResponse> createApplication(
            Authentication authentication, @Valid @RequestPart("request")ApplicationSubmitRequest applicationSubmitRequest,
            @RequestPart(value = "files", required = false) List<MultipartFile> files
            )
    {
        String userEmail = authentication.getName();

        ApplicationResponse applicationResponse = applicationService.createApplication(userEmail, applicationSubmitRequest, files);

        return new  ResponseEntity<>(applicationResponse, HttpStatus.CREATED);
    }


    @GetMapping
    public ResponseEntity<List<ApplicationResponse>> getAllApplications(Authentication authentication) {

        String userEmail = authentication.getName();

        List<ApplicationResponse> response = applicationService.getUserApplications(userEmail);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getApplicationById(@PathVariable Long id, Authentication authentication) {

        String userEmail = authentication.getName();
        ApplicationResponse applicationResponse = applicationService.getApplicationById(id, userEmail);
        return ResponseEntity.ok(applicationResponse);
    }
}


