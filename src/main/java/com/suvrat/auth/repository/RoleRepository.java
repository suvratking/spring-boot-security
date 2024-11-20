package com.suvrat.auth.repository;

import com.suvrat.auth.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    <T> Optional<T> findByRoleCode(String code, Class<T> type);
}
