package app.model;

public class CartItem {
    public Product product;
    public int qty;

    public CartItem(Product product, int qty) {
        this.product = product;
        this.qty = qty;
    }

    public double subtotal() {
        return product.price * qty;
    }
}
