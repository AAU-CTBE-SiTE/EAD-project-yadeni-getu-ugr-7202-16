package com.restaurant.menuinventoryservice.service;

import com.restaurant.menuinventoryservice.dto.CategoryRequest;
import com.restaurant.menuinventoryservice.dto.CategoryResponse;
import com.restaurant.menuinventoryservice.exception.ResourceNotFoundException;
import com.restaurant.menuinventoryservice.model.Category;
import com.restaurant.menuinventoryservice.repository.CategoryRepository;
import com.restaurant.menuinventoryservice.repository.FoodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final FoodRepository foodRepository;

    public CategoryService(CategoryRepository categoryRepository, FoodRepository foodRepository) {
        this.categoryRepository = categoryRepository;
        this.foodRepository = foodRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByName(request.name())) {
            throw new IllegalStateException("Category name already exists");
        }
        Category category = new Category();
        category.setName(request.name());
        category.setEnabled(request.enabled());
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category " + id + " not found"));
        category.setName(request.name());
        category.setEnabled(request.enabled());
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category " + id + " not found");
        }
        if (foodRepository.existsByCategoryId(id)) {
            throw new IllegalStateException("Cannot delete a category that still has foods");
        }
        categoryRepository.deleteById(id);
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.isEnabled());
    }
}