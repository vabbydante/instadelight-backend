package com.vaibhav.view;

import java.util.List;

import com.vaibhav.model.CartItem;

public class CartItemView {
    private List<CartItem> cartItem;
    private double total;
	public List<CartItem> getCartItem() {
		return cartItem;
	}
	public void setCartItem(List<CartItem> cartItem) {
		this.cartItem = cartItem;
	}
	public double getTotal() {
		return total;
	}
	public void setTotal(double total) {
		this.total = total;
	}
}
