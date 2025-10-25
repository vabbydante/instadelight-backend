package com.vaibhav.controller;

import com.vaibhav.model.Order;
import com.vaibhav.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    @PutMapping("/{id}/status")
    public Order updateOrderStatus(@PathVariable("id") Long id, @RequestParam("status") String status) {
        return orderService.updateOrderStatus(id, status);
    }
}