package com.api.demo.repo;

import com.api.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepo extends JpaRepository<User, Long> {

    boolean existsByUser(String user);

    Optional<User> findByUserAndPass(String user, String pass);
}
