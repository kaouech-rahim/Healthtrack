package com.healthtrack.repository;

import com.healthtrack.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndUserIDNot(String email, Integer userId);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.medecin LEFT JOIN FETCH u.patient WHERE u.email = :email")
    Optional<User> findByEmailWithRelations(@Param("email") String email);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.medecin LEFT JOIN FETCH u.patient WHERE u.userID = :id")
    Optional<User> findByIdWithRelations(@Param("id") Integer id);
}
