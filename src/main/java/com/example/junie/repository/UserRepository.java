package com.example.junie.repository;

import com.example.junie.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @Query("SELECT u FROM User u WHERE u.employee.email = :email")
    Optional<User> findByEmployeeEmail(@Param("email") String email);

    boolean existsByEmployeeId(Long employeeId);
}
