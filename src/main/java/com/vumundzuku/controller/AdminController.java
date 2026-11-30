package com.vumundzuku.controller;

import com.vumundzuku.dto.request.UpdateStatusRequest;
import com.vumundzuku.dto.response.ApplicationResponse;
import com.vumundzuku.services.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/applications")
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminController {

    private final ApplicationService applicationService;

    @GetMapping
    public ResponseEntity<List<ApplicationResponse>> getAllApplications() {
        return ResponseEntity.ok(applicationService.getAllApplications());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApplicationResponse> updateApplicationStatus(
            @PathVariable long id,
            @Valid @RequestBody UpdateStatusRequest applicationStatusRequest) {

        ApplicationResponse response = applicationService.updateApplication(id, applicationStatusRequest);
        return ResponseEntity.ok(response);
    }
}
