package com.restaurant.controller;

import com.restaurant.entity.Dish;
import com.restaurant.service.DishService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dishes")
public class DishController {

    private final DishService service;

    public DishController(DishService service) {
        this.service = service;
    }

    @PostMapping
    public Dish addDish(@RequestBody Dish dish) {
        return service.addDish(dish);
    }

    @GetMapping
    public List<Dish> getAll() {
        return service.getAllDishes();
    }
}