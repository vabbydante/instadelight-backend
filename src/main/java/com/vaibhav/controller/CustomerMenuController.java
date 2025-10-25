package com.vaibhav.controller;

import com.vaibhav.model.MenuItem;
import com.vaibhav.service.MenuItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/restaurants/{restaurantId}/menu")
public class CustomerMenuController {

    @Autowired
    private MenuItemService menuItemService;

    // Get all menu items for a specific restaurant
    @GetMapping
    public List<MenuItem> getMenuItems(@PathVariable("restaurantId") Long restaurantId) {
        return menuItemService.getMenuItemsByRestaurant(restaurantId);
    }
}