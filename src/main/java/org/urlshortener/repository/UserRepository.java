package org.urlshortener.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.urlshortener.dtos.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Integer> {

    Optional<User> findByUserName(String userName);
    boolean existsByUserName(String name);
}
