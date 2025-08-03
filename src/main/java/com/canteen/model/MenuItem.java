package com.canteen.model;

public class MenuItem {
    private int itemId;
    private String name;
    private double price;
    private String category;
    private int quantityInStock;
    public MenuItem(int itemId, String name, double price, String category, int quantityInStock) {
        this.itemId = itemId;
        this.name = name;
        this.price = price;
        this.category = category;
        this.quantityInStock = quantityInStock;
    }

    // Getters
    public int getItemId() {
        return itemId;
    }
    public String getName() {
        return name;
    }
    public double getPrice() {
        return price;
    }
    public String getCategory() {
        return category;
    }
    public int getQuantityInStock() {
        return quantityInStock;
    }

    // Setter for stock
    public void setQuantityInStock(int quantityInStock) {

        this.quantityInStock = quantityInStock;
    }
}