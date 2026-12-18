package com.example.rewang.repository;

import com.example.rewang.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Integer> {
        Optional<User> findByEmail(String email);

        @Query("""
                        SELECT u FROM User u
                        WHERE (:keyword IS NULL
                               OR LOWER(u.nama)  LIKE LOWER(CONCAT('%', :keyword, '%'))
                               OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
                          AND (:roleId IS NULL OR u.role.id = :roleId)
                          AND (:active IS NULL OR u.active = :active)
                        """)
        Page<User> cari(@Param("keyword") String keyword,
                        @Param("roleId") Integer roleId,
                        @Param("active") Boolean active,
                        Pageable pageable);

        boolean existsByEmail(String email);
}
