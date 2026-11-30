package com.vumundzuku.repository;

import com.vumundzuku.Enum.ApplicationStatus;
import com.vumundzuku.dto.response.ApplicationResponse;
import com.vumundzuku.entity.Application;
import com.vumundzuku.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    @Query("SELECT a FROM Application a WHERE a.user.id = :userId")
    List<Application> findByUserId(@Param("userId") Long userId);

    Optional<Application> findByUserEmail(String email);

    boolean existsByUserId(Long userId);

    Page<Application> findByStatus(ApplicationStatus status, Pageable pageable);

    @Query("""
    SELECT a FROM Application a
    JOIN a.user u
    WHERE (:status IS NULL OR a.status = :status)
    AND (:searchTerm IS NULL OR LOWER(CONCAT(u.firstName,' ',u.lastName)) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
     OR u.idNumber LIKE CONCAT('%', :searchTerm, '%')
      OR LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')))
""")
    Page<Application> searchApplicationForAdmin(@Param("status") ApplicationStatus status, @Param("searchTerm") String searchTerm, Pageable pageable);


}
