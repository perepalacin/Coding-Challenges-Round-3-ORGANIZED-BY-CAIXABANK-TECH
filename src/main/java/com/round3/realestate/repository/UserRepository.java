package com.round3.realestate.repository;

import com.round3.realestate.entity.UserDao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<UserDao, Long> {
    UserDao findByUsername(String username);
    UserDao findByEmail(String email);
}
