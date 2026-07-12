package com.foodapp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Singleton in-memory shopping cart for the current session.
 * A cart is tied to a single restaurant at a time (mirrors real
 * food-delivery apps, which don't let you mix items from two hotels
 * in one order).
 */
public class Cart {

    private static final Cart INSTANCE = new Cart();

    private Restaurant restaurant;
    private final List<CartItem> items = new ArrayList<>();

    private Cart() { }

    public static Cart getInstance() { return INSTANCE; }

    public Restaurant getRestaurant() { return restaurant; }

    public void addItem(Restaurant restaurant, MenuItem item, int quantity) {
        if (this.restaurant != null && this.restaurant.getRestaurantId() != restaurant.getRestaurantId()) {
            // switching restaurants clears the previous cart, like Zomato/Swiggy do
            clear();
        }
        this.restaurant = restaurant;
        for (CartItem ci : items) {
            if (ci.getMenuItem().getItemId() == item.getItemId()) {
                ci.incrementQuantity(quantity);
                return;
            }
        }
        items.add(new CartItem(item, quantity));
    }

    public void removeItem(int itemId) {
        items.removeIf(ci -> ci.getMenuItem().getItemId() == itemId);
        if (items.isEmpty()) {
            restaurant = null;
        }
    }

    public void updateQuantity(int itemId, int newQty) {
        if (newQty <= 0) {
            removeItem(itemId);
            return;
        }
        for (CartItem ci : items) {
            if (ci.getMenuItem().getItemId() == itemId) {
                ci.setQuantity(newQty);
                return;
            }
        }
    }

    public List<CartItem> getItems() { return items; }

    public int getItemCount() {
        int count = 0;
        for (CartItem ci : items) count += ci.getQuantity();
        return count;
    }

    public double getSubtotal() {
        double total = 0;
        for (CartItem ci : items) total += ci.getLineTotal();
        return total;
    }

    public void clear() {
        items.clear();
        restaurant = null;
    }

    public boolean isEmpty() { return items.isEmpty(); }
}
