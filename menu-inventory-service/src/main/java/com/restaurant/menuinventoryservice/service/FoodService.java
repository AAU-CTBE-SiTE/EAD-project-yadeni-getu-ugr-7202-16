package com.restaurant.menuinventoryservice.service;

import com.restaurant.menuinventoryservice.dto.FoodRequest;
import com.restaurant.menuinventoryservice.dto.FoodResponse;
import com.restaurant.menuinventoryservice.dto.PageResponse;
import com.restaurant.menuinventoryservice.exception.ResourceNotFoundException;
import com.restaurant.menuinventoryservice.model.Category;
import com.restaurant.menuinventoryservice.model.Food;
import com.restaurant.menuinventoryservice.repository.CategoryRepository;
import com.restaurant.menuinventoryservice.repository.FoodRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FoodService {

    private final FoodRepository foodRepository;
    private final CategoryRepository categoryRepository;

    public FoodService(FoodRepository foodRepository, CategoryRepository categoryRepository) {
        this.foodRepository = foodRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<FoodResponse> search(String name, Long categoryId, Boolean available, int page, int size) {
        Page<Food> result = foodRepository.search(name, categoryId, available,
                PageRequest.of(page, size, Sort.by("name")));
        return new PageResponse<>(result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public FoodResponse findById(Long id) {
        return toResponse(getFood(id));
    }

    @Transactional
    public FoodResponse create(FoodRequest request) {
        Food food = new Food();
        apply(food, request);
        return toResponse(foodRepository.save(food));
    }

    @Transactional
    public FoodResponse update(Long id, FoodRequest request) {
        Food food = getFood(id);
        apply(food, request);
        return toResponse(foodRepository.save(food));
    }

    @Transactional
    public FoodResponse setAvailability(Long id, boolean available) {
        Food food = getFood(id);
        food.setAvailable(available);
        return toResponse(foodRepository.save(food));
    }

    @Transactional
    public void delete(Long id) {
        if (!foodRepository.existsById(id)) {
            throw new ResourceNotFoundException("Food " + id + " not found");
        }
        foodRepository.deleteById(id);
    }

    private Food getFood(Long id) {
        return foodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food " + id + " not found"));
    }

    private void apply(Food food, FoodRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category " + request.categoryId() + " not found"));
        food.setName(request.name());
        food.setDescription(request.description());
        food.setPrice(request.price());
        food.setImageUrl(request.imageUrl());
        food.setAvailable(request.available());
        food.setCategory(category);
    }

    private FoodResponse toResponse(Food f) {
        return new FoodResponse(f.getId(), f.getName(), f.getDescription(), f.getPrice(), f.getImageUrl(),
                f.isAvailable(), f.getCategory().getId(), f.getCategory().getName());
    }
}