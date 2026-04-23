package com.divami.userexpensetracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.divami.userexpensetracker.entity.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
	
}