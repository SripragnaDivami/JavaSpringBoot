package com.divami.userexpensetracker.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.divami.userexpensetracker.dto.ExpenseDTO;
import com.divami.userexpensetracker.entity.Category;
import com.divami.userexpensetracker.entity.Expense;
import com.divami.userexpensetracker.entity.User;
import com.divami.userexpensetracker.exception.ResourceNotFoundException;
import com.divami.userexpensetracker.repository.CategoryRepository;
import com.divami.userexpensetracker.repository.ExpenseRepository;
import com.divami.userexpensetracker.repository.UserRepository;
import com.divami.userexpensetracker.service.BaseService;
import com.divami.userexpensetracker.service.ExpenseService;

@Service
public class ExpenseServiceImpl extends BaseService implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository,
                              UserRepository userRepository,
                              CategoryRepository categoryRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ExpenseDTO createExpense(ExpenseDTO dto) {
        logger.info("Creating new expense for userId: {}", dto.getUserId());
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> {
                    logger.warn("User not found with id: {}", dto.getUserId());
                    return new ResourceNotFoundException("User not found with id: " + dto.getUserId());
                });
        List<Category> categories = categoryRepository.findAllById(dto.getCategoryIds());
        if (categories.isEmpty()) {
            logger.warn("No valid categories found for ids: {}", dto.getCategoryIds());
            throw new ResourceNotFoundException("No categories found for the provided category ids");
        }
        Expense expense = new Expense();
        expense.setDescription(dto.getDescription());
        expense.setAmount(dto.getAmount());
        expense.setUser(user);
        expense.setCategories(categories);
        Expense saved = expenseRepository.save(expense);
        logger.info("Expense created successfully with id: {}", saved.getId());
        return mapToDTO(saved);
    }

    @Override
    public ExpenseDTO getExpenseById(Long id) {
        logger.info("Fetching expense by id: {}", id);
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Expense not found with id: {}", id);
                    return new ResourceNotFoundException("Expense not found with id: " + id);
                });
        logger.info("Expense found: {}", expense.getDescription());
        return mapToDTO(expense);
    }

    @Override
    public List<ExpenseDTO> getAllExpenses() {
        logger.info("Fetching all expenses");
        List<ExpenseDTO> expenses = expenseRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
        logger.info("Total expenses found: {}", expenses.size());
        return expenses;
    }

    @Override
    public ExpenseDTO updateExpense(Long id, ExpenseDTO dto) {
        logger.info("Updating expense with id: {}", id);
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Expense not found with id: {}", id);
                    return new ResourceNotFoundException("Expense not found with id: " + id);
                });
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> {
                    logger.warn("User not found with id: {}", dto.getUserId());
                    return new ResourceNotFoundException("User not found with id: " + dto.getUserId());
                });
        List<Category> categories = categoryRepository.findAllById(dto.getCategoryIds());
        if (categories.isEmpty()) {
            logger.warn("No valid categories found for ids: {}", dto.getCategoryIds());
            throw new ResourceNotFoundException("No categories found for the provided category ids");
        }
        expense.setDescription(dto.getDescription());
        expense.setAmount(dto.getAmount());
        expense.setUser(user);
        expense.setCategories(categories);
        Expense updated = expenseRepository.save(expense);
        logger.info("Expense updated successfully with id: {}", updated.getId());
        return mapToDTO(updated);
    }

    @Override
    public void deleteExpense(Long id) {
        logger.info("Deleting expense with id: {}", id);
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Expense not found with id: {}", id);
                    return new ResourceNotFoundException("Expense not found with id: " + id);
                });
        expenseRepository.delete(expense);
        logger.info("Expense deleted successfully with id: {}", id);
    }

    @Override
    public List<ExpenseDTO> getExpensesByUserId(Long userId) {
        logger.info("Fetching expenses for userId: {}", userId);
        List<Expense> expenses = expenseRepository.findByUserId(userId);
        if (expenses.isEmpty()) {
            logger.warn("No expenses found for userId: {}", userId);
            throw new ResourceNotFoundException("No expenses found for userId: " + userId);
        }
        logger.info("Total expenses found for userId {}: {}", userId, expenses.size());
        return expenses.stream().map(this::mapToDTO).toList();
    }

    @Override
    public List<ExpenseDTO> getExpensesByCategoryId(Long categoryId) {
        logger.info("Fetching expenses for categoryId: {}", categoryId);
        List<Expense> expenses = expenseRepository.findByCategories_CategoryId(categoryId);
        if (expenses.isEmpty()) {
            logger.warn("No expenses found for categoryId: {}", categoryId);
            throw new ResourceNotFoundException("No expenses found for categoryId: " + categoryId);
        }
        logger.info("Total expenses found for categoryId {}: {}", categoryId, expenses.size());
        return expenses.stream().map(this::mapToDTO).toList();
    }

    private ExpenseDTO mapToDTO(Expense expense) {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setId(expense.getId());
        dto.setDescription(expense.getDescription());
        dto.setAmount(expense.getAmount());
        dto.setUserId(expense.getUser().getId());
        dto.setUserName(expense.getUser().getName());
        dto.setCategoryIds(expense.getCategories().stream().map(Category::getCategoryId).toList());
        dto.setCategoryNames(expense.getCategories().stream().map(Category::getName).toList());
        return dto;
    }
}
