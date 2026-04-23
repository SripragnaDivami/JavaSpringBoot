package com.divami.userexpensetracker.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.divami.userexpensetracker.entity.Expense;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
	 List<Expense> findByUserId(Long userId);

	 List<Expense> findByCategories_CategoryId(Long categoryId);
}