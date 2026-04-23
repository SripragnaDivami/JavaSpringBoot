package com.divami.userexpensetracker.service;

import java.util.List;

import com.divami.userexpensetracker.dto.CategoryDTO;

/**
 * Service interface for managing expense categories.
 */
public interface CategoryService {

    CategoryDTO createCategory(CategoryDTO dto);
    List<CategoryDTO> getAllCategories();

    CategoryDTO getCategoryById(Long categoryId);
    CategoryDTO updateCategory(Long id, CategoryDTO dto);

    void deleteCategory(Long id);
}
