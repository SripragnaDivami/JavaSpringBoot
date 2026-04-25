package com.divami.familyleague.repository;

import com.divami.familyleague.entity.UserRole;
import com.divami.familyleague.entity.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    List<UserRole> findByUserId(Long userId);

    boolean existsByUserIdAndRoleId(Long userId, Long roleId);

    @Modifying
    @Query("DELETE FROM UserRole ur WHERE ur.user.id = :userId AND ur.role.name = :roleName")
    void deleteByUserIdAndRoleName(@Param("userId") Long userId, @Param("roleName") RoleName roleName);
}
