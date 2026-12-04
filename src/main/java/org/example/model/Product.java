package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.example.model.exception.BusinessRuleViolationException;
import org.example.model.exception.ValidationException;

/** A sellable item. It owns its reviews and its stock history. */
public class Product {

    private final String id;
    private String name;
    private String description;
    private String brand;
    private Money price;
    private int stockQuantity;
    private Category category;
    private final List<String> imageUrls = new ArrayList<>();
    private boolean active;
    private final LocalDateTime createdAt;
    private int soldCount;
    private final List<Review> reviews = new ArrayList<>();
    private final List<StockChange> stockHistory = new ArrayList<>();

    public Product(String name, String description, String brand, Money price, int stockQuantity,
                   Category category, List<String> imageUrls) {
        this.id = IdGenerator.newId();
        this.createdAt = LocalDateTime.now();
        this.active = true;
        apply(name, description, brand, price, stockQuantity, category, imageUrls);
    }

    /** Replaces the editable details; nothing is changed when any value is invalid. */
    public void update(String name, String description, String brand, Money price, int stockQuantity,
                       Category category, List<String> imageUrls, String editorUserId) {
        int oldQuantity = this.stockQuantity;
        apply(name, description, brand, price, stockQuantity, category, imageUrls);
        if (stockQuantity != oldQuantity) {
            StockChangeReason reason = stockQuantity > oldQuantity
                    ? StockChangeReason.MANUAL_INCREASE : StockChangeReason.MANUAL_DECREASE;
            stockHistory.add(new StockChange(id, oldQuantity, stockQuantity, reason, editorUserId));
        }
    }

    public void increaseStock(int amount, String changedByUserId) {
        requirePositiveAmount(amount);
        changeStock(amount, StockChangeReason.MANUAL_INCREASE, changedByUserId);
    }

    public void decreaseStock(int amount, String changedByUserId) {
        requirePositiveAmount(amount);
        changeStock(-amount, StockChangeReason.MANUAL_DECREASE, changedByUserId);
    }

    /** Called when an order containing this product is paid: stock goes down and popularity goes up. */
    public void sell(int quantity, String buyerUserId) {
        requirePositiveAmount(quantity);
        changeStock(-quantity, StockChangeReason.ORDER_PAID, buyerUserId);
        soldCount += quantity;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public boolean isAvailable() {
        return active && stockQuantity > 0;
    }

    public boolean canBePurchased(int quantity) {
        return active && quantity >= 1 && stockQuantity >= quantity;
    }

    public void addReview(Review review) {
        reviews.add(Validation.requireNonNull(review, "نظر باید مشخص باشد."));
    }

    /** Mean of all review scores, or 0 when the product has no review yet. */
    public double getAverageRating() {
        return reviews.stream().mapToInt(review -> review.getRating().value()).average().orElse(0);
    }

    public boolean matchesSearchTerm(String term) {
        String needle = term.trim().toLowerCase(Locale.ROOT);
        return contains(name, needle) || contains(description, needle)
                || contains(brand, needle) || contains(category.getName(), needle);
    }

    private void changeStock(int delta, StockChangeReason reason, String changedByUserId) {
        int newQuantity = stockQuantity + delta;
        if (newQuantity < 0) {
            throw new BusinessRuleViolationException("موجودی نمی‌تواند کمتر از صفر شود.");
        }
        stockHistory.add(new StockChange(id, stockQuantity, newQuantity, reason, changedByUserId));
        stockQuantity = newQuantity;
    }

    private void apply(String newName, String newDescription, String newBrand, Money newPrice,
                       int newStockQuantity, Category newCategory, List<String> newImageUrls) {
        String checkedName = Validation.requireText(newName, "نام محصول نباید خالی باشد.");
        Money checkedPrice = Validation.requireNonNull(newPrice, "قیمت محصول باید وارد شود.");
        if (newStockQuantity < 0) {
            throw new ValidationException("موجودی نباید منفی باشد.");
        }
        Category checkedCategory = Validation.requireNonNull(newCategory, "هر محصول باید دسته‌بندی داشته باشد.");
        this.name = checkedName;
        this.description = newDescription == null ? "" : newDescription.trim();
        this.brand = newBrand == null ? "" : newBrand.trim();
        this.price = checkedPrice;
        this.stockQuantity = newStockQuantity;
        this.category = checkedCategory;
        this.imageUrls.clear();
        if (newImageUrls != null) {
            this.imageUrls.addAll(newImageUrls);
        }
    }

    private static void requirePositiveAmount(int amount) {
        if (amount <= 0) {
            throw new ValidationException("مقدار تغییر باید بیشتر از صفر باشد.");
        }
    }

    private static boolean contains(String text, String needle) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(needle);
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
        return stockQuantity;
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
        return Collections.unmodifiableList(stockHistory);
    }
}
