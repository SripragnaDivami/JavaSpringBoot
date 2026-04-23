package com.divami.userexpensetracker.service;

import java.util.List;

import com.divami.userexpensetracker.dto.ExpenseDTO;

/**
 * Service interface for managing user expenses.
 */
public interface ExpenseService {


    ExpenseDTO createExpense(ExpenseDTO dto);


    ExpenseDTO getExpenseById(Long id);
    List<ExpenseDTO> getAllExpenses();
    ExpenseDTO updateExpense(Long id, ExpenseDTO dto);
    void deleteExpense(Long id);
    List<ExpenseDTO> getExpensesByUserId(Long userId);

    List<ExpenseDTO> getExpensesByCategoryId(Long categoryId);
}
