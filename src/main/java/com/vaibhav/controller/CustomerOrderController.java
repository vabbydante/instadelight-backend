package com.vaibhav.controller;

import com.vaibhav.dto.request.OrderRequest;
import com.vaibhav.model.Order;
import com.vaibhav.service.OrderService;
import com.vaibhav.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/customer/orders")
public class CustomerOrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public Order placeOrder(@RequestBody OrderRequest request, HttpServletRequest httpRequest) {
        String authHeader = httpRequest.getHeader("Authorization");
        String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);

        return orderService.placeOrder(email, request);
    }

    @GetMapping
    public List<Order> getMyOrders(HttpServletRequest httpRequest) {
        String authHeader = httpRequest.getHeader("Authorization");
        String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);

        return orderService.getOrdersForCustomer(email);
    }
}