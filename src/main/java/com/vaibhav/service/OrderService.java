package com.vaibhav.service;

import com.vaibhav.dto.request.OrderItemRequest;
import com.vaibhav.dto.request.OrderRequest;
import com.vaibhav.model.*;
import com.vaibhav.repository.*;
import com.vaibhav.view.CartItemView;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;
    
    @Autowired
    private UserRepository userRepository;

    public Order placeOrder(String customerEmail, OrderRequest request) {
        Order order = new Order();
        order.setCustomerEmail(customerEmail);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus("PENDING");

        List<OrderItem> orderItems = new ArrayList<>();
        double total = 0;

        Restaurant restaurant = null;

        for (OrderItemRequest itemReq : request.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemReq.getMenuItemId())
                    .orElseThrow(() -> new RuntimeException("Menu item not found"));

            if (restaurant == null) {
                restaurant = menuItem.getRestaurant();
            } else if (!restaurant.getId().equals(menuItem.getRestaurant().getId())) {
                throw new RuntimeException("All items in an order must belong to the same restaurant");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPrice(menuItem.getPrice() * itemReq.getQuantity());

            total += orderItem.getPrice();
            orderItems.add(orderItem);
        }

        order.setItems(orderItems);
        order.setTotalPrice(total);
        order.setRestaurant(restaurant);

        return orderRepository.save(order);
    }

    public List<Order> getOrdersForCustomer(String email) {
        return orderRepository.findByCustomerEmail(email);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        return orderRepository.save(order);
    }
    
    public Order createOrderFromCart(CartItemView cartItemsView, Long customerId) {
        User customer = userRepository.findById(customerId).orElseThrow();
        Order order = new Order();
        order.setCustomerEmail(customer.getEmail());
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus("NEW");

        List<OrderItem> orderItems = new ArrayList<>();
        double total = 0;

        Restaurant restaurant = null;

        for (CartItem cartItem : cartItemsView.getCartItem()) {
            if (restaurant == null) {
                restaurant = cartItem.getMenuItem().getRestaurant();
            } else if (!restaurant.getId().equals(cartItem.getMenuItem().getRestaurant().getId())) {
                throw new RuntimeException("Cart contains items from multiple restaurants");
            }

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setMenuItem(cartItem.getMenuItem());
            item.setQuantity(cartItem.getQuantity());
            item.setPrice(cartItem.getMenuItem().getPrice() * cartItem.getQuantity());

            total += item.getPrice();
            orderItems.add(item);
        }

        order.setItems(orderItems);
        order.setTotalPrice(total);
        order.setRestaurant(restaurant);

        return orderRepository.save(order);
    }
    
    public List<Order> getOrdersForRestaurant(Long restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId);
    }

    public List<Order> getOrdersForRestaurantByStatus(Long restaurantId, String status) {
        return orderRepository.findByRestaurantIdAndStatus(restaurantId, status);
    }
}