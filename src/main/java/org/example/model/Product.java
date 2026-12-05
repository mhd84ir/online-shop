package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A sellable item. It owns its reviews, and a {@link StockLedger} for its stock. */
public class Product {

    private final String id;
    private String name;
    private String description;
    private String brand;
    private Money price;
    private final StockLedger stock;
    private Category category;
    private final List<String> imageUrls = new ArrayList<>();
    private boolean active;
    private final LocalDateTime createdAt;
    private int soldCount;
    private final List<Review> reviews = new ArrayList<>();

    public Product(String name, String description, String brand, Money price, int stockQuantity,
                   Category category, List<String> imageUrls) {
        this.id = IdGenerator.newId();
        this.createdAt = LocalDateTime.now();
        this.active = true;
        apply(name, description, brand, price, category, imageUrls);
        this.stock = new StockLedger(id, stockQuantity);
    }

    /** Replaces the editable details; nothing is changed when any value is invalid. */
    public void update(String name, String description, String brand, Money price, int stockQuantity,
                       Category category, List<String> imageUrls, String editorUserId) {
        StockLedger.requireNonNegative(stockQuantity);
        apply(name, description, brand, price, category, imageUrls);
        stock.adjustTo(stockQuantity, editorUserId);
    }

    public void increaseStock(int amount, String changedByUserId) {
        stock.increase(amount, changedByUserId);
    }

    public void decreaseStock(int amount, String changedByUserId) {
        stock.decrease(amount, changedByUserId);
    }

    /** Called when an order containing this product is paid: stock goes down and popularity goes up. */
    public void sell(int quantity, String buyerUserId) {
        stock.sell(quantity, buyerUserId);
        soldCount += quantity;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public boolean isAvailable() {
        return active && !stock.isEmpty();
    }

    public boolean canBePurchased(int quantity) {
        return active && stock.covers(quantity);
    }

    public void addReview(Review review) {
        reviews.add(Validation.requireNonNull(review, "نظر باید مشخص باشد."));
    }

    /** Mean of all review scores, or 0 when the product has no review yet. */
    public double getAverageRating() {
        return reviews.stream().mapToInt(review -> review.getRating().value()).average().orElse(0);
    }

    private void apply(String newName, String newDescription, String newBrand, Money newPrice,
                       Category newCategory, List<String> newImageUrls) {
        String checkedName = Validation.requireText(newName, "نام محصول نباید خالی باشد.");
        Money checkedPrice = Validation.requireNonNull(newPrice, "قیمت محصول باید وارد شود.");
        Category checkedCategory = Validation.requireNonNull(newCategory, "هر محصول باید دسته‌بندی داشته باشد.");
        this.name = checkedName;
        this.description = newDescription == null ? "" : newDescription.trim();
        this.brand = newBrand == null ? "" : newBrand.trim();
        this.price = checkedPrice;
        this.category = checkedCategory;
        this.imageUrls.clear();
        if (newImageUrls != null) {
            this.imageUrls.addAll(newImageUrls);
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getBrand() {
        return brand;
    }

    public Money getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stock.quantity();
    }

    public Category getCategory() {
        return category;
    }

    public List<String> getImageUrls() {
        return Collections.unmodifiableList(imageUrls);
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public int getSoldCount() {
        return soldCount;
    }

    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }

    public List<StockChange> getStockHistory() {
        return stock.history();
    }
}
