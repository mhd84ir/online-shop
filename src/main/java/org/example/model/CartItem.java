package org.example.model;

/** One product and its quantity inside a cart. */
public class CartItem {

    private final Product product;
    private int quantity;

    CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /** Always computed from the product's current price, never from a value supplied by the user. */
    public Money subtotal() {
        return product.getPrice().times(quantity);
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }
}
