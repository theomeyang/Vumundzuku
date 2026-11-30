package com.vumundzuku.entity;

import com.vumundzuku.Enum.ApplicationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "applications")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column( name = "application_id")
    private Long applicationId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "application_status", nullable = false)
    private ApplicationStatus status;

    @Column(name = "admin_notes", columnDefinition = "TEXT")
    private String adminNotes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "guardian_fullname", nullable = false)
    private String guardianFullname;

    @Column(name = "guardian_contact_number", nullable = false)
    private String guardianContactNumber;

    @Column(name = "guardian_email")
    private String guardianEmail;

    @Column(name = "address")
    private String address;

    @Builder.Default
    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Documents> documents = new ArrayList<>();

    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "application_universities", joinColumns = @JoinColumn(name = "application_id"))
    @Column(name = "university_name", nullable = false)
    private List<String> universityNames = new ArrayList<>();

    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "application_courses", joinColumns = @JoinColumn(name = "application_id"))
    @Column(name = "course_name", nullable = false)
    private List<String> courseNames = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

}

