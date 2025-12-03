package app.model;

public class Product {
    public int id;
    public String name;
    public String description;
    public double price;
    public int stock;

    public Product(int id, String name, String description, double price, int stock) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
    }
}
