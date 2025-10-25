package com.vaibhav.controller;

import com.vaibhav.model.MenuItem;
import com.vaibhav.service.MenuItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/restaurants/{restaurantId}/menu")
public class AdminMenuController {

    @Autowired
    private MenuItemService menuItemService;

    @PostMapping
    public MenuItem addMenuItem(@PathVariable("restaurantId") Long restaurantId, @RequestBody MenuItem item) {
        return menuItemService.addMenuItem(restaurantId, item);
    }

    @GetMapping
    public List<MenuItem> getMenuItems(@PathVariable("restaurantId") Long restaurantId) {
        return menuItemService.getMenuItemsByRestaurant(restaurantId);
    }

    @GetMapping("/all")
    public List<MenuItem> getAllMenuItems() {
        return menuItemService.getAllMenuItems();
    }

    @DeleteMapping("/{id}")
    public String deleteMenuItem(@PathVariable("restaurantId") Long restaurantId, @PathVariable("id") Long id) {
        menuItemService.deleteMenuItem(id);
        return "Menu item deleted";
    }
    
    @PutMapping("/{id}")
    public MenuItem updateMenuItem(@PathVariable("id") Long id, @RequestBody MenuItem updatedItem) {
        MenuItem existing = menuItemService.getMenuItemById(id);
        if (existing == null) {
            throw new RuntimeException("Menu item not found");
        }

        // Update only fields that are provided (null-safe)
        if (updatedItem.getName() != null) existing.setName(updatedItem.getName());
        if (updatedItem.getDescription() != null) existing.setDescription(updatedItem.getDescription());
        if (updatedItem.getPrice() != 0) existing.setPrice(updatedItem.getPrice());
        if (updatedItem.getImagePath() != null) existing.setImagePath(updatedItem.getImagePath());

        return menuItemService.saveMenuItem(existing);
    }
}