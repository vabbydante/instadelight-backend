package com.vaibhav.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.vaibhav.model.Order;
import com.vaibhav.model.User;
import com.vaibhav.repository.UserRepository;
import com.vaibhav.service.OrderService;

@RestController
@RequestMapping("/api/admin/restaurants/{restaurantId}/orders")
public class RestaurantAdminOrderController {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private UserRepository userRepository;

    // ✅ Get all orders for a restaurant
    @GetMapping
    public List<Order> getOrders(@PathVariable("restaurantId") Long restaurantId,
                                 @RequestParam(name = "status", required = false) String status,
                                 Principal principal) {
        User admin = userRepository.findByEmail(principal.getName()).orElseThrow();
        if (admin.getAdminRestaurant() == null || !admin.getAdminRestaurant().getId().equals(restaurantId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to view orders for this restaurant");
        }

        if (status != null) {
            return orderService.getOrdersForRestaurantByStatus(restaurantId, status);
        }
        return orderService.getOrdersForRestaurant(restaurantId);
    }

    // ✅ Update order status (e.g., CONFIRMED, DELIVERED, REJECTED)
    @PatchMapping("/{orderId}/status")
    public Order updateOrderStatus(@PathVariable("restaurantId") Long restaurantId,
                                   @PathVariable("orderId") Long orderId,
                                   @RequestParam("status") String status,
                                   Principal principal) {
        // Optional: validate that the order belongs to this restaurant
    	User admin = userRepository.findByEmail(principal.getName()).orElseThrow();
    	if (admin.getAdminRestaurant() == null || !admin.getAdminRestaurant().getId().equals(restaurantId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to view orders for this restaurant");
        }
        Order order = orderService.updateOrderStatus(orderId, status);
        if (!order.getRestaurant().getId().equals(restaurantId)) {
            throw new RuntimeException("Order does not belong to this restaurant");
        }
        return order;
    }
}
