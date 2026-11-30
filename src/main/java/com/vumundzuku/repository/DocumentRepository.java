package com.vumundzuku.repository;

import com.vumundzuku.Enum.DocumentType;
import com.vumundzuku.entity.Documents;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<Documents, Long> {
/*
    List<Documents> findByUserId(Long userId);

    Optional<Documents> findByUserIdAndDocumentType(Long userId, DocumentType documentType);

    boolean existsByUserIdAndDocumentType(Long userId, DocumentType documentType);
8*/
}
