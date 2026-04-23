package com.divami.userexpensetracker.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.divami.userexpensetracker.dto.CategoryDTO;
import com.divami.userexpensetracker.entity.Category;
import com.divami.userexpensetracker.exception.ResourceNotFoundException;
import com.divami.userexpensetracker.repository.CategoryRepository;
import com.divami.userexpensetracker.service.BaseService;
import com.divami.userexpensetracker.service.CategoryService;

@Service
public class CategoryServiceImpl extends BaseService implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO dto) {
        logger.info("Creating new category with name: {}", dto.getName());
        Category category = new Category();
        category.setName(dto.getName());
        Category saved = categoryRepository.save(category);
        logger.info("Category created successfully with id: {}", saved.getCategoryId());
        return mapToDTO(saved);
    }

    @Override
    public List<CategoryDTO> getAllCategories() {
        logger.info("Fetching all categories");
        List<CategoryDTO> categories = categoryRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
        logger.info("Total categories found: {}", categories.size());
        return categories;
    }

    @Override
    public CategoryDTO getCategoryById(Long id) {
        logger.info("Fetching category by id: {}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Category not found with id: {}", id);
                    return new ResourceNotFoundException("Category not found with id: " + id);
                });
        logger.info("Category found: {}", category.getName());
        return mapToDTO(category);
    }

    @Override
    public CategoryDTO updateCategory(Long id, CategoryDTO dto) {
        logger.info("Updating category with id: {}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Category not found with id: {}", id);
                    return new ResourceNotFoundException("Category not found with id: " + id);
                });
        category.setName(dto.getName());
        Category updated = categoryRepository.save(category);
        logger.info("Category updated successfully with id: {}", updated.getCategoryId());
        return mapToDTO(updated);
    }

    @Override
    public void deleteCategory(Long id) {
        logger.info("Deleting category with id: {}", id);
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Category not found with id: {}", id);
                    return new ResourceNotFoundException("Category not found with id: " + id);
                });
        categoryRepository.delete(category);
        logger.info("Category deleted successfully with id: {}", id);
    }

    private CategoryDTO mapToDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getCategoryId());
        dto.setName(category.getName());
        return dto;
    }
}
