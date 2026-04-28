package com.restaurant.service;

import com.restaurant.entity.Dish;
import com.restaurant.repository.DishRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DishService {

    private final DishRepository repo;

    public DishService(DishRepository repo) {
        this.repo = repo;
    }

    public Dish addDish(Dish dish) {
        return repo.save(dish);
    }

    public List<Dish> getAllDishes() {
        return repo.findAll();
    }
}