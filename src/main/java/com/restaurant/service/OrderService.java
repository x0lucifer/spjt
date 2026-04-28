package com.restaurant.service;

import com.restaurant.entity.Order;
import com.restaurant.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository repo;

    public OrderService(OrderRepository repo) {
        this.repo = repo;
    }

    // 🛒 CREATE ORDER
    public Order createOrder(Order order) {
        order.setStatus("CREATED");
        return repo.save(order);
    }

    // 📋 GET ALL
    public List<Order> getAll() {
        return repo.findAll();
    }

    // 🍽 RESTAURANT VIEW
    public List<Order> getByRestaurant(Long restaurantId) {
        return repo.findByRestaurantId(restaurantId);
    }

    // 🚚 DRIVER VIEW
    public List<Order> getUnclaimed() {
        return repo.findByStatus("CREATED");
    }

    // ✅ ACCEPT ORDER (restaurant)
    public void acceptOrder(Long id) {
        Order o = repo.findById(id).orElseThrow();
        o.setStatus("ACCEPTED");
        repo.save(o);
    }

    // 🚚 CLAIM ORDER (driver)
    public void claimOrder(Long id, Long driverId) {
        Order o = repo.findById(id).orElseThrow();
        o.setDriverId(driverId);
        o.setStatus("CLAIMED");
        repo.save(o);
    }

    // 🎯 COMPLETE ORDER
    public void completeOrder(Long id) {
        Order o = repo.findById(id).orElseThrow();
        o.setStatus("COMPLETED");
        repo.save(o);
    }
}