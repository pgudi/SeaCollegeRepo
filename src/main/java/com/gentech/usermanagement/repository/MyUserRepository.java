package com.gentech.usermanagement.repository;

import java.util.Optional;

import com.gentech.usermanagement.entity.MyUser;
import org.springframework.data.jpa.repository.JpaRepository;



public interface MyUserRepository extends JpaRepository<MyUser, Long>{
    boolean existsByUsername(String username);
    Optional<MyUser> findByUsername(String username);
}
