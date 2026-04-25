package com.divami.familyleague.repository;

import com.divami.familyleague.entity.Role;
import com.divami.familyleague.entity.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
