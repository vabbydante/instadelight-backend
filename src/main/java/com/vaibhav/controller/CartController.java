package com.vaibhav.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vaibhav.dto.request.CartRequest;
import com.vaibhav.model.CartItem;
import com.vaibhav.model.Order;
import com.vaibhav.service.CartService;
import com.vaibhav.service.OrderService;
import com.vaibhav.view.CartItemView;

@RestController
@RequestMapping("/api/customer/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @PostMapping
    public CartItem addToCart(@RequestBody CartRequest request) {
        return cartService.addToCart(request.getUserId(), request.getMenuItemId(), request.getQuantity());
    }

    @GetMapping
    public CartItemView viewCart(@RequestParam("userId") Long customerId) {
        return cartService.getCartItems(customerId);
    }
    
    @DeleteMapping("/clear-cart")
    public void clearCart(@RequestParam("userId") Long customerId) {
    	cartService.clearCart(customerId);
    }

    @DeleteMapping("/{cartItemId}")
    public void removeItem(@PathVariable("cartItemId") Long cartItemId) {
        cartService.removeCartItem(cartItemId);
    }

    @PostMapping("/place-order")
    public Order placeOrder(@RequestParam("userId") Long customerId) {
        CartItemView cartItems = cartService.getCartItems(customerId);
        Order order = orderService.createOrderFromCart(cartItems, customerId);
        cartService.clearCart(customerId);
        return order;
    }
    
    @PatchMapping("/{cartItemId}")
    public CartItem updateQuantity(@PathVariable("cartItemId") Long cartItemId,
                                   @RequestParam("quantity") int quantity) {
        return cartService.updateQuantity(cartItemId, quantity);
    }
}
