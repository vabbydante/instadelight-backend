package com.vaibhav.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vaibhav.model.CartItem;
import com.vaibhav.model.MenuItem;
import com.vaibhav.model.User;
import com.vaibhav.repository.CartItemRepository;
import com.vaibhav.repository.MenuItemRepository;
import com.vaibhav.repository.UserRepository;
import com.vaibhav.view.CartItemView;

@Service
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private UserRepository userRepository;

    public CartItem addToCart(Long customerId, Long menuItemId, int quantity) {
        User user = userRepository.findById(customerId).orElseThrow();
        MenuItem menuItem = menuItemRepository.findById(menuItemId).orElseThrow();

        // Fetch existing cart items for this user
        List<CartItem> existingItems = cartItemRepository.findByUser(user);

        if (!existingItems.isEmpty()) {
            // Get the restaurant of the first item in the cart
            Long existingRestaurantId = existingItems.get(0).getMenuItem().getRestaurant().getId();
            Long newRestaurantId = menuItem.getRestaurant().getId();

            if (!existingRestaurantId.equals(newRestaurantId)) {
                // 🚨 Different restaurant detected
                throw new RuntimeException("Your cart already contains items from another restaurant. Please clear your cart before adding items from a new restaurant.");
                // OR: auto-clear cart if you prefer
                // clearCart(customerId);
            }
        }

        // Check if this menu item already exists in the cart
        Optional<CartItem> existingItemOpt = cartItemRepository.findByUserAndMenuItem(user, menuItem);
        if (existingItemOpt.isPresent()) {
            CartItem existingItem = existingItemOpt.get();
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            return cartItemRepository.save(existingItem);
        }

        // Otherwise, create a new cart item
        CartItem cartItem = new CartItem();
        cartItem.setUser(user);
        cartItem.setMenuItem(menuItem);
        cartItem.setQuantity(quantity);
        return cartItemRepository.save(cartItem);
    }

    public CartItemView getCartItems(Long customerId) {
    	User user = userRepository.findById(customerId).orElseThrow();
    	CartItemView cartItemView = new CartItemView();
    	List<CartItem> cartItemsList = cartItemRepository.findByUser(user);
    	double totalValue = 0;
    	if(cartItemsList != null) {
    		cartItemView.setCartItem(cartItemsList);
			for (CartItem item : cartItemsList) {
				totalValue = totalValue + (item.getMenuItem().getPrice() * item.getQuantity());
			}
			cartItemView.setTotal(totalValue);
    	}
        return cartItemView;
    }

    public void removeCartItem(Long cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }

    @Transactional
    public void clearCart(Long customerId) {
    	User user = userRepository.findById(customerId).orElseThrow();
        cartItemRepository.deleteByUser(user);
    }
    
    public CartItem updateQuantity(Long cartItemId, int quantity) {
        CartItem cartItem = cartItemRepository.findById(cartItemId).orElseThrow();
        cartItem.setQuantity(quantity);
        return cartItemRepository.save(cartItem);
    }
}
