package com.restaurant.controller;

import com.restaurant.entity.Order;
import com.restaurant.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    // 🛒 CREATE
    @PostMapping
    public Order create(@RequestBody Order order) {
        return service.createOrder(order);
    }

    // 📋 ALL
    @GetMapping
    public List<Order> getAll() {
        return service.getAll();
    }

    // 🍽 RESTAURANT ORDERS
    @GetMapping("/restaurant/{id}")
    public List<Order> byRestaurant(@PathVariable Long id) {
        return service.getByRestaurant(id);
    }

    // 🚚 DRIVER - UNCLAIMED
    @GetMapping("/unclaimed")
    public List<Order> unclaimed() {
        return service.getUnclaimed();
    }

    // ✅ ACCEPT
    @PutMapping("/accept/{id}")
    public void accept(@PathVariable Long id) {
        service.acceptOrder(id);
    }

    // 🚚 CLAIM
    @PutMapping("/claim/{id}")
    public void claim(@PathVariable Long id, @RequestParam Long driverId) {
        service.claimOrder(id, driverId);
    }

    // 🎯 COMPLETE
    @PutMapping("/complete/{id}")
    public void complete(@PathVariable Long id) {
        service.completeOrder(id);
    }
}