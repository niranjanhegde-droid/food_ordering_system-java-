package com.foodapp.model;

public class Restaurant {
    private int restaurantId;
    private String name;
    private String cuisineType;
    private String address;
    private double rating;
    private int deliveryTimeMin;
    private String imageEmoji;
    private boolean active;

    public Restaurant() { }

    public Restaurant(int restaurantId, String name, String cuisineType, String address,
                       double rating, int deliveryTimeMin, String imageEmoji, boolean active) {
        this.restaurantId = restaurantId;
        this.name = name;
        this.cuisineType = cuisineType;
        this.address = address;
        this.rating = rating;
        this.deliveryTimeMin = deliveryTimeMin;
        this.imageEmoji = imageEmoji;
        this.active = active;
    }

    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCuisineType() { return cuisineType; }
    public void setCuisineType(String cuisineType) { this.cuisineType = cuisineType; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getDeliveryTimeMin() { return deliveryTimeMin; }
    public void setDeliveryTimeMin(int deliveryTimeMin) { this.deliveryTimeMin = deliveryTimeMin; }

    public String getImageEmoji() { return imageEmoji; }
    public void setImageEmoji(String imageEmoji) { this.imageEmoji = imageEmoji; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() { return name; }
}
