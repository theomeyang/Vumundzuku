package com.vumundzuku.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DocumentResponse {

    private Long documentId;

    private String fileName;

    private String fileType;

    private String downloadUrl;

    private LocalDateTime submittedAt;
}
