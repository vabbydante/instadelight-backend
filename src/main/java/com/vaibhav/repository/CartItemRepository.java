package com.vaibhav.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vaibhav.model.CartItem;
import com.vaibhav.model.MenuItem;
import com.vaibhav.model.User;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    void deleteByUser(User user);
    Optional<CartItem> findByUserAndMenuItem(User user, MenuItem menuItem);
    List<CartItem> findByUserId(Long userId);
}
