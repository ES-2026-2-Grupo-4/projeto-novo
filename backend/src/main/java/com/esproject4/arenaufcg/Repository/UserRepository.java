package com.esproject4.arenaufcg.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.esproject4.arenaufcg.Model.User;
import com.esproject4.arenaufcg.Model.UserRole;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmailAddress(String address);

    boolean existsByEmailAddress(String address);

    Optional<User> findByResetPasswordToken(String resetPasswordToken);

    List<User> findByRoleAndActiveTrueOrderByNameAsc(UserRole role);
}