package com.vumundzuku.repository;

import com.vumundzuku.Enum.RoleType;
import com.vumundzuku.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByIdNumber(String idNumber);

    boolean existsByEmail(String email);

    boolean existsByIdNumber(String idNumber);

    Page<User> findByRole(RoleType role, Pageable pageable);
}
