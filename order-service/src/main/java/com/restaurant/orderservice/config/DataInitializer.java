package com.restaurant.orderservice.config;

import com.restaurant.orderservice.model.RestaurantTable;
import com.restaurant.orderservice.repository.TableRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedTables(TableRepository repository) {
        return args -> {
            if (repository.count() > 0) return;
            int[] capacities = {2, 2, 4, 4, 6};
            for (int i = 0; i < capacities.length; i++) {
                RestaurantTable table = new RestaurantTable();
                table.setNumber(i + 1);
                table.setCapacity(capacities[i]);
                repository.save(table);
            }
        };
    }
}