package com.restaurant.menuinventoryservice.config;

import com.restaurant.menuinventoryservice.model.Category;
import com.restaurant.menuinventoryservice.model.Food;
import com.restaurant.menuinventoryservice.repository.CategoryRepository;
import com.restaurant.menuinventoryservice.repository.FoodRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedMenu(CategoryRepository categories, FoodRepository foods) {
        return args -> {
            if (categories.count() > 0) return;
            Category traditional = save(categories, "Traditional");
            Category fastFood = save(categories, "Fast Food");
            Category italian = save(categories, "Italian");
            Category drinks = save(categories, "Drinks");
            food(foods, traditional, "Doro Wot", "Spicy chicken stew with egg", "350");
            food(foods, traditional, "Tibs", "Sauteed beef with onions and peppers", "400");
            food(foods, fastFood, "Pizza", "Cheese pizza", "500");
            food(foods, fastFood, "Burger", "Beef burger with fries", "300");
            food(foods, italian, "Pasta", "Pasta with tomato sauce", "280");
            food(foods, drinks, "Juice", "Fresh fruit juice", "100");
        };
    }

    private Category save(CategoryRepository repo, String name) {
        Category c = new Category();
        c.setName(name);
        return repo.save(c);
    }

    private void food(FoodRepository repo, Category category, String name, String description, String price) {
        Food f = new Food();
        f.setName(name);
        f.setDescription(description);
        f.setPrice(new BigDecimal(price));
        f.setCategory(category);
        repo.save(f);
    }
}