
package com.example.rewang.repository;

import com.example.rewang.entity.Role;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Integer> {

    Optional<Role> findByNamaRoleIgnoreCase(String namaRole);

}
