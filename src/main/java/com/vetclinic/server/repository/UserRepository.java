package com.vetclinic.server.repository;

import com.vetclinic.server.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByPhone(String phone);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Integer id);

    @Query("""
        SELECT DISTINCT u
        FROM User u
        JOIN UserRole ur ON ur.user.id = u.id
        WHERE ur.role.name = :roleName
          AND (:lastName IS NULL OR :lastName = '' OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :lastName, '%')))
          AND (:phone IS NULL OR :phone = '' OR u.phone LIKE CONCAT('%', :phone, '%'))
        ORDER BY u.lastName ASC, u.firstName ASC
        """)
    List<User> searchByRoleAndFilters(
        @Param("roleName") String roleName,
        @Param("lastName") String lastName,
        @Param("phone") String phone
    );
}