package com.vumundzuku.services;

import com.vumundzuku.Enum.ApplicationStatus;
import com.vumundzuku.Enum.DocumentType;
import com.vumundzuku.Enum.RoleType;
import com.vumundzuku.dto.request.ApplicationSubmitRequest;
import com.vumundzuku.dto.request.UpdateStatusRequest;
import com.vumundzuku.dto.response.ApplicationResponse;
import com.vumundzuku.dto.response.DocumentResponse;
import com.vumundzuku.entity.Application;
import com.vumundzuku.entity.Documents;
import com.vumundzuku.entity.User;
import com.vumundzuku.exception.BadRequestException;
import com.vumundzuku.exception.ResourceNotFoundException;
import com.vumundzuku.repository.ApplicationRepository;
import com.vumundzuku.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    //private final NotificationService notificationService;
    private final FileStorageService fileStorageService;

    private ApplicationResponse mapToResponse(Application application) {
        List<DocumentResponse> documentResponses = application.getDocuments() == null
                ? Collections.emptyList()
                : application.getDocuments().stream()
                .map(doc -> DocumentResponse.builder()
                        .documentId(doc.getDocumentId())
                        .fileName(doc.getFileName())
                        .fileType(doc.getDocumentType() != null ? doc.getDocumentType().name() : null)
                        .downloadUrl("/api/v1/documents/download/" + application.getUser().getId() + "/" + doc.getFileName())
                        .submittedAt(application.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        return ApplicationResponse.builder()
                .applicationId(application.getApplicationId())
                .status(String.valueOf(application.getStatus()))
                .programme(application.getCourseNames())
                .universityNames(application.getUniversityNames())
                .submittedAt(application.getCreatedAt())
                .guardianContactNumber(application.getGuardianContactNumber())
                .guardianEmail(application.getGuardianEmail())
                .guardianFullname(application.getGuardianFullname())
                .address(application.getAddress())
                .documents(documentResponses)
                .build();
    }

    @Transactional
    public ApplicationResponse createApplication(String userEmail, ApplicationSubmitRequest applicationSubmitRequest, List<MultipartFile> files) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        if (applicationRepository.existsByUserId(user.getId())) {
            throw new BadRequestException("An application already exists for this user.");
        }

        Application application = Application.builder()
                .user(user)
                .status(ApplicationStatus.IN_PROGRESS)
                .address(applicationSubmitRequest.getAddress())
                .guardianFullname(applicationSubmitRequest.getGuardianFullname())
                .guardianEmail(applicationSubmitRequest.getGuardianEmail())
                .guardianContactNumber(applicationSubmitRequest.getGuardianContactNumber())
                .courseNames(applicationSubmitRequest.getProgramme())
                .universityNames(applicationSubmitRequest.getUniversityNames())
                .documents(new ArrayList<>())
                .build();

        if (files != null && !files.isEmpty()) {
            String subDirectory = String.valueOf(user.getId());
            for (MultipartFile file : files) {
                if (file == null || file.isEmpty()) {
                    continue;
                }
                String storedFileName = fileStorageService.storeFile(file, subDirectory);
                Documents document = Documents.builder()
                        .application(application)
                        .documentType(DocumentType.ID_COPY)
                        .fileName(storedFileName)
                        .build();
                application.getDocuments().add(document);
            }
        }

        Application savedApplication = applicationRepository.save(application);
        return mapToResponse(savedApplication);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getApplicationById(Long applicationId, String userEmail) {

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        User requester = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        boolean isOwner = application.getUser().getId().equals(requester.getId());
        boolean isAdmin = requester.getRole() == RoleType.ADMIN;

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to view this application.");
        }

        return mapToResponse(application);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getUserApplications(String userEmail) {

        return applicationRepository.findByUserEmail(userEmail).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getAllApplications() {

        return applicationRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ApplicationResponse updateApplication(Long applicationId, UpdateStatusRequest updateStatusRequest) {

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        ApplicationStatus newStatus;
        try {
            newStatus = ApplicationStatus.valueOf(updateStatusRequest.getStatus().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid application status: " + updateStatusRequest.getStatus());
        }

        application.setStatus(newStatus);
        application.setAdminNotes(updateStatusRequest.getRemarks());

        Application updatedApplication = applicationRepository.save(application);
        return mapToResponse(updatedApplication);
    }
}
