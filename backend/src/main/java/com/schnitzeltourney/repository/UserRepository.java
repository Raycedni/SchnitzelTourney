package com.schnitzeltourney.repository;

import com.schnitzeltourney.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByNameContainingIgnoreCase(String name);

    @Query("SELECT DISTINCT u FROM User u LEFT JOIN u.nicknames n " +
           "WHERE LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(n) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<User> searchByNameOrNickname(@Param("search") String search);
}
