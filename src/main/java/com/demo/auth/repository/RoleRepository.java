package com.demo.auth.repository;

import com.demo.auth.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    <T> Optional<T> findByRoleCode(String code, Class<T> type);
}
