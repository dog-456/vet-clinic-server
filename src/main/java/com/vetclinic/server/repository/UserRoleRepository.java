package com.vetclinic.server.repository;

import com.vetclinic.server.model.UserRole;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole, Integer> {

    Optional<UserRole> findByEmail(String email);

    List<UserRole> findByUserId(Integer userId);

    Optional<UserRole> findByUserIdAndRole_Name(Integer userId, String roleName);

    boolean existsByUserIdAndRole_Name(Integer userId, String roleName);
}