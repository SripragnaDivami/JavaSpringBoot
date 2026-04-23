package com.divami.userexpensetracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.divami.userexpensetracker.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
	
}