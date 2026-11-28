package com.ankit.HealthCare_Backend.usermanagement.user.repository;

import com.ankit.HealthCare_Backend.usermanagement.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{
    User findByEmail(String Email);
    boolean existsByEmail(String  email);

    @Query("select u.email from User u where u.id = :userId")
    String findEmailById(@Param("userId") Long userId);
}
