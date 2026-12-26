package com.restaurant.orderservice.service;

import com.restaurant.orderservice.dto.TableRequest;
import com.restaurant.orderservice.dto.TableResponse;
import com.restaurant.orderservice.exception.ResourceNotFoundException;
import com.restaurant.orderservice.model.RestaurantTable;
import com.restaurant.orderservice.model.TableStatus;
import com.restaurant.orderservice.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TableService {

    private final TableRepository repository;

    public TableService(TableRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<TableResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public TableResponse create(TableRequest request) {
        if (repository.existsByNumber(request.number())) {
            throw new IllegalStateException("Table number " + request.number() + " already exists");
        }
        RestaurantTable table = new RestaurantTable();
        table.setNumber(request.number());
        table.setCapacity(request.capacity());
        return toResponse(repository.save(table));
    }

    @Transactional
    public TableResponse updateStatus(Long id, TableStatus status) {
        RestaurantTable table = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table " + id + " not found"));
        table.setStatus(status);
        return toResponse(table);
    }

    private TableResponse toResponse(RestaurantTable t) {
        return new TableResponse(t.getId(), t.getNumber(), t.getCapacity(), t.getStatus());
    }
}